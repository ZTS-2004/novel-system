package com.novel.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.novel.entity.AuthorIncome;
import com.novel.entity.Withdrawal;
import java.math.BigDecimal;
import java.util.Map;

public interface IncomeService {
    void addIncome(Long authorId, Long novelId, Long orderId, BigDecimal amount, String type);

    void addIncomeDetailed(Long authorId, Long novelId, Long orderId, BigDecimal amount, BigDecimal platformAmount,
                           Long userId, String novelTitle, Long chapterId, String type, String source);

    BigDecimal getTotalIncome(Long authorId);
    BigDecimal getMonthIncome(Long authorId);
    BigDecimal getPendingAmount(Long authorId);
    BigDecimal getWithdrawnAmount(Long authorId);
    BigDecimal getAvailableIncome(Long authorId);
    Page<AuthorIncome> getIncomeList(Long authorId, int page, int size);
    void applyWithdrawal(Long userId, BigDecimal amount, String bankName, String bankAccount, String realName);

    void applyWithdrawalWithIdempotency(Long userId, BigDecimal amount, String bankName, String bankAccount, String realName, String requestId);
    Page<Withdrawal> getWithdrawalList(Long userId, int page, int size);
    Page<Withdrawal> getPendingWithdrawals(int page, int size);
    void approveWithdrawal(Long id, Long adminId, boolean approved, String reason);
    Page<Withdrawal> getWithdrawalHistory(Long userId, int page, int size);
    Map<String, Object> getWithdrawalStats(Long userId);
}
