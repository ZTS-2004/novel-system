package com.novel.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PurchaseInfoVO {
    private Long novelId;
    private String novelTitle;
    private Long chapterId;
    private String chapterTitle;
    private Integer chapterOrder;
    private Boolean isFreeChapter;
    private Boolean hasPurchasedChapter;
    private Boolean hasPurchasedWhole;
    private Boolean canRead;
    private BigDecimal chapterPrice;
    private String previewContent;
    private Integer freeChaptersCount;
    private BigDecimal wholeBookOriginalPrice;
    private BigDecimal wholeBookDiscountPrice;
    private Long totalPaidChapters;
    private Long purchasedChapterCount;
    private BigDecimal wholeBookSavings;
    private BigDecimal savingsPercent;
    private List<RechargePackageVO> recommendedPackages;
}
