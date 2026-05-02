package com.novel.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;
import java.math.BigDecimal;

/**
 * VIP购买DTO
 */
@Data
public class VipPurchaseDTO {
    /**
     * VIP套餐ID
     */
    @NotNull(message = "套餐ID不能为空")
    private Long packageId;
    
    /**
     * 支付金额
     */
    @NotNull(message = "支付金额不能为空")
    @Positive(message = "支付金额必须大于0")
    private BigDecimal amount;
}
