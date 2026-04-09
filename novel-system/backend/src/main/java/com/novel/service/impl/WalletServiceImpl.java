package com.novel.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.novel.common.enums.ErrorCode;
import com.novel.dto.RechargeDTO;
import com.novel.entity.Recharge;
import com.novel.entity.User;
import com.novel.exception.BizException;
import com.novel.mapper.RechargeMapper;
import com.novel.mapper.UserMapper;
import com.novel.service.WalletService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

@Service
public class WalletServiceImpl implements WalletService {
    private static final Logger logger = LoggerFactory.getLogger(WalletServiceImpl.class);

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private RechargeMapper rechargeMapper;

    private static final BigDecimal REWARD_50 = new BigDecimal("3");
    private static final BigDecimal REWARD_100 = new BigDecimal("10");
    private static final BigDecimal REWARD_200 = new BigDecimal("30");
    private static final BigDecimal REWARD_500 = new BigDecimal("100");

    private static final int MAX_RETRY_TIMES = 3;

    @Override
    @Transactional
    public BigDecimal recharge(Long userId, RechargeDTO dto) {
        if (dto.getAmount() == null || dto.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BizException(ErrorCode.INVALID_AMOUNT);
        }

        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BizException(ErrorCode.USER_NOT_FOUND);
        }

        BigDecimal bonus = calculateBonus(dto.getAmount());
        BigDecimal rechargeAmount = dto.getAmount();
        BigDecimal totalAmount = rechargeAmount.add(bonus);

        String orderNo = UUID.randomUUID().toString().replace("-", "").toUpperCase();

        Recharge recharge = new Recharge();
        recharge.setUserId(userId);
        recharge.setAmount(rechargeAmount);
        recharge.setBonus(bonus);
        recharge.setOrderNo(orderNo);
        recharge.setStatus(0);
        recharge.setCreateTime(LocalDateTime.now());
        recharge.setExpireTime(LocalDateTime.now().plusMinutes(30));
        rechargeMapper.insert(recharge);

        logger.info("用户[{}]创建充值订单：充值金额={}, 赠送金额={}, 应到账总额={}, 订单号={}, 状态=待支付",
                userId, rechargeAmount, bonus, totalAmount, recharge.getOrderNo());

        try {
            doRechargeWithRetry(userId, rechargeAmount, bonus);

            recharge.setStatus(1);
            recharge.setUpdateTime(LocalDateTime.now());
            rechargeMapper.updateById(recharge);
            logger.info("用户[{}]充值成功，订单号={}", userId, orderNo);
        } catch (Exception e) {
            logger.error("用户[{}]充值失败，订单号={}，错误={}", userId, orderNo, e.getMessage());
            recharge.setStatus(2);
            recharge.setUpdateTime(LocalDateTime.now());
            rechargeMapper.updateById(recharge);
            throw new BizException(ErrorCode.RECHARGE_FAILED);
        }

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
            LambdaUpdateWrapper<User> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.eq(User::getId, userId)
                    .eq(User::getRechargeBalance, currentRechargeBalance)
                    .eq(User::getGiftBalance, currentGiftBalance)
                    .set(User::getRechargeBalance, newRechargeBalance)
                    .set(User::getGiftBalance, newGiftBalance);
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
        if (recharge.getStatus() == 1) {
            User user = userMapper.selectById(userId);
            return getTotalBalance(user);
        }
        if (recharge.getStatus() == 2) {
            throw new BizException(ErrorCode.CONFLICT);
        }
        BigDecimal totalAmount = recharge.getAmount().add(recharge.getBonus());
        doRechargeWithRetry(userId, recharge.getAmount(), recharge.getBonus());
        recharge.setStatus(1);
        rechargeMapper.updateById(recharge);
        return totalAmount;
    }

    private BigDecimal calculateBonus(BigDecimal amount) {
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
        com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Recharge> wrapper = new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<>();
        wrapper.eq(Recharge::getUserId, userId)
                .orderByDesc(Recharge::getCreateTime);
        return rechargeMapper.selectPage(pageParam, wrapper);
    }
}