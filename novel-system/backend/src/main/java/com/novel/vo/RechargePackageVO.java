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
public class RechargePackageVO {
    private Long id;
    private BigDecimal price;
    private Integer coins;
    private Integer bonusCoins;
    private Integer totalCoins;
    private Boolean recommended;
    private String packageName;
    private Boolean sufficient;
}
