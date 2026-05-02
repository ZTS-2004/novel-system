package com.novel.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 定价策略实体
 */
@Data
@TableName("pricing_strategy")
public class PricingStrategy {
    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /** 策略名称 */
    private String strategyName;
    
    /** 策略编码（唯一标识） */
    private String strategyCode;
    
    /** 基础价格（每千字书币数） */
    private BigDecimal basePricePerThousandWords;
    
    /** 免费章节数 */
    private Integer freeChaptersCount;
    
    /** 整本购买折扣率（0-1之间的小数） */
    private BigDecimal wholeBookDiscountRate;
    
    /** 单章最低价格（书币） */
    private Integer minChapterPrice;
    
    /** 单章最高价格（书币） */
    private Integer maxChapterPrice;
    
    /** 热门小说溢价率 */
    private BigDecimal hotNovelPremiumRate;
    
    /** VIP作者折扣率 */
    private BigDecimal vipAuthorDiscountRate;
    
    /** 低字数阈值 */
    private Integer wordCountThresholdLow;
    
    /** 高字数阈值 */
    private Integer wordCountThresholdHigh;
    
    /** 长篇小说折扣率 */
    private BigDecimal longNovelDiscountRate;
    
    /** 分类调整系数（JSON格式） */
    private String categoryAdjustments;
    
    /** 状态：0-禁用，1-启用 */
    private Integer status;
    
    /** 创建时间 */
    private LocalDateTime createTime;
    
    /** 更新时间 */
    private LocalDateTime updateTime;
}
