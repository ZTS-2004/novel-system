package com.novel.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.novel.common.enums.ErrorCode;
import com.novel.dto.VipPurchaseDTO;
import com.novel.entity.User;
import com.novel.entity.VipMember;
import com.novel.entity.VipPackage;
import com.novel.exception.BizException;
import com.novel.mapper.UserMapper;
import com.novel.mapper.VipMemberMapper;
import com.novel.mapper.VipPackageMapper;
import com.novel.service.VipService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class VipServiceImpl implements VipService {
    private static final Logger logger = LoggerFactory.getLogger(VipServiceImpl.class);

    @Autowired
    private VipPackageMapper vipPackageMapper;

    @Autowired
    private VipMemberMapper vipMemberMapper;

    @Autowired
    private UserMapper userMapper;

    @Override
    public List<VipPackage> getAvailablePackages() {
        LambdaQueryWrapper<VipPackage> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(VipPackage::getStatus, 1)
               .orderByAsc(VipPackage::getSortOrder);
        return vipPackageMapper.selectList(wrapper);
    }

    @Override
    public VipMember getMemberStatus(Long userId) {
        LambdaQueryWrapper<VipMember> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(VipMember::getUserId, userId)
               .eq(VipMember::getStatus, 1)
               .gt(VipMember::getEndTime, LocalDateTime.now())
               .orderByDesc(VipMember::getEndTime)
               .last("LIMIT 1");
        return vipMemberMapper.selectOne(wrapper);
    }

    @Override
    public boolean isVipActive(Long userId) {
        return getMemberStatus(userId) != null;
    }

    @Override
    public VipPackage getCurrentPackage(Long userId) {
        VipMember member = getMemberStatus(userId);
        if (member == null) {
            return null;
        }
        return vipPackageMapper.selectById(member.getPackageId());
    }

    @Override
    @Transactional
    public VipMember activateVip(Long userId, VipPurchaseDTO dto) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            logger.error("[VIP] User not found - userId={}", userId);
            throw new BizException(ErrorCode.USER_NOT_FOUND);
        }

        VipPackage pkg = vipPackageMapper.selectById(dto.getPackageId());
        if (pkg == null || pkg.getStatus() != 1) {
            logger.error("[VIP] Package not available - packageId={}", dto.getPackageId());
            throw new BizException(ErrorCode.BAD_REQUEST, "VIP package not available");
        }

        BigDecimal price = pkg.getPrice();
        BigDecimal rechargeBalance = user.getRechargeBalance() != null ? user.getRechargeBalance() : BigDecimal.ZERO;
        BigDecimal giftBalance = user.getGiftBalance() != null ? user.getGiftBalance() : BigDecimal.ZERO;
        BigDecimal totalBalance = rechargeBalance.add(giftBalance);

        if (totalBalance.compareTo(price) < 0) {
            logger.warn("[VIP] Insufficient balance - userId={}, balance={}, price={}", userId, totalBalance, price);
            throw new BizException(ErrorCode.INSUFFICIENT_BALANCE);
        }

        BigDecimal deductFromRecharge = price.min(rechargeBalance);
        BigDecimal deductFromGift = price.subtract(deductFromRecharge);

        BigDecimal newRechargeBalance = rechargeBalance.subtract(deductFromRecharge);
        BigDecimal newGiftBalance = giftBalance.subtract(deductFromGift);
        BigDecimal newTotalBalance = newRechargeBalance.add(newGiftBalance);

        LambdaUpdateWrapper<User> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(User::getId, userId)
                .eq(User::getRechargeBalance, rechargeBalance)
                .eq(User::getGiftBalance, giftBalance)
                .set(User::getRechargeBalance, newRechargeBalance)
                .set(User::getGiftBalance, newGiftBalance)
                .set(User::getBalance, newTotalBalance);
        userMapper.update(null, updateWrapper);

        logger.info("[VIP] Balance deducted - userId={}, amount={}, rechargeBalance={}, giftBalance={}, totalBalance={}",
                userId, price, newRechargeBalance, newGiftBalance, newTotalBalance);

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime endTime = now.plusDays(pkg.getDurationDays());

        VipMember existingMember = getMemberStatus(userId);
        if (existingMember != null) {
            endTime = existingMember.getEndTime().plusDays(pkg.getDurationDays());
        }

        VipMember member = new VipMember();
        member.setUserId(userId);
        member.setPackageId(dto.getPackageId());
        member.setStartTime(now);
        member.setEndTime(endTime);
        member.setStatus(1);
        vipMemberMapper.insert(member);

        logger.info("[VIP] Member activated - userId={}, packageId={}, endTime={}", userId, dto.getPackageId(), endTime);
        return member;
    }
}
