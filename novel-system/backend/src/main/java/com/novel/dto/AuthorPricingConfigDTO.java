package com.novel.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;
import java.math.BigDecimal;

/**
 * 作者定价配置DTO
 */
@Data
public class AuthorPricingConfigDTO {
    /**
     * 作者ID
     */
    private Long authorId;

    /**
     * 每千字价格（书币）
     */
    @DecimalMin(value = "0", message = "每千字价格最低为0")
    private BigDecimal pricePerThousandWords;

    /**
     * 单章最低价格（书币）
     */
    @Min(value = 0, message = "单章最低价格不能为负数")
    private Integer minChapterPrice;

    /**
     * 单章最高价格（书币）
     */
    @Max(value = 10000, message = "单章最高价格不能超过10000书币")
    private Integer maxChapterPrice;

    /**
     * 整本最高价格（书币）
     */
    @Max(value = 50000, message = "整本最高价格不能超过50000书币")
    private Integer maxBookPrice;

    /**
     * 免费章节数
     */
    @Min(value = 0, message = "免费章节数不能为负数")
    @Max(value = 100, message = "免费章节数不能超过100章")
    private Integer freeChaptersCount;

    /**
     * 是否启用VIP章节（0-否，1-是）
     */
    private Integer vipChaptersEnabled;

    /**
     * 是否启用自定义定价（0-否，1-是）
     */
    private Integer customPricingEnabled;

    /**
     * 状态（0-禁用，1-启用）
     */
    private Integer status;
}