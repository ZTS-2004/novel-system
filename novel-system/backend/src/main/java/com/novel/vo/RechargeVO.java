package com.novel.vo;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class RechargeVO {
    private Long id;
    private Long userId;
    private String username;
    private BigDecimal amount;
    private BigDecimal bonus;
    private Integer status;
    private String statusText;
    private String orderNo;
    private LocalDateTime createTime;
}
