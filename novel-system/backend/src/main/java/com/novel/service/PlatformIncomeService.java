package com.novel.service;

import com.novel.entity.PlatformIncome;
import java.math.BigDecimal;
import java.util.List;

public interface PlatformIncomeService {

    void recordIncome(Long purchaseId, Long userId, Long authorId, Long novelId, Long chapterId,
                      BigDecimal rechargeAmount, BigDecimal giftAmount, String type);

    List<PlatformIncome> getUnsettledIncomes(String month);

    void batchSettle(String month);

    BigDecimal calculateMonthlySubsidy(String month);

    void reverseIncomeByPurchase(Long purchaseId);

    BigDecimal getTotalPlatformIncome();

    BigDecimal getMonthlyPlatformIncome(String month);
}
