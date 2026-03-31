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

        if (novel.getStatus() != StatusEnum.NOVEL_APPROVED) {
            throw new BizException(4008, "小说已下架");
        }

        boolean isPurchased = novel.getPrice().compareTo(java.math.BigDecimal.ZERO) == 0 ||
                (userId != null && hasPurchased(userId, novel.getId()));

        boolean isFree = chapter.getChapterOrder() != null && chapter.getChapterOrder() <= 2;

        boolean canRead = isFree || isPurchased;

        if (!canRead) {
            throw new BizException(4007, "请先购买小说");
        }

        String safeContent = isFree ? XssUtil.clean(chapter.getContent()) : null;

        return ChapterContentVO.builder()
                .id(chapter.getId())
                .novelId(chapter.getNovelId())
                .novelTitle(novel.getTitle())
                .title(chapter.getTitle())
                .content(safeContent)
                .wordCount(chapter.getWordCount())
                .chapterOrder(chapter.getChapterOrder())
                .isPurchased(isPurchased)
                .isFree(isFree)
                .canRead(canRead)
                .build();
    }

    private boolean hasPurchased(Long userId, Long novelId) {
        LambdaQueryWrapper<Purchase> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Purchase::getUserId, userId);
        wrapper.eq(Purchase::getNovelId, novelId);
        return purchaseMapper.selectCount(wrapper) > 0;
    }

    private ChapterVO toChapterVO(Chapter chapter) {
        Novel novel = novelMapper.selectById(chapter.getNovelId());
        return ChapterVO.builder()
                .id(chapter.getId())
                .novelId(chapter.getNovelId())
                .novelTitle(novel != null ? novel.getTitle() : "")
                .title(chapter.getTitle())
                .chapterOrder(chapter.getChapterOrder())
                .status(chapter.getStatus())
                .build();
    }
}
