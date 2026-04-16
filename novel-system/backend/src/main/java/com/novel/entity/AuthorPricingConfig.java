package com.novel.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("author_pricing_config")
public class AuthorPricingConfig {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long authorId;
    private BigDecimal pricePerThousandWords;
    private Integer minChapterPrice;
    private Integer maxChapterPrice;
    private Integer maxBookPrice;
    private Integer freeChaptersCount;
    private Integer vipChaptersEnabled;
    private Integer customPricingEnabled;
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
