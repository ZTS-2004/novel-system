package com.novel.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.novel.entity.*;
import com.novel.mapper.ChapterMapper;
import com.novel.mapper.NovelMapper;
import com.novel.mapper.PricingConfigMapper;
import com.novel.mapper.PricingStrategyMapper;
import com.novel.mapper.PurchaseMapper;
import com.novel.mapper.RechargePackageMapper;
import com.novel.service.PricingService;
import com.novel.service.VipService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class PricingServiceImpl implements PricingService {
    private static final Logger logger = LoggerFactory.getLogger(PricingServiceImpl.class);

    @Autowired
    private PricingStrategyMapper pricingStrategyMapper;

    @Autowired
    private PricingConfigMapper pricingConfigMapper;

    @Autowired
    private ChapterMapper chapterMapper;

    @Autowired
    private NovelMapper novelMapper;

    @Autowired
    private PurchaseMapper purchaseMapper;

    @Autowired
    private RechargePackageMapper rechargePackageMapper;

    @Autowired(required = false)
    private VipService vipService;

    private volatile PricingStrategy activeStrategy;
    private volatile Map<String, String> configCache;
    private volatile long strategyCacheTime = 0;
    private volatile long configCacheTime = 0;
    private static final long CACHE_TTL_MS = 5 * 60 * 1000;

    private PricingStrategy getActiveStrategy() {
        long now = System.currentTimeMillis();
        if (activeStrategy == null || (now - strategyCacheTime) > CACHE_TTL_MS) {
            LambdaQueryWrapper<PricingStrategy> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(PricingStrategy::getStatus, 1)
                   .orderByDesc(PricingStrategy::getCreateTime)
                   .last("LIMIT 1");
            activeStrategy = pricingStrategyMapper.selectOne(wrapper);
            strategyCacheTime = now;
        }
        return activeStrategy;
    }

    private Map<String, String> getConfig() {
        long now = System.currentTimeMillis();
        if (configCache == null || (now - configCacheTime) > CACHE_TTL_MS) {
            configCache = new HashMap<>();
            List<PricingConfig> configs = pricingConfigMapper.selectList(null);
            for (PricingConfig config : configs) {
                configCache.put(config.getConfigKey(), config.getConfigValue());
            }
            configCacheTime = now;
        }
        return configCache;
    }

    private String getConfigValue(String key, String defaultValue) {
        Map<String, String> config = getConfig();
        return config.getOrDefault(key, defaultValue);
    }

    @Override
    public BigDecimal calculateChapterPrice(Novel novel, Chapter chapter) {
        if (chapter.getIsFree() != null && chapter.getIsFree() == 1) {
            logger.debug("章节设置为强制免费: chapterId={}", chapter.getId());
            return BigDecimal.ZERO;
        }

        if (chapter.getPrice() != null && chapter.getPrice().compareTo(BigDecimal.ZERO) > 0) {
            logger.debug("章节使用自定义价格: chapterId={}, price={}", chapter.getId(), chapter.getPrice());
            return chapter.getPrice();
        }

        return new BigDecimal("10");
    }

    private BigDecimal getDefaultChapterPrice(Novel novel, Chapter chapter) {
        int wordCount = chapter.getWordCount() != null ? chapter.getWordCount() : 2000;
        BigDecimal pricePerThousand = new BigDecimal("5");
        BigDecimal price = pricePerThousand.multiply(new BigDecimal(wordCount))
                                          .divide(new BigDecimal("1000"), 0, RoundingMode.HALF_UP);
        BigDecimal min = new BigDecimal("5");
        BigDecimal max = new BigDecimal("50");
        if (price.compareTo(min) < 0) price = min;
        if (price.compareTo(max) > 0) price = max;
        return price.setScale(0, RoundingMode.HALF_UP);
    }

    @Override
    public BigDecimal calculateWholeBookPrice(Novel novel) {
        if (novel.getPrice() != null && novel.getPrice().compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal price = normalizeWholeBookPrice(novel.getPrice());
            logger.info("整本价格: 小说ID={}, 原始价格={}, 规范化后={}", novel.getId(), novel.getPrice(), price);
            return price;
        }

        BigDecimal defaultPrice = new BigDecimal("200");
        logger.info("小说无定价，使用默认整本价格: 小说ID={}, price={}", novel.getId(), defaultPrice);
        return defaultPrice;
    }

    private BigDecimal normalizeWholeBookPrice(BigDecimal price) {
        if (price == null) {
            return new BigDecimal("200");
        }
        BigDecimal minPrice = new BigDecimal("200");
        BigDecimal maxPrice = new BigDecimal("1000");
        BigDecimal step = new BigDecimal("10");

        if (price.compareTo(minPrice) < 0) {
            price = minPrice;
        } else if (price.compareTo(maxPrice) > 0) {
            price = maxPrice;
        }

        BigDecimal remainder = price.remainder(step);
        if (remainder.compareTo(BigDecimal.ZERO) != 0) {
            price = price.divide(step, 0, RoundingMode.DOWN).multiply(step);
            if (price.compareTo(minPrice) < 0) {
                price = minPrice;
            }
        }

        return price;
    }

    @Override
    public BigDecimal calculateWholeBookDiscountPrice(Novel novel, Long userId) {
        BigDecimal wholeBookPrice = calculateWholeBookPrice(novel);
        if (userId != null && vipService != null && vipService.isVipActive(userId)) {
            VipPackage vipPkg = vipService.getCurrentPackage(userId);
            if (vipPkg != null && vipPkg.getDiscount() != null) {
                wholeBookPrice = wholeBookPrice.multiply(vipPkg.getDiscount()).setScale(0, RoundingMode.HALF_UP);
                logger.info("[VIP折扣] 用户ID={}, 小说ID={}, 原价={}, VIP折扣={}, 折后价={}",
                        userId, novel.getId(), calculateWholeBookPrice(novel), vipPkg.getDiscount(), wholeBookPrice);
            }
        }
        logger.info("整本价格: 小说ID={}, 最终价格={}", novel.getId(), wholeBookPrice);
        return wholeBookPrice;
    }

    @Override
    public BigDecimal getUpgradePrice(Long userId, Long novelId) {
        Novel novel = novelMapper.selectById(novelId);
        if (novel == null) return BigDecimal.ZERO;
        return calculateWholeBookDiscountPrice(novel, userId);
    }

    @Override
    public int getFreeChaptersCount() {
        PricingStrategy strategy = getActiveStrategy();
        if (strategy != null && strategy.getFreeChaptersCount() != null) {
            return strategy.getFreeChaptersCount();
        }
        String configValue = getConfigValue("free_chapters_count", "3");
        return Integer.parseInt(configValue);
    }

    @Override
    public String getChapterPreviewContent(Chapter chapter, int previewWords) {
        if (chapter == null || chapter.getContent() == null || chapter.getContent().isEmpty()) {
            return "";
        }
        
        String content = chapter.getContent().replaceAll("<[^>]*>", "").replaceAll("\\s+", " ").trim();
        if (content.length() <= previewWords) {
            return content;
        }
        
        int endIndex = Math.min(previewWords, content.length());
        String preview = content.substring(0, endIndex);
        int lastSpace = preview.lastIndexOf(" ");
        if (lastSpace > previewWords * 0.8) {
            preview = preview.substring(0, lastSpace);
        }
        return preview + "...";
    }

    @Override
    public Map<String, Object> getPurchaseInfo(Long userId, Long novelId, Long chapterId) {
        Map<String, Object> info = new HashMap<>();
        
        Novel novel = novelMapper.selectById(novelId);
        if (novel == null) {
            info.put("error", "小说不存在");
            return info;
        }

        info.put("novelId", novelId);
        info.put("novelTitle", novel.getTitle());
        info.put("freeChaptersCount", getFreeChaptersCount());

        boolean hasPurchasedWhole = hasPurchasedWhole(userId, novelId);
        info.put("hasPurchasedWhole", hasPurchasedWhole);

        if (chapterId != null) {
            Chapter chapter = chapterMapper.selectById(chapterId);
            if (chapter != null) {
                boolean isFreeChapter = chapter.getChapterOrder() != null && 
                                       chapter.getChapterOrder() <= getFreeChaptersCount();
                boolean hasPurchasedChapter = hasPurchasedChapter(userId, novelId, chapterId);
                
                info.put("chapterId", chapterId);
                info.put("chapterTitle", chapter.getTitle());
                info.put("chapterOrder", chapter.getChapterOrder());
                info.put("isFreeChapter", isFreeChapter);
                info.put("hasPurchasedChapter", hasPurchasedChapter || hasPurchasedWhole);
                info.put("canRead", isFreeChapter || hasPurchasedChapter || hasPurchasedWhole);
                
                if (!isFreeChapter && !hasPurchasedChapter && !hasPurchasedWhole) {
                    BigDecimal chapterPrice = calculateChapterPrice(novel, chapter);
                    info.put("chapterPrice", chapterPrice);
                    
                    String previewContent = getChapterPreviewContent(chapter, 500);
                    info.put("previewContent", previewContent);
                }
            }
        }

        if (!hasPurchasedWhole) {
            BigDecimal wholeBookPrice = calculateWholeBookPrice(novel);
            BigDecimal discountPrice = calculateWholeBookDiscountPrice(novel, userId);
            
            info.put("wholeBookOriginalPrice", wholeBookPrice);
            info.put("wholeBookDiscountPrice", discountPrice);
            
            LambdaQueryWrapper<Chapter> chapterWrapper = new LambdaQueryWrapper<>();
            chapterWrapper.eq(Chapter::getNovelId, novelId)
                         .eq(Chapter::getStatus, 1)
                         .gt(Chapter::getChapterOrder, getFreeChaptersCount());
            Long paidChapterCount = chapterMapper.selectCount(chapterWrapper);
            info.put("totalPaidChapters", paidChapterCount);
            
            List<Long> purchasedChapterIds = getPurchasedChapterIds(userId, novelId);
            info.put("purchasedChapterCount", purchasedChapterIds.size());
            
            if (!purchasedChapterIds.isEmpty()) {
                BigDecimal singleChapterTotal = calculateSingleChapterTotal(novel, novelId);
                BigDecimal savings = singleChapterTotal.subtract(discountPrice);
                info.put("wholeBookSavings", savings.max(BigDecimal.ZERO));
                info.put("savingsPercent", wholeBookPrice.compareTo(BigDecimal.ZERO) > 0 ? 
                        savings.divide(wholeBookPrice, 4, RoundingMode.HALF_UP).multiply(new BigDecimal("100")) : 
                        BigDecimal.ZERO);
            }
        }

        return info;
    }

    @Override
    public List<Map<String, Object>> getRecommendedRechargePackages(BigDecimal targetAmount) {
        LambdaQueryWrapper<RechargePackage> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RechargePackage::getStatus, 1)
               .orderByAsc(RechargePackage::getSortOrder);
        List<RechargePackage> packages = rechargePackageMapper.selectList(wrapper);
        
        if (packages.isEmpty()) {
            packages = getDefaultPackages();
        }

        return packages.stream().map(pkg -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", pkg.getId());
            map.put("price", pkg.getPrice());
            map.put("coins", pkg.getCoins());
            map.put("bonusCoins", pkg.getBonusCoins());
            map.put("totalCoins", pkg.getCoins() + (pkg.getBonusCoins() != null ? pkg.getBonusCoins() : 0));
            map.put("recommended", pkg.getIsRecommended());
            map.put("packageName", pkg.getPackageName());
            map.put("sufficient", targetAmount == null || 
                             (pkg.getCoins() + (pkg.getBonusCoins() != null ? pkg.getBonusCoins() : 0)) >= targetAmount.doubleValue());
            return map;
        }).collect(Collectors.toList());
    }

    private List<RechargePackage> getDefaultPackages() {
        List<RechargePackage> defaults = new ArrayList<>();
        defaults.add(createPackage(1, new BigDecimal("6.00"), 60, 0, false, "基础包", 1));
        defaults.add(createPackage(2, new BigDecimal("12.88"), 129, 5, false, "超值包", 2));
        defaults.add(createPackage(3, new BigDecimal("25.00"), 250, 25, true, "推荐包", 3));
        defaults.add(createPackage(4, new BigDecimal("50.00"), 500, 65, false, "豪华包", 4));
        defaults.add(createPackage(5, new BigDecimal("98.00"), 980, 150, true, "至尊包", 5));
        defaults.add(createPackage(6, new BigDecimal("198.00"), 1980, 400, true, "旗舰包", 6));
        return defaults;
    }

    private RechargePackage createPackage(int id, BigDecimal price, int coins, int bonus, boolean recommended, String name, int sort) {
        RechargePackage pkg = new RechargePackage();
        pkg.setId((long) id);
        pkg.setPrice(price);
        pkg.setCoins(coins);
        pkg.setBonusCoins(bonus);
        pkg.setIsRecommended(recommended);
        pkg.setPackageName(name);
        pkg.setSortOrder(sort);
        pkg.setStatus(1);
        return pkg;
    }

    @Override
    public boolean isHotNovel(Novel novel) {
        if (novel == null) return false;
        Integer readCount = novel.getReadCount();
        Integer recommendLevel = novel.getRecommendLevel();
        
        if (readCount != null && readCount >= 100000) return true;
        if (recommendLevel != null && recommendLevel >= 3) return true;
        
        String hotThresholdStr = getConfigValue("hot_novel_read_threshold", "50000");
        int hotThreshold = Integer.parseInt(hotThresholdStr);
        return readCount != null && readCount >= hotThreshold;
    }

    @Override
    public boolean isVipAuthor(Novel novel) {
        if (novel == null) return false;
        Integer isSigned = novel.getIsSigned();
        return isSigned != null && isSigned == 1;
    }

    private BigDecimal calculateCumulativePaidAmount(Long userId, Long novelId) {
        LambdaQueryWrapper<Purchase> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Purchase::getUserId, userId)
               .eq(Purchase::getNovelId, novelId)
               .eq(Purchase::getStatus, 1);
        List<Purchase> purchases = purchaseMapper.selectList(wrapper);
        return purchases.stream()
                .map(p -> {
                    BigDecimal recharge = p.getRechargeAmount() != null ? p.getRechargeAmount() : BigDecimal.ZERO;
                    BigDecimal gift = p.getGiftAmount() != null ? p.getGiftAmount() : BigDecimal.ZERO;
                    return recharge.add(gift);
                })
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private boolean hasPurchasedWhole(Long userId, Long novelId) {
        LambdaQueryWrapper<Purchase> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Purchase::getUserId, userId)
               .eq(Purchase::getNovelId, novelId)
               .isNull(Purchase::getChapterId)
               .eq(Purchase::getStatus, 1);
        return purchaseMapper.selectCount(wrapper) > 0;
    }

    private boolean hasPurchasedChapter(Long userId, Long novelId, Long chapterId) {
        LambdaQueryWrapper<Purchase> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Purchase::getUserId, userId)
               .eq(Purchase::getNovelId, novelId)
               .eq(Purchase::getChapterId, chapterId)
               .eq(Purchase::getStatus, 1);
        return purchaseMapper.selectCount(wrapper) > 0;
    }

    private List<Long> getPurchasedChapterIds(Long userId, Long novelId) {
        LambdaQueryWrapper<Purchase> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Purchase::getUserId, userId)
               .eq(Purchase::getNovelId, novelId)
               .isNotNull(Purchase::getChapterId)
               .eq(Purchase::getStatus, 1);
        List<Purchase> purchases = purchaseMapper.selectList(wrapper);
        return purchases.stream()
                .map(Purchase::getChapterId)
                .filter(id -> id != null)
                .collect(Collectors.toList());
    }

    private BigDecimal calculateSingleChapterTotal(Novel novel, Long novelId) {
        LambdaQueryWrapper<Chapter> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Chapter::getNovelId, novelId)
               .eq(Chapter::getStatus, 1)
               .gt(Chapter::getChapterOrder, getFreeChaptersCount());
        List<Chapter> chapters = chapterMapper.selectList(wrapper);
        
        return chapters.stream()
                .map(chapter -> calculateChapterPrice(novel, chapter))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private Map<String, BigDecimal> parseCategoryAdjustments(String json) {
        Map<String, BigDecimal> map = new HashMap<>();
        if (json == null || json.isEmpty()) return map;
        
        try {
            String[] pairs = json.split(";");
            for (String pair : pairs) {
                String[] kv = pair.split(":");
                if (kv.length == 2) {
                    map.put(kv[0].trim(), new BigDecimal(kv[1].trim()));
                }
            }
        } catch (Exception e) {
            logger.error("解析分类调整失败: {}", json, e);
        }
        return map;
    }
}
