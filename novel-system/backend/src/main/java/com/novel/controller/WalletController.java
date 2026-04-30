package com.novel.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.novel.common.Result;
import com.novel.common.ValidationUtil;
import com.novel.dto.PaymentCallbackDTO;
import com.novel.dto.RechargeDTO;
import com.novel.entity.Recharge;
import com.novel.service.WalletService;
import com.novel.vo.RechargeOrderVO;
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

    /**
     * 别名路由：/wallet/balance -> /users/me/wallet/balance
     * 兼容前端直接调用 /wallet/balance
     */
    @GetMapping("/wallet/balance")
    public Result<BigDecimal> getBalanceAlias(@RequestAttribute("userId") Long userId) {
        return Result.success(walletService.getBalance(userId));
    }

    /**
     * 别名路由：/wallet/recharge -> /users/me/wallet/recharge
     * 兼容前端直接调用 /wallet/recharge
     */
    @PostMapping("/wallet/recharge")
    public Result<RechargeOrderVO> createRechargeOrderAlias(
            @RequestAttribute("userId") Long userId,
            @Valid @RequestBody RechargeDTO dto) {
        ValidationUtil.validateRechargeAmount(dto.getAmount());
        return Result.created(walletService.createRechargeOrder(userId, dto));
    }

    @PostMapping("/recharge")
    public Result<RechargeOrderVO> createRechargeOrder(
            @RequestAttribute("userId") Long userId,
            @Valid @RequestBody RechargeDTO dto) {
        ValidationUtil.validateRechargeAmount(dto.getAmount());
        return Result.created(walletService.createRechargeOrder(userId, dto));
    }

    @PostMapping("/recharge/{orderNo}/confirm")
    public Result<BigDecimal> confirmRecharge(
            @RequestAttribute("userId") Long userId,
            @PathVariable String orderNo) {
        return Result.success(walletService.confirmRecharge(userId, orderNo));
    }

    @PostMapping("/recharge/{orderNo}/cancel")
    public Result<Boolean> cancelRechargeOrder(
            @RequestAttribute("userId") Long userId,
            @PathVariable String orderNo) {
        return Result.success(walletService.cancelRechargeOrder(userId, orderNo));
    }

    @GetMapping("/recharge/{orderNo}/status")
    public Result<RechargeOrderVO> queryPaymentStatus(
            @RequestAttribute("userId") Long userId,
            @PathVariable String orderNo) {
        return Result.success(walletService.queryPaymentStatus(userId, orderNo));
    }

    @PostMapping("/payment/callback")
    public Result<RechargeOrderVO> paymentCallback(
            @Valid @RequestBody PaymentCallbackDTO dto) {
        return Result.success(walletService.processPaymentCallback(dto));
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

    @GetMapping("/recharge-orders")
    public Result<Page<RechargeOrderVO>> getRechargeOrderList(
            @RequestAttribute("userId") Long userId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return Result.success(walletService.getRechargeOrderList(userId, page, size));
    }

    @GetMapping("/payment/channels")
    public Result<Map<String, Object>> getPaymentChannels() {
        Map<String, Object> channels = new HashMap<>();
        channels.put("channels", java.util.Arrays.asList(
                Map.of("code", "BALANCE", "name", "余额支付", "sortOrder", 0),
                Map.of("code", "ALIPAY", "name", "支付宝", "sortOrder", 1),
                Map.of("code", "WECHAT", "name", "微信支付", "sortOrder", 2),
                Map.of("code", "BANK_CARD", "name", "银行卡", "sortOrder", 3)
        ));
        return Result.success(channels);
    }
}
