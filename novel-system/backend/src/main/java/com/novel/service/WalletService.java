package com.novel.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.novel.dto.RechargeDTO;
import com.novel.entity.Recharge;
import java.math.BigDecimal;
import java.util.Map;

public interface WalletService {
    BigDecimal recharge(Long userId, RechargeDTO dto);
    BigDecimal confirmRecharge(Long userId, String orderNo);
    BigDecimal getBalance(Long userId);
    Map<String, BigDecimal> getBalanceDetail(Long userId);
    Page<Recharge> getRechargeList(Long userId, int page, int size);
}