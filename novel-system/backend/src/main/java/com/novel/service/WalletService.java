package com.novel.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.novel.dto.PaymentCallbackDTO;
import com.novel.dto.RechargeDTO;
import com.novel.entity.Recharge;
import com.novel.vo.RechargeOrderVO;

import java.math.BigDecimal;
import java.util.Map;

public interface WalletService {
    RechargeOrderVO createRechargeOrder(Long userId, RechargeDTO dto);
    RechargeOrderVO processPaymentCallback(PaymentCallbackDTO dto);
    RechargeOrderVO queryPaymentStatus(Long userId, String orderNo);
    boolean cancelExpiredOrder(String orderNo);
    boolean cancelRechargeOrder(Long userId, String orderNo);
    BigDecimal refundRecharge(Long rechargeId, String reason, Long adminId);
    BigDecimal recharge(Long userId, RechargeDTO dto);
    BigDecimal confirmRecharge(Long userId, String orderNo);
    BigDecimal getBalance(Long userId);
    Map<String, BigDecimal> getBalanceDetail(Long userId);
    Page<Recharge> getRechargeList(Long userId, int page, int size);
    Page<RechargeOrderVO> getRechargeOrderList(Long userId, int page, int size);
}
