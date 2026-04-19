package com.novel.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.novel.common.Result;
import com.novel.entity.AuthorIncome;
import com.novel.entity.Withdrawal;
import com.novel.service.IncomeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/authors/me/income")
public class IncomeController {

    @Autowired
    private IncomeService incomeService;

    @GetMapping("/stats")
    public Result<Map<String, Object>> getIncomeStats(@RequestAttribute("userId") Long userId) {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalIncome", incomeService.getTotalIncome(userId));
        stats.put("monthIncome", incomeService.getMonthIncome(userId));
        stats.put("pendingAmount", incomeService.getPendingAmount(userId));
        stats.put("withdrawnAmount", incomeService.getWithdrawnAmount(userId));
        stats.put("availableBalance", incomeService.getAvailableIncome(userId));
        return Result.success(stats);
    }

    @GetMapping("/records")
    public Result<Page<AuthorIncome>> getIncomeList(
            @RequestAttribute("userId") Long userId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return Result.success(incomeService.getIncomeList(userId, page, size));
    }

    @PostMapping("/withdrawals")
    public Result<Void> applyWithdrawal(
            @RequestAttribute("userId") Long userId,
            @RequestBody Map<String, Object> params) {
        if (params == null || !params.containsKey("amount")) {
            return com.novel.common.Result.badRequest("提现金额不能为空");
        }
        BigDecimal amount = new BigDecimal(params.get("amount").toString());
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            return com.novel.common.Result.badRequest("提现金额必须大于0");
        }
        if (amount.compareTo(new BigDecimal("100000")) > 0) {
            return com.novel.common.Result.badRequest("单次提现金额不能超过100000");
        }
        String bankName = params.getOrDefault("bankName", "").toString();
        String bankCard = params.getOrDefault("bankCard", "").toString();
        String realName = params.getOrDefault("realName", "").toString();
        incomeService.applyWithdrawal(userId, amount, bankName, bankCard, realName);
        return Result.created(null);
    }

    @GetMapping("/withdrawals/stats")
    public Result<Map<String, Object>> getWithdrawalStats(@RequestAttribute("userId") Long userId) {
        Map<String, Object> stats = incomeService.getWithdrawalStats(userId);
        return Result.success(stats);
    }

    @GetMapping("/withdrawals")
    public Result<Page<Withdrawal>> getWithdrawalList(
            @RequestAttribute("userId") Long userId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return Result.success(incomeService.getWithdrawalList(userId, page, size));
    }

    @GetMapping("/withdrawals/history")
    public Result<Page<Withdrawal>> getWithdrawalHistory(
            @RequestAttribute("userId") Long userId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return Result.success(incomeService.getWithdrawalHistory(userId, page, size));
    }
}
