package com.novel.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class AuthorPricingConfigDTO {
    private Long authorId;

    private BigDecimal pricePerThousandWords;

    private Integer minChapterPrice;

    private Integer maxChapterPrice;

    private Integer maxBookPrice;

    private Integer freeChaptersCount;

    private Integer vipChaptersEnabled;

    private Integer customPricingEnabled;

    private Integer status;
}