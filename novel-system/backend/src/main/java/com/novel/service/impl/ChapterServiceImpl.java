package com.novel.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.novel.common.PageResult;
import com.novel.common.enums.StatusEnum;
import com.novel.entity.Chapter;
import com.novel.entity.Novel;
import com.novel.entity.Purchase;
import com.novel.exception.BizException;
import com.novel.mapper.ChapterMapper;
import com.novel.mapper.NovelMapper;
import com.novel.mapper.PurchaseMapper;
import com.novel.service.ChapterService;
import com.novel.service.PricingService;
import com.novel.utils.XssUtil;
import com.novel.vo.ChapterContentVO;
import com.novel.vo.ChapterVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;
import java.math.BigDecimal;

@Slf4j
@Service
public class ChapterServiceImpl implements ChapterService {

    @Autowired
    private ChapterMapper chapterMapper;

    @Autowired
    private NovelMapper novelMapper;

    @Autowired
    private PurchaseMapper purchaseMapper;

    @Autowired(required = false)
    private PricingService pricingService;

    @Override
    public List<ChapterVO> getChapterList(Long novelId, Long userId) {
        return getChapterListPaged(novelId, userId, 1, Integer.MAX_VALUE).getList();
    }

    @Override
    public PageResult<ChapterVO> getChapterListPaged(Long novelId, Long userId, int page, int size) {
        LambdaQueryWrapper<Chapter> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Chapter::getNovelId, novelId);
        wrapper.eq(Chapter::getStatus, StatusEnum.CHAPTER_APPROVED);
        wrapper.orderByAsc(Chapter::getChapterOrder);

        Novel novel = novelMapper.selectById(novelId);
        int freeChaptersCount = getFreeChaptersCount();

        final boolean hasPurchasedNovel;
        final List<Long> purchasedChapterIds;
        if (userId != null) {
            hasPurchasedNovel = hasPurchasedNovel(userId, novelId);
            purchasedChapterIds = hasPurchasedNovel ? null : getPurchasedChapterIds(userId, novelId);
        } else {
            hasPurchasedNovel = false;
            purchasedChapterIds = null;
        }

        Page<Chapter> pageParam = new Page<>(page, size);
        Page<Chapter> result = chapterMapper.selectPage(pageParam, wrapper);

        List<ChapterVO> voList = result.getRecords().stream()
                .map(chapter -> toChapterVO(chapter, novel, freeChaptersCount, hasPurchasedNovel, purchasedChapterIds, userId))
                .collect(Collectors.toList());

