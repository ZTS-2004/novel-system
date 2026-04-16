package com.novel.task;

import com.novel.entity.AuthorIncome;
import com.novel.entity.AuthorMonthlySettlement;
import com.novel.entity.PlatformIncome;
import com.novel.mapper.AuthorIncomeMapper;
import com.novel.mapper.AuthorMonthlySettlementMapper;
import com.novel.mapper.PlatformIncomeMapper;
import com.novel.service.PlatformIncomeService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Component
public class MonthlySettlementTask {

    @Autowired
    private PlatformIncomeMapper platformIncomeMapper;

    @Autowired
    private AuthorIncomeMapper authorIncomeMapper;

    @Autowired
    private AuthorMonthlySettlementMapper settlementMapper;

    @Autowired
    private PlatformIncomeService platformIncomeService;

    private static final BigDecimal AUTHOR_RATE = new BigDecimal("0.70");
    private static final BigDecimal PLATFORM_RATE = new BigDecimal("0.30");
    private static final DateTimeFormatter MONTH_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM");

    @Scheduled(cron = "0 0 1 1 * ?")
    @Transactional
    public void executeMonthlySettlement() {
        YearMonth lastMonth = YearMonth.now().minusMonths(1);
        String settleMonth = lastMonth.format(MONTH_FORMATTER);
        log.info("[月度结算] 开始执行 - settleMonth={}", settleMonth);

        try {
            platformIncomeService.batchSettle(settleMonth);

            List<PlatformIncome> unsettledIncomes = platformIncomeMapper.selectUnsettledByMonth(settleMonth);
            if (unsettledIncomes == null || unsettledIncomes.isEmpty()) {
                log.info("[月度结算] 当月无待结算收益 - settleMonth={}", settleMonth);
                return;
            }

            Map<Long, MonthIncomeSummary> authorIncomeMap = new HashMap<>();
            BigDecimal totalPlatformIncome = BigDecimal.ZERO;
            BigDecimal totalGiftSubsidy = BigDecimal.ZERO;

            for (PlatformIncome income : unsettledIncomes) {
                if (income.getAuthorId() == null) continue;

                MonthIncomeSummary summary = authorIncomeMap.computeIfAbsent(
                        income.getAuthorId(), k -> new MonthIncomeSummary());

                if ("RECHARGE".equals(income.getSource())) {
                    BigDecimal authorShare = income.getRechargeAmount().multiply(AUTHOR_RATE);
                    summary.rechargeIncome = summary.rechargeIncome.add(income.getRechargeAmount().subtract(authorShare));
                    summary.totalIncome = summary.totalIncome.add(authorShare);
                    totalPlatformIncome = totalPlatformIncome.add(authorShare);
                } else {
                    BigDecimal giftSubsidy = income.getGiftAmount().multiply(AUTHOR_RATE);
                    summary.giftSubsidy = summary.giftSubsidy.add(giftSubsidy);
                    summary.totalIncome = summary.totalIncome.add(giftSubsidy);
                    totalGiftSubsidy = totalGiftSubsidy.add(giftSubsidy);
                }
            }

            for (Map.Entry<Long, MonthIncomeSummary> entry : authorIncomeMap.entrySet()) {
                Long authorId = entry.getKey();
                MonthIncomeSummary summary = entry.getValue();

                AuthorMonthlySettlement settlement = new AuthorMonthlySettlement();
                settlement.setAuthorId(authorId);
                settlement.setSettlementMonth(settleMonth);
                settlement.setRechargeIncome(summary.rechargeIncome);
                settlement.setGiftSubsidy(summary.giftSubsidy);
                settlement.setPlatformDeduction(summary.totalIncome.multiply(PLATFORM_RATE));
                settlement.setTotalIncome(summary.totalIncome);
                settlement.setStatus(0);
                settlement.setCreateTime(LocalDateTime.now());

                settlementMapper.insert(settlement);
                log.info("[月度结算] 作者结算记录创建 - authorId={}, settleMonth={}, totalIncome={}",
                        authorId, settleMonth, summary.totalIncome);
            }

            log.info("[月度结算] 执行完成 - settleMonth={}, totalPlatformIncome={}, totalGiftSubsidy={}, authorCount={}",
                    settleMonth, totalPlatformIncome, totalGiftSubsidy, authorIncomeMap.size());

        } catch (Exception e) {
            log.error("[月度结算] 执行异常 - settleMonth={}", settleMonth, e);
            throw e;
        }
    }

    private static class MonthIncomeSummary {
        BigDecimal rechargeIncome = BigDecimal.ZERO;
        BigDecimal giftSubsidy = BigDecimal.ZERO;
        BigDecimal totalIncome = BigDecimal.ZERO;
    }
}