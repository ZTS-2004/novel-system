package com.novel.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.novel.common.enums.StatusEnum;
import com.novel.entity.Chapter;
import com.novel.entity.Novel;
import com.novel.entity.Purchase;
import com.novel.exception.BizException;
import com.novel.mapper.ChapterMapper;
import com.novel.mapper.NovelMapper;
import com.novel.mapper.PurchaseMapper;
import com.novel.service.ChapterService;
import com.novel.utils.XssUtil;
import com.novel.vo.ChapterContentVO;
import com.novel.vo.ChapterVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ChapterServiceImpl implements ChapterService {

    @Autowired
    private ChapterMapper chapterMapper;

    @Autowired
    private NovelMapper novelMapper;

    @Autowired
    private PurchaseMapper purchaseMapper;

    @Override
    public List<ChapterVO> getChapterList(Long novelId) {
        LambdaQueryWrapper<Chapter> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Chapter::getNovelId, novelId);
        wrapper.eq(Chapter::getStatus, StatusEnum.CHAPTER_APPROVED);
        wrapper.orderByAsc(Chapter::getChapterOrder);

        return chapterMapper.selectList(wrapper).stream()
                .map(this::toChapterVO)
                .collect(Collectors.toList());
    }

    @Override
    public ChapterContentVO getChapterContent(Long id, Long userId) {
        Chapter chapter = chapterMapper.selectById(id);
        if (chapter == null) {
            throw new BizException(4006, "章节不存在");
        }

        if (chapter.getStatus() != StatusEnum.CHAPTER_APPROVED) {
            throw new BizException(4009, "章节未发布或已下架");
        }

        Novel novel = novelMapper.selectById(chapter.getNovelId());
        if (novel == null) {
            throw new BizException(4005, "小说不存在");
        }

        if (novel.getStatus() != StatusEnum.NOVEL_ONLINE) {
            throw new BizException(4008, "小说已下架");
        }

        int chapterOrder = chapter.getChapterOrder() != null ? chapter.getChapterOrder() : 0;
        boolean isNovelFree = novel.getPrice() == null || novel.getPrice().compareTo(java.math.BigDecimal.ZERO) == 0;
        boolean isFree = isNovelFree || chapterOrder <= 2;

        if (isFree) {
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

        if (userId == null) {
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
                    .chapterPrice(calculateChapterPrice(novel.getPrice()))
                    .build();
        }

        boolean hasPurchasedNovel = hasPurchasedNovel(userId, novel.getId());
        boolean hasPurchasedChapter = hasPurchasedChapter(userId, novel.getId(), id);

        if (hasPurchasedNovel || hasPurchasedChapter) {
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
                .chapterPrice(calculateChapterPrice(novel.getPrice()))
                .build();
    }

    private java.math.BigDecimal calculateChapterPrice(java.math.BigDecimal novelPrice) {
        java.math.BigDecimal chapterPrice = novelPrice.multiply(new java.math.BigDecimal("0.1"));
        if (chapterPrice.compareTo(new java.math.BigDecimal("10")) < 0) {
            chapterPrice = new java.math.BigDecimal("10");
        }
        if (chapterPrice.compareTo(new java.math.BigDecimal("50")) > 0) {
            chapterPrice = new java.math.BigDecimal("50");
        }
        return chapterPrice.setScale(0, java.math.RoundingMode.HALF_UP);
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

    private ChapterVO toChapterVO(Chapter chapter) {
        Novel novel = novelMapper.selectById(chapter.getNovelId());
        int chapterOrder = chapter.getChapterOrder() != null ? chapter.getChapterOrder() : 0;
        boolean isFree = chapterOrder <= 2;
        return ChapterVO.builder()
                .id(chapter.getId())
                .novelId(chapter.getNovelId())
                .novelTitle(novel != null ? novel.getTitle() : "")
                .title(chapter.getTitle())
                .chapterOrder(chapter.getChapterOrder())
                .status(chapter.getStatus())
                .isFree(isFree)
                .build();
    }
}
