package com.novel.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.math.BigDecimal;

/**
 * 充值DTO
 */
@Data
public class RechargeDTO {
    /**
     * 充值金额
     */
    @NotNull(message = "充值金额不能为空")
    @DecimalMin(value = "0.01", message = "充值金额最低0.01元")
    private BigDecimal amount;
    
    /**
     * 支付渠道
     */
    private String paymentChannel;
    
    /**
     * 充值套餐ID
     */
    private Long packageId;
}
