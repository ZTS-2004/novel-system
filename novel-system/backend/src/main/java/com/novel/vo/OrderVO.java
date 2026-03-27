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
public class OrderVO {
    private Long id;
    private String orderNo;
    private Integer orderType;
    private Long novelId;
    private String novelTitle;
    private BigDecimal amount;
    private BigDecimal bonus;
    private Integer status;
    private String statusText;
    private String cancelReason;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}