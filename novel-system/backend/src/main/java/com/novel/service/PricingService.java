package com.novel.service;

import com.novel.entity.Chapter;
import com.novel.entity.Novel;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public interface PricingService {
    BigDecimal calculateChapterPrice(Novel novel, Chapter chapter);
    BigDecimal calculateWholeBookPrice(Novel novel);
    BigDecimal calculateWholeBookDiscountPrice(Novel novel, Long userId);
    BigDecimal getUpgradePrice(Long userId, Long novelId);
    int getFreeChaptersCount();
    String getChapterPreviewContent(Chapter chapter, int previewWords);
    Map<String, Object> getPurchaseInfo(Long userId, Long novelId, Long chapterId);
    List<Map<String, Object>> getRecommendedRechargePackages(BigDecimal targetAmount);
    boolean isHotNovel(Novel novel);
    boolean isVipAuthor(Novel novel);
}
