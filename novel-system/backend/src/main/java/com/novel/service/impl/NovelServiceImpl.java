package com.novel.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.novel.common.Constants;
import com.novel.common.PageResult;
import com.novel.common.enums.ErrorCode;
import com.novel.common.enums.RoleEnum;
import com.novel.common.enums.StatusEnum;
import com.novel.entity.Chapter;
import com.novel.entity.Novel;
import com.novel.entity.Purchase;
import com.novel.entity.User;
import com.novel.exception.BizException;
import com.novel.mapper.ChapterMapper;
import com.novel.mapper.NovelMapper;
import com.novel.mapper.PurchaseMapper;
import com.novel.mapper.UserMapper;
import com.novel.service.NovelService;
import com.novel.vo.ChapterVO;
import com.novel.vo.NovelDetailVO;
import com.novel.vo.NovelVO;
import com.novel.vo.ShelveCheckResultVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
public class NovelServiceImpl implements NovelService {

    private static final Logger log = LoggerFactory.getLogger(NovelServiceImpl.class);

    @Autowired
    private NovelMapper novelMapper;

    @Autowired
    private ChapterMapper chapterMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private PurchaseMapper purchaseMapper;

    @Autowired(required = false)
    private com.novel.utils.RedisCacheUtil redisCacheUtil;

    @Autowired(required = false)
    private com.novel.service.PricingService pricingService;

    private final com.fasterxml.jackson.databind.ObjectMapper objectMapper = new com.fasterxml.jackson.databind.ObjectMapper();

    @Override
    public PageResult<NovelVO> getNovelList(Integer page, Integer size, String category, Long userId) {
        page = page == null ? 1 : page;
        size = size == null ? Constants.PAGE_SIZE : size;

        String cacheKey = "novel:list:" + (category != null ? category : "all") + ":" + page + ":" + size;

        if (page == 1 && redisCacheUtil != null) {
            try {
                java.util.List<NovelVO> cachedList = redisCacheUtil.getCacheList(cacheKey, NovelVO.class);
                if (cachedList != null && !cachedList.isEmpty()) {
                    Long totalCount = (Long) redisCacheUtil.get(cacheKey + ":total");
                    if (totalCount != null) {
                        return PageResult.of(cachedList, totalCount, page, size);
                    }
                }
            } catch (Exception e) {
                log.debug("读取小说列表缓存失败", e);
            }
        }

        LambdaQueryWrapper<Novel> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Novel::getStatus, StatusEnum.NOVEL_ONLINE);
        if (category != null && !category.isEmpty()) {
            wrapper.eq(Novel::getCategory, category);
        }
        wrapper.orderByDesc(Novel::getCreateTime);

        Page<Novel> pageResult = novelMapper.selectPage(new Page<>(page, size), wrapper);

        List<Novel> novels = pageResult.getRecords();
        Map<Long, User> authorMap = batchLoadAuthors(novels);

        List<NovelVO> records = novels.stream()
                .map(novel -> toNovelVO(novel, authorMap.get(novel.getAuthorId())))
                .collect(Collectors.toList());

        if (page == 1 && redisCacheUtil != null) {
            try {
                redisCacheUtil.setCacheList(cacheKey, records, Constants.CACHE_NOVEL_LIST_MINUTES);
                redisCacheUtil.set(cacheKey + ":total", pageResult.getTotal(), Constants.CACHE_NOVEL_LIST_MINUTES, TimeUnit.MINUTES);
            } catch (Exception e) {
                log.debug("写入小说列表缓存失败", e);
            }
        }

