package com.novel.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.novel.entity.PlatformIncome;
import com.novel.entity.PlatformWallet;
import com.novel.mapper.PlatformIncomeMapper;
import com.novel.mapper.PlatformWalletMapper;
import com.novel.service.PlatformIncomeService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Slf4j
@Service
public class PlatformIncomeServiceImpl implements PlatformIncomeService {

    private static final String RECHARGE = "RECHARGE";
    private static final String GIFT = "GIFT";
    private static final BigDecimal AUTHOR_RATE = new BigDecimal("0.70");
    private static final BigDecimal PLATFORM_RATE = new BigDecimal("0.30");
    private static final Long PLATFORM_WALLET_ID = 1L;

    @Autowired
    private PlatformIncomeMapper platformIncomeMapper;

    @Autowired
    private PlatformWalletMapper platformWalletMapper;

    @Override
    @Transactional
    public void recordIncome(Long purchaseId, Long userId, Long authorId, Long novelId, Long chapterId,
                              BigDecimal rechargeAmount, BigDecimal giftAmount, String type) {
        if (rechargeAmount == null) rechargeAmount = BigDecimal.ZERO;
        if (giftAmount == null) giftAmount = BigDecimal.ZERO;

        BigDecimal platformAmount = rechargeAmount.multiply(PLATFORM_RATE);

        PlatformIncome income = new PlatformIncome();
        income.setPurchaseId(purchaseId);
        income.setUserId(userId);
        income.setAuthorId(authorId);
        income.setNovelId(novelId);
        income.setChapterId(chapterId);
        income.setAmount(platformAmount);
        income.setRechargeAmount(rechargeAmount);
        income.setGiftAmount(giftAmount);
        income.setType(type);
        income.setSource(rechargeAmount.compareTo(BigDecimal.ZERO) > 0 ? RECHARGE : GIFT);
        income.setStatus(1);
        income.setSettleStatus(0);
        income.setCreateTime(LocalDateTime.now());
        platformIncomeMapper.insert(income);

        PlatformWallet wallet = getPlatformWalletForUpdate();
        BigDecimal totalAmount = platformAmount.add(giftAmount);
        BigDecimal newBalance = wallet.getBalance().add(totalAmount);
        BigDecimal newTotalIncome = wallet.getTotalIncome().add(totalAmount);
        BigDecimal newRechargeIncome = (wallet.getRechargeIncome() != null ? wallet.getRechargeIncome() : BigDecimal.ZERO).add(rechargeAmount);
        BigDecimal newGiftIncome = (wallet.getGiftIncome() != null ? wallet.getGiftIncome() : BigDecimal.ZERO).add(giftAmount);

        LambdaUpdateWrapper<PlatformWallet> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(PlatformWallet::getId, PLATFORM_WALLET_ID)
                .eq(PlatformWallet::getBalance, wallet.getBalance())
                .set(PlatformWallet::getBalance, newBalance)
                .set(PlatformWallet::getTotalIncome, newTotalIncome)
                .set(PlatformWallet::getRechargeIncome, newRechargeIncome)
                .set(PlatformWallet::getGiftIncome, newGiftIncome);
        platformWalletMapper.update(null, updateWrapper);

        log.info("[平台收益] 记录成功 - purchaseId={}, authorId={}, rechargeAmount={}, giftAmount={}, platformAmount={}",
                purchaseId, authorId, rechargeAmount, giftAmount, platformAmount);
    }

    @Override
    public List<PlatformIncome> getUnsettledIncomes(String month) {
        return platformIncomeMapper.selectUnsettledByMonth(month);
    }

    @Override
    @Transactional
    public void batchSettle(String month) {
        List<PlatformIncome> unsettledIncomes = getUnsettledIncomes(month);
        if (unsettledIncomes == null || unsettledIncomes.isEmpty()) {
            log.info("[平台收益] 当月无未结算收益 - month={}", month);
            return;
        }

        List<Long> ids = unsettledIncomes.stream()
                .map(PlatformIncome::getId)
                .toList();

        int updated = platformIncomeMapper.batchUpdateSettleStatus(ids, month);
        log.info("[平台收益] 批量结算完成 - month={}, count={}", month, updated);
    }

    @Override
    public BigDecimal calculateMonthlySubsidy(String month) {
        List<PlatformIncome> unsettledIncomes = getUnsettledIncomes(month);

        BigDecimal totalGiftSubsidy = unsettledIncomes.stream()
                .map(PlatformIncome::getGiftAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .multiply(AUTHOR_RATE);

        log.info("[平台收益] 月度补贴计算 - month={}, totalGiftSubsidy={}", month, totalGiftSubsidy);
        return totalGiftSubsidy;
    }

    @Override
    @Transactional
    public void reverseIncomeByPurchase(Long purchaseId) {
        log.info("[平台收益] 冲正收益 - purchaseId={}", purchaseId);
    }

    @Override
    public BigDecimal getTotalPlatformIncome() {
        PlatformWallet wallet = platformWalletMapper.selectById(PLATFORM_WALLET_ID);
        return wallet != null && wallet.getTotalIncome() != null ? wallet.getTotalIncome() : BigDecimal.ZERO;
    }

    @Override
    public BigDecimal getMonthlyPlatformIncome(String month) {
        List<PlatformIncome> incomes = platformIncomeMapper.selectUnsettledByMonth(month);
        return incomes.stream()
                .map(PlatformIncome::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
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
