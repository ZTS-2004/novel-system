package com.novel.common.util;

import com.novel.entity.Chapter;
import com.novel.entity.Novel;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 统一的价格计算工具类
 * 集中管理章节价格、小说价格的计算逻辑，消除各Service中的重复代码
 */
@Component
public class PriceCalculator {

    /** 章节价格下限（单位：分） */
    private static final BigDecimal MIN_CHAPTER_PRICE = new BigDecimal("10");
    
    /** 章节价格上限（单位：分） */
    private static final BigDecimal MAX_CHAPTER_PRICE = new BigDecimal("50");
    
    /** 默认免费章节数 */
    private static final int DEFAULT_FREE_CHAPTERS_COUNT = 3;

    /**
     * 计算章节价格（回退方案，当PricingService不可用时使用）
     * 
     * @param novel 小说实体
     * @param chapter 章节实体（可为null，此时使用默认字数估算）
     * @return 章节价格（单位：分）
     */
    public BigDecimal calculateFallbackChapterPrice(Novel novel, Chapter chapter) {
        if (novel == null) {
            return BigDecimal.ZERO;
        }
        
        BigDecimal novelPrice = novel.getPrice() != null ? novel.getPrice() : BigDecimal.ZERO;
        if (novelPrice.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }

        int wordCount = (chapter != null && chapter.getWordCount() != null) 
                ? chapter.getWordCount() : 3000;

        BigDecimal pricePerThousand = novelPrice.multiply(new BigDecimal("0.1"));
        BigDecimal chapterPrice = pricePerThousand
                .multiply(new BigDecimal(wordCount))
                .divide(new BigDecimal("1000"), 0, RoundingMode.HALF_UP);

        chapterPrice = clampChapterPrice(chapterPrice);
        return chapterPrice;
    }

    /**
     * 计算章节价格（简化版，仅基于小说价格）
     * 
     * @param novel 小说实体
     * @return 章节价格（单位：分）
     */
    public BigDecimal calculateFallbackChapterPrice(Novel novel) {
        if (novel == null) {
            return BigDecimal.ZERO;
        }
        
        BigDecimal novelPrice = novel.getPrice() != null ? novel.getPrice() : BigDecimal.ZERO;
        if (novelPrice.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }

        BigDecimal chapterPrice = novelPrice.multiply(new BigDecimal("0.1"));
        chapterPrice = clampChapterPrice(chapterPrice);
        return chapterPrice;
    }

    /**
     * 获取免费章节数量
     * 
     * @return 免费章节数量
     */
    public int getFreeChaptersCount() {
        return DEFAULT_FREE_CHAPTERS_COUNT;
    }

    /**
     * 限制章节价格在合理范围内
     */
    private BigDecimal clampChapterPrice(BigDecimal price) {
        if (price.compareTo(MIN_CHAPTER_PRICE) < 0) {
            return MIN_CHAPTER_PRICE;
        }
        if (price.compareTo(MAX_CHAPTER_PRICE) > 0) {
            return MAX_CHAPTER_PRICE;
        }
        return price;
    }
}
