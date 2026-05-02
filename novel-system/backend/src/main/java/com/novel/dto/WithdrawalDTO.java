package com.novel.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.math.BigDecimal;

/**
 * 提现申请DTO
 */
@Data
public class WithdrawalDTO {
    /**
     * 提现金额
     */
    @NotNull(message = "提现金额不能为空")
    @DecimalMin(value = "100", message = "最低提现金额为100元")
    @DecimalMax(value = "100000", message = "单次提现金额不能超过100000元")
    private BigDecimal amount;

    /**
     * 真实姓名
     */
    @NotBlank(message = "真实姓名不能为空")
    private String realName;

    /**
     * 开户银行
     */
    @NotBlank(message = "开户银行不能为空")
    private String bankName;

    /**
     * 银行卡号
     */
    @NotBlank(message = "银行卡号不能为空")
    private String bankCard;

    /**
     * 请求唯一ID（用于幂等性保障）
     */
    private String requestId;
}
