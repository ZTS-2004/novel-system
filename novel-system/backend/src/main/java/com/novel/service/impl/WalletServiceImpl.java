package com.novel.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.novel.common.enums.ErrorCode;
import com.novel.common.enums.PaymentChannelEnum;
import com.novel.common.enums.PaymentStatusEnum;
import com.novel.dto.PaymentCallbackDTO;
import com.novel.dto.RechargeDTO;
import com.novel.entity.Recharge;
import com.novel.entity.RechargePackage;
import com.novel.entity.User;
import com.novel.entity.PlatformIncome;
import com.novel.entity.PlatformWallet;
import com.novel.exception.BizException;
import com.novel.mapper.PlatformIncomeMapper;
import com.novel.mapper.PlatformWalletMapper;
import com.novel.mapper.RechargeMapper;
import com.novel.mapper.RechargePackageMapper;
import com.novel.mapper.UserMapper;
import com.novel.service.NotificationService;
import com.novel.service.WalletService;
import com.novel.utils.DistributedLockUtil;
import com.novel.vo.RechargeOrderVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
public class WalletServiceImpl implements WalletService {
    private static final Logger logger = LoggerFactory.getLogger(WalletServiceImpl.class);

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private RechargeMapper rechargeMapper;

    @Autowired
    private RechargePackageMapper rechargePackageMapper;

    @Autowired
    private PlatformIncomeMapper platformIncomeMapper;

    @Autowired
    private PlatformWalletMapper platformWalletMapper;

    @Autowired(required = false)
    private NotificationService notificationService;

    @Autowired(required = false)
    private DistributedLockUtil distributedLockUtil;

    private static final BigDecimal REWARD_50 = new BigDecimal("3");
    private static final BigDecimal REWARD_100 = new BigDecimal("10");
    private static final BigDecimal REWARD_200 = new BigDecimal("30");
    private static final BigDecimal REWARD_500 = new BigDecimal("100");

    private static final int MAX_RETRY_TIMES = 3;
    private static final int ORDER_EXPIRE_MINUTES = 30;

    @Override
    @Transactional
    public RechargeOrderVO createRechargeOrder(Long userId, RechargeDTO dto) {
        if (dto.getAmount() == null || dto.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BizException(ErrorCode.INVALID_AMOUNT);
        }

        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BizException(ErrorCode.USER_NOT_FOUND);
        }

        String paymentChannel = dto.getPaymentChannel();
        if (paymentChannel == null || paymentChannel.isEmpty()) {
            paymentChannel = PaymentChannelEnum.BALANCE.getCode();
        }
        PaymentChannelEnum channelEnum = PaymentChannelEnum.fromCode(paymentChannel);
        if (channelEnum == null) {
            throw new BizException(400, "不支持的支付通道");
        }

        BigDecimal bonus = calculateBonus(dto.getAmount());
        if (dto.getPackageId() != null) {
            RechargePackage pkg = rechargePackageMapper.selectById(dto.getPackageId());
            if (pkg != null && pkg.getStatus() == 1) {
                dto.setAmount(pkg.getPrice());
                bonus = pkg.getBonusCoins() != null ? new BigDecimal(pkg.getBonusCoins()) : bonus;
            }
        }

        BigDecimal rechargeAmount = dto.getAmount();
        BigDecimal totalAmount = rechargeAmount.add(bonus);
        String orderNo = "RC" + UUID.randomUUID().toString().replace("-", "").toUpperCase().substring(0, 20);

        Recharge recharge = new Recharge();
        recharge.setUserId(userId);
        recharge.setAmount(rechargeAmount);
        recharge.setBonus(bonus);
        recharge.setActualAmount(totalAmount);
        recharge.setOrderNo(orderNo);
        recharge.setPaymentChannel(paymentChannel);
        recharge.setStatus(PaymentStatusEnum.PENDING.getCode());
        recharge.setCreateTime(LocalDateTime.now());
        recharge.setExpireTime(LocalDateTime.now().plusMinutes(ORDER_EXPIRE_MINUTES));
        rechargeMapper.insert(recharge);

