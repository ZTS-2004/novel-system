package com.novel.vo;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class PurchaseVO {
    private Long id;
    private Long userId;
    private String username;
    private Long novelId;
    private String novelTitle;
    private Long chapterId;
    private String chapterTitle;
    private BigDecimal amount;
    private Integer status;
    private String statusText;
    private String cancelReason;
    private String operateName;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
