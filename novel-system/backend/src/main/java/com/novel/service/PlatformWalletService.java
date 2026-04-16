package com.novel.service;

import com.novel.entity.PlatformWallet;
import java.math.BigDecimal;

public interface PlatformWalletService {

    PlatformWallet getPlatformWallet();

    void addIncome(Long purchaseId, Long authorId, Long novelId, Long chapterId,
                   BigDecimal rechargeAmount, BigDecimal giftAmount, String type);

    void addSubsidy(Long authorId, BigDecimal amount, String month);

    void addRefund(Long purchaseId, BigDecimal rechargeAmount, BigDecimal giftAmount);

    void reverseIncome(Long purchaseId);

    BigDecimal getTotalIncome();

    BigDecimal getTotalSubsidy();
}