        return PageResult.of(voList, result.getTotal(), page, size);
    }

    private List<Long> getPurchasedChapterIds(Long userId, Long novelId) {
        LambdaQueryWrapper<Purchase> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Purchase::getUserId, userId);
        wrapper.eq(Purchase::getNovelId, novelId);
        wrapper.isNotNull(Purchase::getChapterId);
        List<Purchase> purchases = purchaseMapper.selectList(wrapper);
        return purchases.stream()
                .map(Purchase::getChapterId)
                .filter(id -> id != null)
                .collect(Collectors.toList());
    }

    @Override
    public ChapterContentVO getChapterContent(Long id, Long userId) {
        log.info("[章节阅读] 获取章节内容 - chapterId={}, userId={}", id, userId);
        
        Chapter chapter = chapterMapper.selectById(id);
        if (chapter == null) {
            log.error("[章节阅读] 章节不存在 - chapterId={}", id);
            throw new BizException(4006, "章节不存在");
        }

        if (chapter.getStatus() != StatusEnum.CHAPTER_APPROVED) {
            log.warn("[章节阅读] 章节未发布或已下架 - chapterId={}, status={}", id, chapter.getStatus());
            throw new BizException(4009, "章节未发布或已下架");
        }

        Novel novel = novelMapper.selectById(chapter.getNovelId());
        if (novel == null) {
            log.error("[章节阅读] 小说不存在 - chapterId={}, novelId={}", id, chapter.getNovelId());
            throw new BizException(4005, "小说不存在");
        }

        if (novel.getStatus() != StatusEnum.NOVEL_ONLINE) {
            log.warn("[章节阅读] 小说已下架 - chapterId={}, novelId={}, novelStatus={}", id, chapter.getNovelId(), novel.getStatus());
            throw new BizException(4008, "小说已下架");
        }

        log.debug("[章节阅读] 章节信息 - chapterId={}, title={}, novelId={}", id, chapter.getTitle(), novel.getId());
        int chapterOrder = chapter.getChapterOrder() != null ? chapter.getChapterOrder() : 0;
        boolean isNovelFree = novel.getPrice() == null || novel.getPrice().compareTo(java.math.BigDecimal.ZERO) == 0;

        if (isNovelFree) {
            log.debug("[章节阅读] 免费小说，直接返回全文 - chapterId={}", id);
            return ChapterContentVO.builder()
                    .id(chapter.getId())
                    .novelId(chapter.getNovelId())
                    .novelTitle(novel.getTitle())
                    .title(chapter.getTitle())
                    .content(XssUtil.clean(chapter.getContent()))
                    .wordCount(chapter.getWordCount())
                    .chapterOrder(chapter.getChapterOrder())
                    .isPurchased(true)
                    .isFree(true)
                    .canRead(true)
                    .price(java.math.BigDecimal.ZERO)
                    .build();
        }

        int freeChaptersCount = getFreeChaptersCount();
        boolean isInFreeRange = chapterOrder <= freeChaptersCount;
        log.debug("[章节阅读] 免费章节范围判断 - chapterId={}, chapterOrder={}, freeChaptersCount={}, isInFreeRange={}",
                id, chapterOrder, freeChaptersCount, isInFreeRange);

        if (isInFreeRange) {
            String previewContent = generatePreviewContent(chapter.getContent(), 500);
            BigDecimal chapterPrice = calculateUnifiedChapterPrice(novel, chapter);
            log.debug("[章节阅读] 免费预览章节 - chapterId={}, previewLength={}", id, previewContent.length());
            return ChapterContentVO.builder()
                    .id(chapter.getId())
                    .novelId(chapter.getNovelId())
                    .novelTitle(novel.getTitle())
                    .title(chapter.getTitle())
                    .content(previewContent)
                    .wordCount(chapter.getWordCount())
                    .chapterOrder(chapter.getChapterOrder())
                    .isPurchased(false)
                    .isFree(false)
                    .canRead(true)
                    .isPreview(true)
                    .locked(false)
                    .needLogin(false)
                    .novelPrice(novel.getPrice())
                    .chapterPrice(chapterPrice)
                    .build();
        }

        if (userId == null) {
            BigDecimal chapterPrice = calculateUnifiedChapterPrice(novel, chapter);
            log.debug("[章节阅读] 需要登录才能阅读 - chapterId={}, needLogin=true", id);
            return ChapterContentVO.builder()
                    .id(chapter.getId())
                    .novelId(chapter.getNovelId())
                    .novelTitle(novel.getTitle())
                    .title(chapter.getTitle())
                    .content(null)
                    .wordCount(chapter.getWordCount())
                    .chapterOrder(chapter.getChapterOrder())
                    .isPurchased(false)
                    .isFree(false)
                    .canRead(false)
                    .locked(true)
                    .needLogin(true)
                    .novelPrice(novel.getPrice())
                    .chapterPrice(chapterPrice)
                    .build();
        }

        boolean hasPurchasedNovel = hasPurchasedNovel(userId, novel.getId());
        boolean hasPurchasedChapter = hasPurchasedChapter(userId, novel.getId(), id);
        log.debug("[章节阅读] 购买状态检查 - userId={}, chapterId={}, hasPurchasedNovel={}, hasPurchasedChapter={}",
                userId, id, hasPurchasedNovel, hasPurchasedChapter);

        if (hasPurchasedNovel || hasPurchasedChapter) {
            log.debug("[章节阅读] 用户已购买，返回完整内容 - userId={}, chapterId={}", userId, id);
            return ChapterContentVO.builder()
                    .id(chapter.getId())
                    .novelId(chapter.getNovelId())
                    .novelTitle(novel.getTitle())
                    .title(chapter.getTitle())
                    .content(XssUtil.clean(chapter.getContent()))
                    .wordCount(chapter.getWordCount())
                    .chapterOrder(chapter.getChapterOrder())
                    .isPurchased(true)
                    .isFree(false)
                    .canRead(true)
                    .build();
        }

        log.debug("[章节阅读] 用户未购买，需要购买 - userId={}, chapterId={}", userId, id);
        return ChapterContentVO.builder()
                .id(chapter.getId())
                .novelId(chapter.getNovelId())
                .novelTitle(novel.getTitle())
                .title(chapter.getTitle())
                .content(null)
                .wordCount(chapter.getWordCount())
                .chapterOrder(chapter.getChapterOrder())
                .isPurchased(false)
                .isFree(false)
                .canRead(false)
                .locked(true)
                .needLogin(false)
                .novelPrice(novel.getPrice())
                .chapterPrice(calculateUnifiedChapterPrice(novel, chapter))
                .build();
    }

    private BigDecimal calculateUnifiedChapterPrice(Novel novel, Chapter chapter) {
        if (pricingService != null) {
            return pricingService.calculateChapterPrice(novel, chapter);
        }
        return calculateFallbackChapterPrice(novel);
    }

    private BigDecimal calculateFallbackChapterPrice(Novel novel) {
        java.math.BigDecimal novelPrice = novel.getPrice() != null ? novel.getPrice() : java.math.BigDecimal.ZERO;
        java.math.BigDecimal chapterPrice = novelPrice.multiply(new java.math.BigDecimal("0.1"));
        if (chapterPrice.compareTo(new java.math.BigDecimal("10")) < 0) {
            chapterPrice = new java.math.BigDecimal("10");
        }
        if (chapterPrice.compareTo(new java.math.BigDecimal("50")) > 0) {
            chapterPrice = new java.math.BigDecimal("50");
        }
        return chapterPrice.setScale(0, java.math.RoundingMode.HALF_UP);
    }

    private int getFreeChaptersCount() {
        if (pricingService != null) {
            return pricingService.getFreeChaptersCount();
        }
        return 3;
    }

    private String generatePreviewContent(String content, int maxLength) {
        if (content == null || content.length() <= maxLength) {
            return content;
        }
        return content.substring(0, maxLength) + "...";
    }

    private boolean hasPurchasedNovel(Long userId, Long novelId) {
        LambdaQueryWrapper<Purchase> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Purchase::getUserId, userId);
        wrapper.eq(Purchase::getNovelId, novelId);
        wrapper.isNull(Purchase::getChapterId);
        return purchaseMapper.selectCount(wrapper) > 0;
    }

    private boolean hasPurchasedChapter(Long userId, Long novelId, Long chapterId) {
        LambdaQueryWrapper<Purchase> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Purchase::getUserId, userId);
        wrapper.eq(Purchase::getNovelId, novelId);
        wrapper.eq(Purchase::getChapterId, chapterId);
        return purchaseMapper.selectCount(wrapper) > 0;
    }

    private ChapterVO toChapterVO(Chapter chapter, Novel novel, int freeChaptersCount, boolean hasPurchasedNovel, List<Long> purchasedChapterIds, Long userId) {
        int chapterOrder = chapter.getChapterOrder() != null ? chapter.getChapterOrder() : 0;
        boolean isNovelFree = novel != null && novel.getPrice() != null && novel.getPrice().compareTo(java.math.BigDecimal.ZERO) == 0;
        boolean isFree = isNovelFree || chapterOrder <= freeChaptersCount;
        boolean isPurchased = hasPurchasedNovel || (purchasedChapterIds != null && purchasedChapterIds.contains(chapter.getId()));
        return ChapterVO.builder()
                .id(chapter.getId())
                .novelId(chapter.getNovelId())
                .novelTitle(novel != null ? novel.getTitle() : "")
                .title(chapter.getTitle())
                .chapterOrder(chapter.getChapterOrder())
                .status(chapter.getStatus())
                .isFree(isFree)
                .isPurchased(isPurchased)
                .novelPrice(novel != null ? novel.getPrice() : null)
                .remainingPrice(calculateRemainingPrice(novel, userId, hasPurchasedNovel, purchasedChapterIds))
                .build();
    }

    private BigDecimal calculateRemainingPrice(Novel novel, Long userId, boolean hasPurchasedNovel, List<Long> purchasedChapterIds) {
        if (novel == null) {
            return BigDecimal.ZERO;
        }
        BigDecimal wholeBookPrice = novel.getPrice() != null ? novel.getPrice() : BigDecimal.ZERO;
        if (wholeBookPrice.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }
        if (hasPurchasedNovel) {
            return BigDecimal.ZERO;
        }
        BigDecimal cumulativePaid = calculateCumulativePaidAmount(userId, novel.getId());
        BigDecimal remaining = wholeBookPrice.subtract(cumulativePaid);
        return remaining.compareTo(BigDecimal.ZERO) < 0 ? BigDecimal.ZERO : remaining;
    }

    private BigDecimal calculateCumulativePaidAmount(Long userId, Long novelId) {
        if (userId == null || novelId == null) {
            return BigDecimal.ZERO;
        }
        LambdaQueryWrapper<Purchase> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Purchase::getUserId, userId);
        wrapper.eq(Purchase::getNovelId, novelId);
        wrapper.eq(Purchase::getStatus, StatusEnum.PURCHASE_PAID);
        List<Purchase> purchases = purchaseMapper.selectList(wrapper);
        return purchases.stream()
                .map(p -> {
                    BigDecimal recharge = p.getRechargeAmount() != null ? p.getRechargeAmount() : BigDecimal.ZERO;
                    BigDecimal gift = p.getGiftAmount() != null ? p.getGiftAmount() : BigDecimal.ZERO;
                    return recharge.add(gift);
                })
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
