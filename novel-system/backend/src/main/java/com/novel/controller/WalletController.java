package com.novel.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.novel.common.Result;
import com.novel.dto.RechargeDTO;
import com.novel.entity.Recharge;
import com.novel.service.WalletService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/users/me/wallet")
public class WalletController {

    @Autowired
    private WalletService walletService;

    @PostMapping("/recharge")
    public Result<BigDecimal> recharge(
            @RequestAttribute("userId") Long userId,
            @Valid @RequestBody RechargeDTO dto) {
        return Result.created(walletService.recharge(userId, dto));
    }

    @PostMapping("/recharge/{orderNo}/confirm")
    public Result<BigDecimal> confirmRecharge(
            @RequestAttribute("userId") Long userId,
            @PathVariable String orderNo) {
        return Result.success(walletService.confirmRecharge(userId, orderNo));
    }

    @GetMapping("/balance")
    public Result<BigDecimal> getBalance(@RequestAttribute("userId") Long userId) {
        return Result.success(walletService.getBalance(userId));
    }

    @GetMapping("/balance/detail")
    public Result<Map<String, BigDecimal>> getBalanceDetail(@RequestAttribute("userId") Long userId) {
        Map<String, BigDecimal> detail = walletService.getBalanceDetail(userId);
        return Result.success(detail);
    }

    @GetMapping("/recharges")
    public Result<Page<Recharge>> getRechargeList(
            @RequestAttribute("userId") Long userId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<Recharge> pageResult = walletService.getRechargeList(userId, page, size);
        return Result.success(pageResult);
    }
}
