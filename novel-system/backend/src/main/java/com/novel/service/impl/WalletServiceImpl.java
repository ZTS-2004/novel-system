package com.novel.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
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

    @Override
    @Transactional
    public BigDecimal recharge(Long userId, RechargeDTO dto) {
        if (dto.getAmount() == null || dto.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BizException(400, "充值金额必须大于 0");
        }

        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BizException(404, "用户不存在");
        }

        BigDecimal bonus = calculateBonus(dto.getAmount());
        BigDecimal totalAmount = dto.getAmount().add(bonus);

        Recharge recharge = new Recharge();
        recharge.setUserId(userId);
        recharge.setAmount(dto.getAmount());
        recharge.setBonus(bonus);
        recharge.setOrderNo(UUID.randomUUID().toString().replace("-", "").toUpperCase());
        recharge.setStatus(1);
        recharge.setCreateTime(LocalDateTime.now());
        rechargeMapper.insert(recharge);

        BigDecimal currentBalance = user.getBalance();
        LambdaUpdateWrapper<User> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(User::getId, userId)
                .eq(User::getBalance, currentBalance)
                .set(User::getBalance, currentBalance.add(totalAmount));
        int updated = userMapper.update(null, updateWrapper);
        if (updated == 0) {
            throw new BizException(500, "余额更新失败，请稍后重试");
        }

        logger.info("用户[{}]充值成功：充值金额={}, 赠送金额={}, 到账总额={}, 订单号={}",
                userId, dto.getAmount(), bonus, totalAmount, recharge.getOrderNo());

        return currentBalance.add(totalAmount);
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
            throw new BizException(404, "用户不存在");
        }
        return user.getBalance();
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