package com.novel.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("pricing_strategy")
public class PricingStrategy {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String strategyName;
    private String strategyCode;
    private BigDecimal basePricePerThousandWords;
    private Integer freeChaptersCount;
    private BigDecimal wholeBookDiscountRate;
    private Integer minChapterPrice;
    private Integer maxChapterPrice;
    private BigDecimal hotNovelPremiumRate;
    private BigDecimal vipAuthorDiscountRate;
    private Integer wordCountThresholdLow;
    private Integer wordCountThresholdHigh;
    private BigDecimal longNovelDiscountRate;
    private String categoryAdjustments;
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
