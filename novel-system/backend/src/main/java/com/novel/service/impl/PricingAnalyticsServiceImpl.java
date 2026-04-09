package com.novel.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.novel.entity.*;
import com.novel.mapper.*;
import com.novel.service.PricingAnalyticsService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class PricingAnalyticsServiceImpl implements PricingAnalyticsService {
    private static final Logger logger = LoggerFactory.getLogger(PricingAnalyticsServiceImpl.class);

    @Autowired
    private PurchaseMapper purchaseMapper;

    @Autowired
    private NovelMapper novelMapper;

    @Autowired
    private ChapterMapper chapterMapper;

    @Autowired
    private PurchaseStatisticsMapper purchaseStatisticsMapper;

    @Autowired
    private AbTestConfigMapper abTestConfigMapper;

    @Override
    public void recordPurchase(Long novelId, Long chapterId, Integer purchaseType, BigDecimal amount, Long userId) {
        try {
            LocalDate today = LocalDate.now();
            
            LambdaQueryWrapper<PurchaseStatistics> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(PurchaseStatistics::getStatDate, today)
                   .eq(PurchaseStatistics::getNovelId, novelId)
                   .eq(PurchaseStatistics::getPurchaseType, purchaseType);
            if (chapterId != null) {
                wrapper.eq(PurchaseStatistics::getChapterId, chapterId);
            } else {
                wrapper.isNull(PurchaseStatistics::getChapterId);
            }
            
            PurchaseStatistics stats = purchaseStatisticsMapper.selectOne(wrapper);
            
            if (stats == null) {
                stats = new PurchaseStatistics();
                stats.setStatDate(today);
                stats.setNovelId(novelId);
                stats.setChapterId(chapterId);
                stats.setPurchaseType(purchaseType);
                stats.setPurchaseCount(1);
                stats.setTotalAmount(amount);
                stats.setUniqueUsers(1);
                stats.setAvgPrice(amount);
                stats.setConversionRate(BigDecimal.ZERO);
                stats.setCreateTime(LocalDateTime.now());
                purchaseStatisticsMapper.insert(stats);
            } else {
                stats.setPurchaseCount(stats.getPurchaseCount() + 1);
                stats.setTotalAmount(stats.getTotalAmount().add(amount));
                
                Set<Long> uniqueUserIds = getUniqueUsersForStats(novelId, chapterId, purchaseType, today);
                uniqueUserIds.add(userId);
                stats.setUniqueUsers(uniqueUserIds.size());
                
                if (stats.getPurchaseCount() > 0) {
                    stats.setAvgPrice(stats.getTotalAmount()
                            .divide(new BigDecimal(stats.getPurchaseCount()), 2, RoundingMode.HALF_UP));
                }
                
                purchaseStatisticsMapper.updateById(stats);
            }

            logger.info("记录购买统计: 小说ID={}, 章节ID={}, 类型={}, 金额={}", 
                    novelId, chapterId, purchaseType, amount);
        } catch (Exception e) {
            logger.error("记录购买统计失败", e);
        }
    }

    private Set<Long> getUniqueUsersForStats(Long novelId, Long chapterId, Integer purchaseType, LocalDate date) {
        LambdaQueryWrapper<Purchase> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Purchase::getNovelId, novelId)
               .eq(Purchase::getStatus, 1)
               .ge(Purchase::getCreateTime, date.atStartOfDay())
               .lt(Purchase::getCreateTime, date.plusDays(1).atStartOfDay());
        
        if (chapterId != null) {
            wrapper.eq(Purchase::getChapterId, chapterId);
        } else {
            wrapper.isNull(Purchase::getChapterId);
        }
        
        List<Purchase> purchases = purchaseMapper.selectList(wrapper);
        return purchases.stream()
                .map(Purchase::getUserId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
    }

    @Override
    public Map<String, Object> getNovelPricingStats(Long novelId, int days) {
        Map<String, Object> stats = new HashMap<>();
        
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusDays(days);
        
        LambdaQueryWrapper<Purchase> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Purchase::getNovelId, novelId)
               .eq(Purchase::getStatus, 1)
               .ge(Purchase::getCreateTime, startDate.atStartOfDay())
               .le(Purchase::getCreateTime, endDate.atTime(LocalTime.MAX));
        
        List<Purchase> purchases = purchaseMapper.selectList(wrapper);
        
        Novel novel = novelMapper.selectById(novelId);
        
        long totalPurchases = purchases.size();
        BigDecimal totalRevenue = purchases.stream()
                .map(p -> p.getAmount() != null ? p.getAmount() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        long uniqueBuyers = purchases.stream()
                .map(Purchase::getUserId)
                .distinct()
                .count();
        
        long chapterPurchases = purchases.stream()
                .filter(p -> p.getChapterId() != null)
                .count();
        
        long wholeBookPurchases = purchases.stream()
                .filter(p -> p.getChapterId() == null)
                .count();
        
        BigDecimal avgPrice = totalPurchases > 0 ?
                totalRevenue.divide(new BigDecimal(totalPurchases), 2, RoundingMode.HALF_UP) :
                BigDecimal.ZERO;
        
        LambdaQueryWrapper<Chapter> chapterWrapper = new LambdaQueryWrapper<>();
        chapterWrapper.eq(Chapter::getNovelId, novelId).eq(Chapter::getStatus, 1);
        Long totalChapters = chapterMapper.selectCount(chapterWrapper);
        
        stats.put("novelId", novelId);
        stats.put("novelTitle", novel != null ? novel.getTitle() : "未知");
        stats.put("period", days + "天");
        stats.put("totalPurchases", totalPurchases);
        stats.put("totalRevenue", totalRevenue);
        stats.put("uniqueBuyers", uniqueBuyers);
        stats.put("chapterPurchases", chapterPurchases);
        stats.put("wholeBookPurchases", wholeBookPurchases);
        stats.put("avgPrice", avgPrice);
        stats.put("totalChapters", totalChapters);
        stats.put("conversionRate", calculateConversionRate(novelId, days));
        
        return stats;
    }

    @Override
    public Map<String, Object> getPlatformPricingStats(int days) {
        Map<String, Object> stats = new HashMap<>();
        
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusDays(days);
        
        LambdaQueryWrapper<Purchase> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Purchase::getStatus, 1)
               .ge(Purchase::getCreateTime, startDate.atStartOfDay())
               .le(Purchase::getCreateTime, endDate.atTime(LocalTime.MAX));
        
        List<Purchase> allPurchases = purchaseMapper.selectList(wrapper);
        
        long totalPurchases = allPurchases.size();
        BigDecimal totalRevenue = allPurchases.stream()
                .map(p -> p.getAmount() != null ? p.getAmount() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        long uniqueBuyers = allPurchases.stream()
                .map(Purchase::getUserId)
                .distinct()
                .count();
        
        Map<Long, Long> novelPurchaseCounts = allPurchases.stream()
                .collect(Collectors.groupingBy(Purchase::getNovelId, Collectors.counting()));
        
        Long topNovelId = novelPurchaseCounts.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse(null);
        
        BigDecimal arpu = uniqueBuyers > 0 ?
                totalRevenue.divide(new BigDecimal(uniqueBuyers), 2, RoundingMode.HALF_UP) :
                BigDecimal.ZERO;
        
        stats.put("period", days + "天");
        stats.put("totalPurchases", totalPurchases);
        stats.put("totalRevenue", totalRevenue);
        stats.put("uniqueBuyers", uniqueBuyers);
        stats.put("arpu", arpu);
        stats.put("topNovelId", topNovelId);
        stats.put("activeNovels", novelPurchaseCounts.size());
        
        return stats;
    }

    @Override
    public List<Map<String, Object>> getTopSellingNovels(int days, int limit) {
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusDays(days);
        
        LambdaQueryWrapper<Purchase> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Purchase::getStatus, 1)
               .ge(Purchase::getCreateTime, startDate.atStartOfDay())
               .le(Purchase::getCreateTime, endDate.atTime(LocalTime.MAX))
               .isNotNull(Purchase::getNovelId);
        
        List<Purchase> purchases = purchaseMapper.selectList(wrapper);
        
        Map<Long, BigDecimal> novelRevenue = purchases.stream()
                .collect(Collectors.groupingBy(
                        Purchase::getNovelId,
                        Collectors.reducing(
                                BigDecimal.ZERO,
                                p -> p.getAmount() != null ? p.getAmount() : BigDecimal.ZERO,
                                BigDecimal::add
                        )
                ));
        
        return novelRevenue.entrySet().stream()
                .sorted(Map.Entry.<Long, BigDecimal>comparingByValue().reversed())
                .limit(limit)
                .map(entry -> {
                    Map<String, Object> novelStats = new HashMap<>();
                    Novel novel = novelMapper.selectById(entry.getKey());
                    novelStats.put("novelId", entry.getKey());
                    novelStats.put("novelTitle", novel != null ? novel.getTitle() : "未知");
                    novelStats.put("revenue", entry.getValue());
                    
                    LambdaQueryWrapper<Purchase> novelWrapper = new LambdaQueryWrapper<>();
                    novelWrapper.eq(Purchase::getNovelId, entry.getKey())
                               .eq(Purchase::getStatus, 1)
                               .ge(Purchase::getCreateTime, startDate.atStartOfDay())
                               .le(Purchase::getCreateTime, endDate.atTime(LocalTime.MAX));
                    Long purchaseCount = purchaseMapper.selectCount(novelWrapper);
                    novelStats.put("purchaseCount", purchaseCount);
                    
                    return novelStats;
                })
                .collect(Collectors.toList());
    }

    @Override
    public Map<String, Object> getPriceElasticityData(Long novelId) {
        Map<String, Object> elasticityData = new HashMap<>();
        
        Novel novel = novelMapper.selectById(novelId);
        if (novel == null) {
            elasticityData.put("error", "小说不存在");
            return elasticityData;
        }
        
        List<Map<String, Object>> monthlyData = new ArrayList<>();
        for (int i = 5; i >= 0; i--) {
            LocalDate monthStart = LocalDate.now().minusMonths(i).withDayOfMonth(1);
            LocalDate monthEnd = monthStart.plusMonths(1).minusDays(1);
            
            LambdaQueryWrapper<Purchase> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Purchase::getNovelId, novelId)
                   .eq(Purchase::getStatus, 1)
                   .ge(Purchase::getCreateTime, monthStart.atStartOfDay())
                   .le(Purchase::getCreateTime, monthEnd.atTime(LocalTime.MAX));
            
            List<Purchase> monthPurchases = purchaseMapper.selectList(wrapper);
            
            long count = monthPurchases.size();
            BigDecimal revenue = monthPurchases.stream()
                    .map(p -> p.getAmount() != null ? p.getAmount() : BigDecimal.ZERO)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            
            BigDecimal avgPrice = count > 0 ?
                    revenue.divide(new BigDecimal(count), 2, RoundingMode.HALF_UP) :
                    BigDecimal.ZERO;
            
            Map<String, Object> monthData = new HashMap<>();
            monthData.put("month", monthStart.toString().substring(0, 7));
            monthData.put("purchaseCount", count);
            monthData.put("revenue", revenue);
            monthData.put("avgPrice", avgPrice);
            monthlyData.add(monthData);
        }
        
        elasticityData.put("novelId", novelId);
        elasticityData.put("novelTitle", novel.getTitle());
        elasticityData.put("currentPrice", novel.getPrice());
        elasticityData.put("monthlyData", monthlyData);
        
        return elasticityData;
    }

    @Override
    public boolean shouldRunABTest(String testCode) {
        AbTestConfig testConfig = getABTestConfig(testCode);
        if (testConfig == null || testConfig.getStatus() != 1) {
            return false;
        }
        
        LocalDateTime now = LocalDateTime.now();
        if (testConfig.getStartTime() != null && now.isBefore(testConfig.getStartTime())) {
            return false;
        }
        if (testConfig.getEndTime() != null && now.isAfter(testConfig.getEndTime())) {
            return false;
        }
        
        return true;
    }

    @Override
    public String getUserTestGroup(String testCode, Long userId) {
        if (!shouldRunABTest(testCode)) {
            return "CONTROL";
        }
        
        AbTestConfig testConfig = getABTestConfig(testCode);
        if (testConfig == null) {
            return "CONTROL";
        }
        
        double trafficSplit = testConfig.getTrafficSplit() != null ? 
                testConfig.getTrafficSplit().doubleValue() : 50.0;
        
        long hash = (userId * 2654435761L) % 100;
        if (hash < trafficSplit) {
            return "EXPERIMENT";
        } else {
            return "CONTROL";
        }
    }

    @Override
    public Map<String, Object> getTestResults(String testCode) {
        Map<String, Object> results = new HashMap<>();
        
        AbTestConfig testConfig = getABTestConfig(testCode);
        if (testConfig == null) {
            results.put("error", "测试不存在");
            return results;
        }
        
        results.put("testName", testConfig.getTestName());
        results.put("testCode", testConfig.getTestCode());
        results.put("status", testConfig.getStatus());
        results.put("trafficSplit", testConfig.getTrafficSplit());
        results.put("controlConfig", testConfig.getControlGroupConfig());
        results.put("experimentConfig", testConfig.getExperimentGroupConfig());
        
        logger.info("获取A/B测试结果: {}", testCode);
        return results;
    }

    private AbTestConfig getABTestConfig(String testCode) {
        LambdaQueryWrapper<AbTestConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AbTestConfig::getTestCode, testCode);
        return abTestConfigMapper.selectOne(wrapper);
    }

    private BigDecimal calculateConversionRate(Long novelId, int days) {
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusDays(days);
        
        LambdaQueryWrapper<Purchase> purchaseWrapper = new LambdaQueryWrapper<>();
        purchaseWrapper.eq(Purchase::getNovelId, novelId)
                       .eq(Purchase::getStatus, 1)
                       .ge(Purchase::getCreateTime, startDate.atStartOfDay())
                       .le(Purchase::getCreateTime, endDate.atTime(LocalTime.MAX));
        
        Long buyerCount = purchaseMapper.selectCount(purchaseWrapper);
        
        return buyerCount > 0 ? new BigDecimal(buyerCount) : BigDecimal.ZERO;
    }
}
