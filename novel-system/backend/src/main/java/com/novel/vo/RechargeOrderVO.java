package com.novel.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RechargeOrderVO {
    private Long id;
    private String orderNo;
    private BigDecimal amount;
    private BigDecimal bonus;
    private BigDecimal totalAmount;
    private String paymentChannel;
    private String paymentChannelDesc;
    private Integer status;
    private String statusDesc;
    private String thirdPartyOrderNo;
    private LocalDateTime paymentTime;
    private LocalDateTime expireTime;
    private LocalDateTime createTime;
}
