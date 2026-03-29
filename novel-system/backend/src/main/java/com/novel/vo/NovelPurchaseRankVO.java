package com.novel.vo;

import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;

@Data
@Builder
public class NovelPurchaseRankVO {
    private Long novelId;
    private String novelTitle;
    private String author;
    private Long purchaseCount;
    private BigDecimal totalAmount;
}
