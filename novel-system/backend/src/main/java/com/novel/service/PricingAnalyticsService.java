package com.novel.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public interface PricingAnalyticsService {
    void recordPurchase(Long novelId, Long chapterId, Integer purchaseType, BigDecimal amount, Long userId);
    Map<String, Object> getNovelPricingStats(Long novelId, int days);
    Map<String, Object> getPlatformPricingStats(int days);
    List<Map<String, Object>> getTopSellingNovels(int days, int limit);
    Map<String, Object> getPriceElasticityData(Long novelId);
    boolean shouldRunABTest(String testCode);
    String getUserTestGroup(String testCode, Long userId);
    Map<String, Object> getTestResults(String testCode);
}
