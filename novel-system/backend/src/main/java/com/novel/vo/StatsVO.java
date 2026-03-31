package com.novel.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StatsVO {
    private Integer totalReadCount;
    private Integer totalPurchaseCount;
    private BigDecimal totalRevenue;
    private Integer totalChapters;
}