        return PageResult.of(records, pageResult.getTotal(), (int) pageResult.getCurrent(), (int) pageResult.getSize());
    }

    @Override
    public NovelVO getNovelById(Long id) {
        Novel novel = novelMapper.selectById(id);
        if (novel == null) {
            throw new BizException(ErrorCode.NOVEL_NOT_FOUND);
        }
        User author = userMapper.selectById(novel.getAuthorId());
        return toNovelVO(novel, author);
    }

    @Override
    public NovelDetailVO getNovelDetail(Long id, Long userId) {
        String detailCacheKey = "novel:detail:" + id;
        if (userId == null && redisCacheUtil != null) {
            try {
                Object cached = redisCacheUtil.get(detailCacheKey);
                if (cached != null) {
                    if (redisCacheUtil.isNullCache(cached)) {
                        throw new BizException(ErrorCode.NOVEL_NOT_FOUND);
                    }
                    try {
                        return objectMapper.convertValue(cached, NovelDetailVO.class);
                    } catch (Exception e) {
                        log.debug("详情缓存反序列化失败, id={}", id, e);
                    }
                }
            } catch (BizException e) {
                throw e;
            } catch (Exception e) {
                log.debug("读取小说详情缓存失败", e);
            }
        }

        Novel novel = novelMapper.selectById(id);
        if (novel == null) {
            if (redisCacheUtil != null) {
                redisCacheUtil.setNullCache(detailCacheKey, 5);
            }
            throw new BizException(ErrorCode.NOVEL_NOT_FOUND);
        }

        boolean isAdmin = false;
        if (userId != null) {
            User user = userMapper.selectById(userId);
            if (user != null && user.getRole() != null && RoleEnum.ADMIN.getValue() == user.getRole()) {
                isAdmin = true;
            }
        }

        if (!isAdmin && novel.getStatus() != StatusEnum.NOVEL_APPROVED && novel.getStatus() != StatusEnum.NOVEL_ONLINE) {
            throw new BizException(ErrorCode.NOVEL_OFFLINE);
        }

        User author = userMapper.selectById(novel.getAuthorId());
        String authorAvatar = author != null ? author.getAvatar() : null;

        List<Chapter> chapters = new java.util.ArrayList<>();
        try {
            LambdaQueryWrapper<Chapter> chapterWrapper = new LambdaQueryWrapper<>();
            chapterWrapper.eq(Chapter::getNovelId, id);
            if (!isAdmin) {
                chapterWrapper.eq(Chapter::getStatus, StatusEnum.CHAPTER_APPROVED);
            }
            chapterWrapper.orderByAsc(Chapter::getChapterOrder);
            chapters = chapterMapper.selectList(chapterWrapper);
        } catch (Exception e) {
            log.error("查询小说[{}]章节列表失败", id, e);
        }

        boolean isPurchased = novel.getPrice().compareTo(BigDecimal.ZERO) == 0 ||
                (userId != null && hasPurchased(userId, id));

        Set<Long> purchasedChapterIds;
        if (userId != null && !isPurchased) {
            purchasedChapterIds = getPurchasedChapterIds(userId, id);
        } else {
            purchasedChapterIds = new HashSet<>();
        }

        final Novel novelRef = novel;
        NovelDetailVO detailVO = NovelDetailVO.builder()
                .id(novel.getId())
                .title(novel.getTitle())
                .cover(novel.getCover())
                .category(novel.getCategory())
                .intro(novel.getIntro())
                .authorId(novel.getAuthorId())
                .authorName(novel.getAuthorName() != null ? novel.getAuthorName() : "")
                .authorAvatar(authorAvatar)
                .price(novel.getPrice())
                .status(novel.getStatus())
                .readCount(novel.getReadCount())
                .wordCount(novel.getWordCount() != null ? novel.getWordCount() : 0)
                .chapterCount(chapters.size())
                .latestChapterOrder(chapters.isEmpty() ? null : chapters.get(chapters.size() - 1).getChapterOrder())
                .latestChapterTitle(chapters.isEmpty() ? null : chapters.get(chapters.size() - 1).getTitle())
                .updateTime(novel.getUpdateTime())
                .chapters(chapters.stream().map(c -> toChapterVO(c, novelRef, purchasedChapterIds, isPurchased)).collect(Collectors.toList()))
                .isPurchased(isPurchased)
                .reviewReason(novel.getReviewReason())
                .build();

        if (userId == null && redisCacheUtil != null) {
            try {
                redisCacheUtil.set(detailCacheKey, detailVO, Constants.CACHE_NOVEL_DETAIL_MINUTES, TimeUnit.MINUTES);
            } catch (Exception e) {
                log.debug("写入小说详情缓存失败, id={}", id, e);
            }
        }

        return detailVO;
    }

    private boolean hasPurchased(Long userId, Long novelId) {
        LambdaQueryWrapper<Purchase> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Purchase::getUserId, userId);
        wrapper.eq(Purchase::getNovelId, novelId);
        wrapper.isNull(Purchase::getChapterId);
        return purchaseMapper.selectCount(wrapper) > 0;
    }

    private java.util.Set<Long> getPurchasedChapterIds(Long userId, Long novelId) {
        LambdaQueryWrapper<Purchase> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Purchase::getUserId, userId);
        wrapper.eq(Purchase::getNovelId, novelId);
        wrapper.isNotNull(Purchase::getChapterId);
        List<Purchase> purchases = purchaseMapper.selectList(wrapper);
        return purchases.stream()
                .map(Purchase::getChapterId)
                .filter(chapterId -> chapterId != null)
                .collect(java.util.stream.Collectors.toSet());
    }

    private Map<Long, User> batchLoadAuthors(List<Novel> novels) {
        Set<Long> authorIds = novels.stream()
                .map(Novel::getAuthorId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        if (authorIds.isEmpty()) {
            return Collections.emptyMap();
        }
        List<User> authors = userMapper.selectBatchIds(authorIds);
        return authors.stream().collect(Collectors.toMap(User::getId, u -> u, (a, b) -> a));
    }

    private NovelVO toNovelVO(Novel novel, User author) {
        if (novel == null) {
            return null;
        }
        String authorAvatar = author != null ? author.getAvatar() : null;
        return NovelVO.builder()
                .id(novel.getId())
                .title(novel.getTitle())
                .cover(novel.getCover())
                .category(novel.getCategory())
                .intro(novel.getIntro())
                .authorId(novel.getAuthorId())
                .authorName(novel.getAuthorName() != null ? novel.getAuthorName() : "")
                .authorAvatar(authorAvatar)
                .price(novel.getPrice())
                .status(novel.getStatus())
                .readCount(novel.getReadCount())
                .createTime(novel.getCreateTime())
                .updateTime(novel.getUpdateTime())
                .reviewReason(novel.getReviewReason())
                .build();
    }

    private ChapterVO toChapterVO(Chapter chapter, Novel novel, java.util.Set<Long> purchasedChapterIds, boolean isWholeNovelPurchased) {
        int chapterOrder = chapter.getChapterOrder() != null ? chapter.getChapterOrder() : 0;
        boolean isNovelFree = novel != null && novel.getPrice() != null && novel.getPrice().compareTo(BigDecimal.ZERO) == 0;
        boolean isFree = isNovelFree || chapterOrder <= getFreeChaptersCount();
        boolean chapterPurchased = isWholeNovelPurchased || purchasedChapterIds.contains(chapter.getId());
        BigDecimal chapterPrice = calculateUnifiedChapterPrice(novel, chapter);
        return ChapterVO.builder()
                .id(chapter.getId())
                .novelId(chapter.getNovelId())
                .novelTitle(novel != null ? novel.getTitle() : "")
                .title(chapter.getTitle())
                .chapterOrder(chapter.getChapterOrder())
                .status(chapter.getStatus())
                .isFree(isFree)
                .isPurchased(chapterPurchased)
                .price(chapterPrice)
                .build();
    }

    private int getFreeChaptersCount() {
        if (pricingService != null) {
            return pricingService.getFreeChaptersCount();
        }
        return 3;
    }

    private BigDecimal calculateUnifiedChapterPrice(Novel novel, Chapter chapter) {
        if (pricingService != null && novel != null && chapter != null) {
            return pricingService.calculateChapterPrice(novel, chapter);
        }
        return calculateFallbackChapterPrice(novel);
    }

    private BigDecimal calculateFallbackChapterPrice(Novel novel) {
        if (novel == null || novel.getPrice() == null) {
            return BigDecimal.ZERO;
        }
        BigDecimal basePrice = novel.getPrice().multiply(new BigDecimal("0.1"));
        if (basePrice.compareTo(new BigDecimal("10")) < 0) {
            basePrice = new BigDecimal("10");
        }
        if (basePrice.compareTo(new BigDecimal("50")) > 0) {
            basePrice = new BigDecimal("50");
        }
        return basePrice.setScale(0, RoundingMode.HALF_UP);
    }

    @Override
    public ShelveCheckResultVO checkShelve(Long novelId) {
        Novel novel = novelMapper.selectById(novelId);
        if (novel == null) {
            throw new BizException(ErrorCode.NOVEL_NOT_FOUND);
        }

        LambdaQueryWrapper<Chapter> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Chapter::getNovelId, novelId);
        List<Chapter> chapters = chapterMapper.selectList(wrapper);

        int totalChapterCount = chapters.size();
        int approvedChapterCount = 0;
        int pendingChapterCount = 0;
        int rejectedChapterCount = 0;

        for (Chapter chapter : chapters) {
            if (chapter.getStatus() != null) {
                if (chapter.getStatus().equals(StatusEnum.CHAPTER_APPROVED)) {
                    approvedChapterCount++;
                } else if (chapter.getStatus().equals(StatusEnum.CHAPTER_PENDING)) {
                    pendingChapterCount++;
                } else if (chapter.getStatus().equals(StatusEnum.CHAPTER_REJECTED)) {
                    rejectedChapterCount++;
                }
            }
        }

        if (novel.getStatus() == StatusEnum.NOVEL_PENDING) {
            String reason = "该作品基础信息待审核，无法进行上架操作";
            return ShelveCheckResultVO.builder()
                    .canShelve(false)
                    .reason(reason)
                    .novelStatus(novel.getStatus())
                    .approvedChapterCount(approvedChapterCount)
                    .pendingChapterCount(pendingChapterCount)
                    .rejectedChapterCount(rejectedChapterCount)
                    .totalChapterCount(totalChapterCount)
                    .build();
        }

        if (novel.getStatus() == StatusEnum.NOVEL_REJECTED) {
            String reason = "该作品基础信息未通过审核，无法进行上架操作";
            return ShelveCheckResultVO.builder()
                    .canShelve(false)
                    .reason(reason)
                    .novelStatus(novel.getStatus())
                    .approvedChapterCount(approvedChapterCount)
                    .pendingChapterCount(pendingChapterCount)
                    .rejectedChapterCount(rejectedChapterCount)
                    .totalChapterCount(totalChapterCount)
                    .build();
        }

        if (totalChapterCount == 0) {
            return ShelveCheckResultVO.builder()
                    .canShelve(false)
                    .reason("该小说暂无章节内容，无法上架，请先创建并提交章节审核")
                    .novelStatus(novel.getStatus())
                    .approvedChapterCount(approvedChapterCount)
                    .pendingChapterCount(pendingChapterCount)
                    .rejectedChapterCount(rejectedChapterCount)
                    .totalChapterCount(totalChapterCount)
                    .build();
        }

        if (approvedChapterCount == 0) {
            return ShelveCheckResultVO.builder()
                    .canShelve(false)
                    .reason("该小说暂无已审核通过的章节，无法上架，请等待章节审核完成或重新提交章节内容")
                    .novelStatus(novel.getStatus())
                    .approvedChapterCount(approvedChapterCount)
                    .pendingChapterCount(pendingChapterCount)
                    .rejectedChapterCount(rejectedChapterCount)
                    .totalChapterCount(totalChapterCount)
                    .build();
        }

        return ShelveCheckResultVO.builder()
                .canShelve(true)
                .reason("所有条件满足，可以上架")
                .novelStatus(novel.getStatus())
                .approvedChapterCount(approvedChapterCount)
                .pendingChapterCount(pendingChapterCount)
                .rejectedChapterCount(rejectedChapterCount)
                .totalChapterCount(totalChapterCount)
                .build();
    }

    public void clearNovelCache(Long novelId, String category) {
        if (redisCacheUtil == null) return;
        try {
            redisCacheUtil.deleteByPattern("novel:list:*");
            redisCacheUtil.deleteByPattern("novel:hot:*");
            redisCacheUtil.deleteByPattern("novel:new:*");
            if (category != null && !category.isEmpty()) {
                redisCacheUtil.delete("novel:categories");
            }
            log.info("已清除小说[{}]相关缓存, category={}", novelId, category);
        } catch (Exception e) {
            log.warn("清除小说缓存失败, novelId={}", novelId, e);
        }
    }

    public void clearNovelDetailCache(Long novelId) {
        if (redisCacheUtil == null) return;
        try {
            redisCacheUtil.delete("novel:detail:" + novelId);
            log.info("已清除小说详情缓存, novelId={}", novelId);
        } catch (Exception e) {
            log.warn("清除小说详情缓存失败", e);
        }
    }
}
