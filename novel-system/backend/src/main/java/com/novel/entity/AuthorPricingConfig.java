package com.novel.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 作者定价配置实体
 */
@Data
@TableName("author_pricing_config")
public class AuthorPricingConfig {
    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /** 作者ID */
    private Long authorId;
    
    /** 每千字价格（书币） */
    private BigDecimal pricePerThousandWords;
    
    /** 单章最低价格（书币） */
    private Integer minChapterPrice;
    
    /** 单章最高价格（书币） */
    private Integer maxChapterPrice;
    
    /** 整本最高价格（书币） */
    private Integer maxBookPrice;
    
    /** 免费章节数 */
    private Integer freeChaptersCount;
    
    /** 是否启用VIP章节：0-否，1-是 */
    private Integer vipChaptersEnabled;
    
    /** 是否启用自定义定价：0-否，1-是 */
    private Integer customPricingEnabled;
    
    /** 状态：0-禁用，1-启用 */
    private Integer status;
    
    /** 创建时间 */
    private LocalDateTime createTime;
    
    /** 更新时间 */
    private LocalDateTime updateTime;
}