        logger.info("用户[{}]创建充值订单：金额={}, 赠送={}, 到账总额={}, 订单号={}, 通道={}, 状态=待支付",
                userId, rechargeAmount, bonus, totalAmount, orderNo, paymentChannel);

        if (PaymentChannelEnum.BALANCE.getCode().equals(paymentChannel)) {
            return processBalancePayment(userId, recharge);
        }

        return toRechargeOrderVO(recharge);
    }

    private RechargeOrderVO processBalancePayment(Long userId, Recharge recharge) {
        try {
            doRechargeWithRetry(userId, recharge.getAmount(), recharge.getBonus());

            recharge.setStatus(PaymentStatusEnum.PAID.getCode());
            recharge.setPaymentTime(LocalDateTime.now());
            recharge.setUpdateTime(LocalDateTime.now());
            rechargeMapper.updateById(recharge);

            logger.info("用户[{}]余额支付充值成功，订单号={}", userId, recharge.getOrderNo());

            if (notificationService != null) {
                notificationService.sendNotification(
                        userId, "SYSTEM", "充值成功",
                        "充值" + recharge.getAmount() + "元成功，赠送" + recharge.getBonus() + "元，已到账" + recharge.getActualAmount() + "元",
                        recharge.getId(), "RECHARGE"
                );
            }

            return toRechargeOrderVO(recharge);
        } catch (Exception e) {
            logger.error("用户[{}]余额支付充值失败，订单号={}，错误={}", userId, recharge.getOrderNo(), e.getMessage());
            recharge.setStatus(PaymentStatusEnum.FAILED.getCode());
            recharge.setUpdateTime(LocalDateTime.now());
            rechargeMapper.updateById(recharge);
            throw new BizException(ErrorCode.RECHARGE_FAILED);
        }
    }

    @Override
    @Transactional
    public RechargeOrderVO processPaymentCallback(PaymentCallbackDTO dto) {
        String lockKey = "recharge:callback:" + dto.getOrderNo();
        String lockValue = null;
        if (distributedLockUtil != null) {
            lockValue = distributedLockUtil.tryLock(lockKey, 5, 10, TimeUnit.SECONDS);
            if (lockValue == null) {
                logger.warn("支付回调处理中，忽略重复回调: orderNo={}", dto.getOrderNo());
                throw new BizException(429, "支付回调处理中，请稍后再试");
            }
        }
        try {
            Recharge recharge = rechargeMapper.selectOne(
                    new LambdaQueryWrapper<Recharge>()
                            .eq(Recharge::getOrderNo, dto.getOrderNo())
            );
            if (recharge == null) {
                logger.error("支付回调订单不存在：orderNo={}", dto.getOrderNo());
                throw new BizException(ErrorCode.RECHARGE_ORDER_NOT_FOUND);
            }

            if (recharge.getStatus() == PaymentStatusEnum.PAID.getCode()) {
                logger.warn("订单已支付，忽略重复回调：orderNo={}", dto.getOrderNo());
                return toRechargeOrderVO(recharge);
            }

            if (!PaymentStatusEnum.canTransition(recharge.getStatus(), dto.getPaymentStatus())) {
                logger.error("订单状态流转不合法：from={}, to={}, orderNo={}",
                        recharge.getStatus(), dto.getPaymentStatus(), dto.getOrderNo());
                throw new BizException(400, "订单状态流转不合法");
            }

            if (dto.getPaymentStatus() == PaymentStatusEnum.PAID.getCode()) {
                try {
                    doRechargeWithRetry(recharge.getUserId(), recharge.getAmount(), recharge.getBonus());

                    recharge.setStatus(PaymentStatusEnum.PAID.getCode());
                    recharge.setThirdPartyOrderNo(dto.getThirdPartyOrderNo());
                    recharge.setPaymentMethod(dto.getPaymentMethod());
                    recharge.setPaymentTime(LocalDateTime.now());
                    recharge.setUpdateTime(LocalDateTime.now());
                    rechargeMapper.updateById(recharge);

                    logger.info("支付回调处理成功：orderNo={}, thirdPartyOrderNo={}", dto.getOrderNo(), dto.getThirdPartyOrderNo());

                    if (notificationService != null) {
                        notificationService.sendNotification(
                                recharge.getUserId(), "SYSTEM", "充值成功",
                                "充值" + recharge.getAmount() + "元成功，赠送" + recharge.getBonus() + "元，已到账" + recharge.getActualAmount() + "元",
                                recharge.getId(), "RECHARGE"
                        );
                    }
                } catch (Exception e) {
                    logger.error("支付回调到账失败：orderNo={}, error={}", dto.getOrderNo(), e.getMessage());
                    recharge.setStatus(PaymentStatusEnum.FAILED.getCode());
                    recharge.setUpdateTime(LocalDateTime.now());
                    rechargeMapper.updateById(recharge);
                }
            } else if (dto.getPaymentStatus() == PaymentStatusEnum.FAILED.getCode()) {
                recharge.setStatus(PaymentStatusEnum.FAILED.getCode());
                recharge.setUpdateTime(LocalDateTime.now());
                rechargeMapper.updateById(recharge);
                logger.info("支付回调-支付失败：orderNo={}", dto.getOrderNo());
            }

        return toRechargeOrderVO(recharge);
        } finally {
            if (distributedLockUtil != null && lockValue != null) {
                distributedLockUtil.unlock(lockKey, lockValue);
            }
        }
    }

    @Override
    public RechargeOrderVO queryPaymentStatus(Long userId, String orderNo) {
        Recharge recharge = rechargeMapper.selectOne(
                new LambdaQueryWrapper<Recharge>()
                        .eq(Recharge::getOrderNo, orderNo)
                        .eq(Recharge::getUserId, userId)
        );
        if (recharge == null) {
            throw new BizException(ErrorCode.RECHARGE_ORDER_NOT_FOUND);
        }

        if (recharge.getStatus() == PaymentStatusEnum.PENDING.getCode()
                && recharge.getExpireTime() != null
                && recharge.getExpireTime().isBefore(LocalDateTime.now())) {
            recharge.setStatus(PaymentStatusEnum.EXPIRED.getCode());
            recharge.setUpdateTime(LocalDateTime.now());
            rechargeMapper.updateById(recharge);
        }

        return toRechargeOrderVO(recharge);
    }

    @Override
    @Transactional
    public boolean cancelExpiredOrder(String orderNo) {
        Recharge recharge = rechargeMapper.selectOne(
                new LambdaQueryWrapper<Recharge>()
                        .eq(Recharge::getOrderNo, orderNo)
                        .eq(Recharge::getStatus, PaymentStatusEnum.PENDING.getCode())
        );
        if (recharge == null) {
            return false;
        }
        if (recharge.getExpireTime() != null && recharge.getExpireTime().isBefore(LocalDateTime.now())) {
            recharge.setStatus(PaymentStatusEnum.EXPIRED.getCode());
            recharge.setUpdateTime(LocalDateTime.now());
            rechargeMapper.updateById(recharge);
            logger.info("过期充值订单已取消：orderNo={}", orderNo);
            return true;
        }
        return false;
    }

    @Override
    @Transactional
    public boolean cancelRechargeOrder(Long userId, String orderNo) {
        Recharge recharge = rechargeMapper.selectOne(
                new LambdaQueryWrapper<Recharge>()
                        .eq(Recharge::getOrderNo, orderNo)
                        .eq(Recharge::getUserId, userId)
        );
        if (recharge == null) {
            throw new BizException(ErrorCode.RECHARGE_ORDER_NOT_FOUND);
        }
        if (recharge.getStatus() != PaymentStatusEnum.PENDING.getCode()) {
            throw new BizException(400, "只有待支付订单才能取消");
        }
        recharge.setStatus(PaymentStatusEnum.CANCELLED.getCode());
        recharge.setUpdateTime(LocalDateTime.now());
        rechargeMapper.updateById(recharge);
        logger.info("用户[{}]取消充值订单：orderNo={}", userId, orderNo);
        return true;
    }

    @Override
    @Transactional
    public BigDecimal refundRecharge(Long rechargeId, String reason, Long adminId) {
        Recharge recharge = rechargeMapper.selectById(rechargeId);
        if (recharge == null) {
            throw new BizException(ErrorCode.RECHARGE_ORDER_NOT_FOUND);
        }
        if (recharge.getStatus() != PaymentStatusEnum.PAID.getCode()) {
            throw new BizException(400, "只有已支付订单才能退款");
        }

        String lockKey = "lock:refund:" + rechargeId;
        String lockValue = distributedLockUtil != null ?
                distributedLockUtil.tryLock(lockKey, 5, 30, TimeUnit.SECONDS) : "local";

        try {
            recharge.setStatus(PaymentStatusEnum.REFUNDING.getCode());
            recharge.setUpdateTime(LocalDateTime.now());
            rechargeMapper.updateById(recharge);

            BigDecimal refundRechargeAmount = recharge.getAmount();
            BigDecimal refundGiftAmount = recharge.getBonus();

            User user = userMapper.selectById(recharge.getUserId());
            if (user == null) {
                throw new BizException(ErrorCode.USER_NOT_FOUND);
            }

            BigDecimal currentRechargeBalance = user.getRechargeBalance() != null ? user.getRechargeBalance() : BigDecimal.ZERO;
            BigDecimal currentGiftBalance = user.getGiftBalance() != null ? user.getGiftBalance() : BigDecimal.ZERO;

            LambdaQueryWrapper<PlatformIncome> incomeQueryWrapper = new LambdaQueryWrapper<>();
            incomeQueryWrapper.eq(PlatformIncome::getUserId, recharge.getUserId())
                    .eq(PlatformIncome::getSource, "RECHARGE")
                    .eq(PlatformIncome::getStatus, 1);
            List<PlatformIncome> relatedIncomes = platformIncomeMapper.selectList(incomeQueryWrapper);

            if (relatedIncomes != null && !relatedIncomes.isEmpty()) {
                logger.info("[退款] 找到{}条相关平台收益记录需要撤销 - rechargeId={}, userId={}",
                        relatedIncomes.size(), rechargeId, recharge.getUserId());

                for (PlatformIncome income : relatedIncomes) {
                    LambdaUpdateWrapper<PlatformIncome> incomeUpdateWrapper = new LambdaUpdateWrapper<>();
                    incomeUpdateWrapper.eq(PlatformIncome::getId, income.getId())
                            .eq(PlatformIncome::getStatus, 1)
                            .set(PlatformIncome::getStatus, 0);
                    int incomeUpdated = platformIncomeMapper.update(null, incomeUpdateWrapper);
                    if (incomeUpdated > 0) {
                        PlatformWallet wallet = platformWalletMapper.selectOne(
                                new LambdaQueryWrapper<PlatformWallet>().last("LIMIT 1")
                        );
                        if (wallet != null) {
                            BigDecimal newPlatformIncome = (wallet.getTotalIncome() != null ? wallet.getTotalIncome() : BigDecimal.ZERO)
                                    .subtract(income.getAmount());
                            BigDecimal newRechargePart = (wallet.getRechargeIncome() != null ? wallet.getRechargeIncome() : BigDecimal.ZERO)
                                    .subtract(income.getRechargeAmount());
                            BigDecimal newGiftPart = (wallet.getGiftIncome() != null ? wallet.getGiftIncome() : BigDecimal.ZERO)
                                    .subtract(income.getGiftAmount());

                            LambdaUpdateWrapper<PlatformWallet> walletUpdateWrapper = new LambdaUpdateWrapper<>();
                            walletUpdateWrapper.eq(PlatformWallet::getId, wallet.getId())
                                    .set(PlatformWallet::getTotalIncome, newPlatformIncome.compareTo(BigDecimal.ZERO) < 0 ? BigDecimal.ZERO : newPlatformIncome)
                                    .set(PlatformWallet::getRechargeIncome, newRechargePart.compareTo(BigDecimal.ZERO) < 0 ? BigDecimal.ZERO : newRechargePart)
                                    .set(PlatformWallet::getGiftIncome, newGiftPart.compareTo(BigDecimal.ZERO) < 0 ? BigDecimal.ZERO : newGiftPart);
                            platformWalletMapper.update(null, walletUpdateWrapper);

                            logger.info("[退款] 平台收益已撤销 - incomeId={}, amount={}, rechargeAmount={}, giftAmount={}",
                                    income.getId(), income.getAmount(), income.getRechargeAmount(), income.getGiftAmount());
                        }
                    }
                }
            }

            BigDecimal newRechargeBalance = currentRechargeBalance.subtract(refundRechargeAmount);
            BigDecimal newGiftBalance = currentGiftBalance.subtract(refundGiftAmount);

            if (newRechargeBalance.compareTo(BigDecimal.ZERO) < 0 || newGiftBalance.compareTo(BigDecimal.ZERO) < 0) {
                BigDecimal totalRefund = refundRechargeAmount.add(refundGiftAmount);
                BigDecimal totalBalance = currentRechargeBalance.add(currentGiftBalance);
                if (totalBalance.compareTo(totalRefund) < 0) {
                    throw new BizException(400, "用户余额不足，无法完成退款");
                }
                newRechargeBalance = BigDecimal.ZERO;
                newGiftBalance = totalBalance.subtract(totalRefund);
            }

            BigDecimal newTotalBalance = newRechargeBalance.add(newGiftBalance);

            LambdaUpdateWrapper<User> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.eq(User::getId, user.getId())
                    .eq(User::getRechargeBalance, currentRechargeBalance)
                    .eq(User::getGiftBalance, currentGiftBalance)
                    .set(User::getRechargeBalance, newRechargeBalance)
                    .set(User::getGiftBalance, newGiftBalance)
                    .set(User::getBalance, newTotalBalance);
            int updated = userMapper.update(null, updateWrapper);
            if (updated <= 0) {
                throw new BizException(ErrorCode.BALANCE_UPDATE_FAILED);
            }

            recharge.setStatus(PaymentStatusEnum.REFUNDED.getCode());
            recharge.setUpdateTime(LocalDateTime.now());
            rechargeMapper.updateById(recharge);

            logger.info("充值退款成功：rechargeId={}, userId={}, refundAmount={}, reason={}, adminId={}",
                    rechargeId, recharge.getUserId(), recharge.getActualAmount(), reason, adminId);

            if (notificationService != null) {
                notificationService.sendNotification(
                        recharge.getUserId(), "SYSTEM", "充值退款通知",
                        "您的充值订单" + recharge.getOrderNo() + "已退款" + recharge.getActualAmount() + "元，原因：" + reason,
                        recharge.getId(), "RECHARGE"
                );
            }

            return recharge.getActualAmount();
        } finally {
            if (distributedLockUtil != null && !"local".equals(lockValue)) {
                distributedLockUtil.unlock(lockKey, lockValue);
            }
        }
    }

    @Override
    @Transactional
    public BigDecimal recharge(Long userId, RechargeDTO dto) {
        RechargeOrderVO orderVO = createRechargeOrder(userId, dto);
        if (orderVO.getStatus() == PaymentStatusEnum.PAID.getCode()) {
            return orderVO.getTotalAmount();
        }
        return orderVO.getTotalAmount();
    }

    @Override
    @Transactional
    public BigDecimal confirmRecharge(Long userId, String orderNo) {
        Recharge recharge = rechargeMapper.selectOne(
                new LambdaQueryWrapper<Recharge>()
                        .eq(Recharge::getOrderNo, orderNo)
                        .eq(Recharge::getUserId, userId)
        );
        if (recharge == null) {
            throw new BizException(ErrorCode.NOT_FOUND);
        }
        if (recharge.getStatus() == PaymentStatusEnum.PAID.getCode()) {
            User user = userMapper.selectById(userId);
            return getTotalBalance(user);
        }
        if (recharge.getStatus() == PaymentStatusEnum.FAILED.getCode()
                || recharge.getStatus() == PaymentStatusEnum.CANCELLED.getCode()
                || recharge.getStatus() == PaymentStatusEnum.EXPIRED.getCode()) {
            throw new BizException(ErrorCode.CONFLICT);
        }
        BigDecimal totalAmount = recharge.getAmount().add(recharge.getBonus());
        doRechargeWithRetry(userId, recharge.getAmount(), recharge.getBonus());
        recharge.setStatus(PaymentStatusEnum.PAID.getCode());
        recharge.setPaymentTime(LocalDateTime.now());
        recharge.setUpdateTime(LocalDateTime.now());
        rechargeMapper.updateById(recharge);
        return totalAmount;
    }

    private void doRechargeWithRetry(Long userId, BigDecimal rechargeAmount, BigDecimal giftAmount) {
        int retryCount = 0;
        while (retryCount < MAX_RETRY_TIMES) {
            User user = userMapper.selectById(userId);
            if (user == null) {
                throw new BizException(ErrorCode.USER_NOT_FOUND);
            }
            BigDecimal currentRechargeBalance = user.getRechargeBalance() != null ? user.getRechargeBalance() : BigDecimal.ZERO;
            BigDecimal currentGiftBalance = user.getGiftBalance() != null ? user.getGiftBalance() : BigDecimal.ZERO;
            BigDecimal newRechargeBalance = currentRechargeBalance.add(rechargeAmount);
            BigDecimal newGiftBalance = currentGiftBalance.add(giftAmount);
            BigDecimal newTotalBalance = newRechargeBalance.add(newGiftBalance);
            LambdaUpdateWrapper<User> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.eq(User::getId, userId)
                    .eq(User::getRechargeBalance, currentRechargeBalance)
                    .eq(User::getGiftBalance, currentGiftBalance)
                    .set(User::getRechargeBalance, newRechargeBalance)
                    .set(User::getGiftBalance, newGiftBalance)
                    .set(User::getBalance, newTotalBalance);
            int updated = userMapper.update(null, updateWrapper);
            if (updated > 0) {
                return;
            }
            retryCount++;
            if (retryCount < MAX_RETRY_TIMES) {
                try {
                    Thread.sleep(50 * retryCount);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    throw new BizException(ErrorCode.INTERNAL_ERROR);
                }
            }
        }
        throw new BizException(ErrorCode.BALANCE_UPDATE_FAILED);
    }

    private BigDecimal calculateBonus(BigDecimal amount) {
        List<RechargePackage> packages = rechargePackageMapper.selectList(
                new LambdaQueryWrapper<RechargePackage>()
                        .eq(RechargePackage::getStatus, 1)
                        .orderByAsc(RechargePackage::getPrice)
        );
        if (packages != null && !packages.isEmpty()) {
            BigDecimal bestBonus = BigDecimal.ZERO;
            for (RechargePackage pkg : packages) {
                if (pkg.getPrice() != null && amount.compareTo(pkg.getPrice()) >= 0) {
                    BigDecimal pkgBonus = pkg.getBonusCoins() != null ? new BigDecimal(pkg.getBonusCoins()) : BigDecimal.ZERO;
                    if (pkgBonus.compareTo(bestBonus) > 0) {
                        bestBonus = pkgBonus;
                    }
                }
            }
            return bestBonus;
        }
        if (amount.compareTo(new BigDecimal("500")) >= 0) {
            return REWARD_500;
        } else if (amount.compareTo(new BigDecimal("200")) >= 0) {
            return REWARD_200;
        } else if (amount.compareTo(new BigDecimal("100")) >= 0) {
            return REWARD_100;
        } else if (amount.compareTo(new BigDecimal("50")) >= 0) {
            return REWARD_50;
        }
        return BigDecimal.ZERO;
    }

    @Override
    public BigDecimal getBalance(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BizException(ErrorCode.USER_NOT_FOUND);
        }
        return getTotalBalance(user);
    }

    @Override
    public Map<String, BigDecimal> getBalanceDetail(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BizException(ErrorCode.USER_NOT_FOUND);
        }
        Map<String, BigDecimal> detail = new java.util.HashMap<>();
        detail.put("rechargeBalance", user.getRechargeBalance() != null ? user.getRechargeBalance() : BigDecimal.ZERO);
        detail.put("giftBalance", user.getGiftBalance() != null ? user.getGiftBalance() : BigDecimal.ZERO);
        detail.put("totalBalance", getTotalBalance(user));
        return detail;
    }

    private BigDecimal getTotalBalance(User user) {
        BigDecimal rechargeBalance = user.getRechargeBalance() != null ? user.getRechargeBalance() : BigDecimal.ZERO;
        BigDecimal giftBalance = user.getGiftBalance() != null ? user.getGiftBalance() : BigDecimal.ZERO;
        return rechargeBalance.add(giftBalance);
    }

    @Override
    public Page<Recharge> getRechargeList(Long userId, int page, int size) {
        Page<Recharge> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Recharge> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Recharge::getUserId, userId)
                .orderByDesc(Recharge::getCreateTime);
        return rechargeMapper.selectPage(pageParam, wrapper);
    }

    @Override
    public Page<RechargeOrderVO> getRechargeOrderList(Long userId, int page, int size) {
        Page<Recharge> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Recharge> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Recharge::getUserId, userId)
                .orderByDesc(Recharge::getCreateTime);
        Page<Recharge> result = rechargeMapper.selectPage(pageParam, wrapper);

        Page<RechargeOrderVO> voPage = new Page<>(result.getCurrent(), result.getSize(), result.getTotal());
        voPage.setRecords(result.getRecords().stream().map(this::toRechargeOrderVO).collect(java.util.stream.Collectors.toList()));
        return voPage;
    }

    private RechargeOrderVO toRechargeOrderVO(Recharge recharge) {
        PaymentChannelEnum channelEnum = PaymentChannelEnum.fromCode(recharge.getPaymentChannel());
        PaymentStatusEnum statusEnum = PaymentStatusEnum.fromCode(recharge.getStatus());

        return RechargeOrderVO.builder()
                .id(recharge.getId())
                .orderNo(recharge.getOrderNo())
                .amount(recharge.getAmount())
                .bonus(recharge.getBonus())
                .totalAmount(recharge.getActualAmount())
                .paymentChannel(recharge.getPaymentChannel())
                .paymentChannelDesc(channelEnum != null ? channelEnum.getDescription() : "未知")
                .status(recharge.getStatus())
                .statusDesc(statusEnum != null ? statusEnum.getDescription() : "未知")
                .thirdPartyOrderNo(recharge.getThirdPartyOrderNo())
                .paymentTime(recharge.getPaymentTime())
                .expireTime(recharge.getExpireTime())
                .createTime(recharge.getCreateTime())
                .build();
    }
}
