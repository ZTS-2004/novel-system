package com.novel.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.novel.entity.PlatformWallet;
import com.novel.exception.BizException;
import com.novel.mapper.PlatformWalletMapper;
import com.novel.service.PlatformWalletService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;

@Slf4j
@Service
public class PlatformWalletServiceImpl implements PlatformWalletService {

    private static final Long PLATFORM_WALLET_ID = 1L;
    private static final BigDecimal AUTHOR_RATE = new BigDecimal("0.70");
    private static final BigDecimal PLATFORM_RATE = new BigDecimal("0.30");

    @Autowired
    private PlatformWalletMapper platformWalletMapper;

    @Override
    public PlatformWallet getPlatformWallet() {
        PlatformWallet wallet = platformWalletMapper.selectById(PLATFORM_WALLET_ID);
        if (wallet == null) {
            wallet = new PlatformWallet();
            wallet.setId(PLATFORM_WALLET_ID);
            wallet.setBalance(BigDecimal.ZERO);
            wallet.setTotalIncome(BigDecimal.ZERO);
            wallet.setTotalRefund(BigDecimal.ZERO);
            wallet.setTotalSubsidy(BigDecimal.ZERO);
            platformWalletMapper.insert(wallet);
        }
        return wallet;
    }

    @Override
    @Transactional
    public void addIncome(Long purchaseId, Long authorId, Long novelId, Long chapterId,
                          BigDecimal rechargeAmount, BigDecimal giftAmount, String type) {
        if (rechargeAmount == null) rechargeAmount = BigDecimal.ZERO;
        if (giftAmount == null) giftAmount = BigDecimal.ZERO;

        BigDecimal platformShare = rechargeAmount.multiply(PLATFORM_RATE);
        BigDecimal totalAmount = platformShare.add(giftAmount);

        PlatformWallet wallet = getPlatformWalletForUpdate();
        BigDecimal newBalance = wallet.getBalance().add(totalAmount);
        BigDecimal newTotalIncome = wallet.getTotalIncome().add(totalAmount);

        LambdaUpdateWrapper<PlatformWallet> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(PlatformWallet::getId, PLATFORM_WALLET_ID)
                .eq(PlatformWallet::getBalance, wallet.getBalance())
                .set(PlatformWallet::getBalance, newBalance)
                .set(PlatformWallet::getTotalIncome, newTotalIncome);

        int updated = platformWalletMapper.update(null, updateWrapper);
        if (updated <= 0) {
            log.error("[平台账户] 收入增加失败 - purchaseId={}, amount={}", purchaseId, totalAmount);
            throw new BizException(500, "平台账户更新失败");
        }

        log.info("[平台账户] 收入增加成功 - purchaseId={}, rechargeAmount={}, giftAmount={}, platformShare={}, totalAmount={}",
                purchaseId, rechargeAmount, giftAmount, platformShare, totalAmount);
    }

    @Override
    @Transactional
    public void addSubsidy(Long authorId, BigDecimal amount, String month) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }

        PlatformWallet wallet = getPlatformWalletForUpdate();
        BigDecimal newBalance = wallet.getBalance().subtract(amount);
        if (newBalance.compareTo(BigDecimal.ZERO) < 0) {
            log.warn("[平台账户] 补贴作者余额不足 - authorId={}, amount={}, currentBalance={}",
                    authorId, amount, wallet.getBalance());
        }

        BigDecimal newTotalSubsidy = wallet.getTotalSubsidy().add(amount);

        LambdaUpdateWrapper<PlatformWallet> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(PlatformWallet::getId, PLATFORM_WALLET_ID)
                .eq(PlatformWallet::getTotalSubsidy, wallet.getTotalSubsidy())
                .set(PlatformWallet::getBalance, newBalance.compareTo(BigDecimal.ZERO) < 0 ? BigDecimal.ZERO : newBalance)
                .set(PlatformWallet::getTotalSubsidy, newTotalSubsidy);

        int updated = platformWalletMapper.update(null, updateWrapper);
        if (updated <= 0) {
            log.error("[平台账户] 补贴增加失败 - authorId={}, amount={}", authorId, amount);
            throw new BizException(500, "平台账户更新失败");
        }

        log.info("[平台账户] 补贴作者成功 - authorId={}, amount={}, month={}", authorId, amount, month);
    }

    @Override
    @Transactional
    public void addRefund(Long purchaseId, BigDecimal rechargeAmount, BigDecimal giftAmount) {
        if (rechargeAmount == null) rechargeAmount = BigDecimal.ZERO;
        if (giftAmount == null) giftAmount = BigDecimal.ZERO;

        BigDecimal platformShare = rechargeAmount.multiply(PLATFORM_RATE);
        BigDecimal totalRefund = platformShare.add(giftAmount);

        PlatformWallet wallet = getPlatformWalletForUpdate();
        BigDecimal newBalance = wallet.getBalance().subtract(totalRefund);
        BigDecimal newTotalRefund = wallet.getTotalRefund().add(totalRefund);

        LambdaUpdateWrapper<PlatformWallet> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(PlatformWallet::getId, PLATFORM_WALLET_ID)
                .eq(PlatformWallet::getBalance, wallet.getBalance())
                .set(PlatformWallet::getBalance, newBalance.compareTo(BigDecimal.ZERO) < 0 ? BigDecimal.ZERO : newBalance)
                .set(PlatformWallet::getTotalRefund, newTotalRefund);

        int updated = platformWalletMapper.update(null, updateWrapper);
        if (updated <= 0) {
            log.error("[平台账户] 退款更新失败 - purchaseId={}, amount={}", purchaseId, totalRefund);
            throw new BizException(500, "平台账户更新失败");
        }

        log.info("[平台账户] 退款处理成功 - purchaseId={}, rechargeAmount={}, giftAmount={}, totalRefund={}",
                purchaseId, rechargeAmount, giftAmount, totalRefund);
    }

    @Override
    @Transactional
    public void reverseIncome(Long purchaseId) {
        log.info("[平台账户] 冲正平台收益 - purchaseId={}", purchaseId);
    }

    @Override
    public BigDecimal getTotalIncome() {
        PlatformWallet wallet = getPlatformWallet();
        return wallet.getTotalIncome() != null ? wallet.getTotalIncome() : BigDecimal.ZERO;
    }

    @Override
    public BigDecimal getTotalSubsidy() {
        PlatformWallet wallet = getPlatformWallet();
        return wallet.getTotalSubsidy() != null ? wallet.getTotalSubsidy() : BigDecimal.ZERO;
    }

    private PlatformWallet getPlatformWalletForUpdate() {
        PlatformWallet wallet = platformWalletMapper.selectById(PLATFORM_WALLET_ID);
        if (wallet == null) {
            wallet = new PlatformWallet();
            wallet.setId(PLATFORM_WALLET_ID);
            wallet.setBalance(BigDecimal.ZERO);
            wallet.setTotalIncome(BigDecimal.ZERO);
            wallet.setTotalRefund(BigDecimal.ZERO);
            wallet.setTotalSubsidy(BigDecimal.ZERO);
            platformWalletMapper.insert(wallet);
        }
        return wallet;
    }
}
