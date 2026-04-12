package com.novel.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class PaymentCallbackDTO {
    @NotBlank(message = "订单号不能为空")
    private String orderNo;

    @NotBlank(message = "第三方订单号不能为空")
    private String thirdPartyOrderNo;

    @NotNull(message = "支付状态不能为空")
    private Integer paymentStatus;

    private String paymentMethod;

    private String sign;

    private String callbackData;
}
