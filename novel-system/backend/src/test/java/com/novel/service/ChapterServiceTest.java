package com.novel.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.novel.common.PageResult;
import com.novel.common.enums.ErrorCode;
import com.novel.common.enums.StatusEnum;
import com.novel.common.util.PriceCalculator;
import com.novel.common.util.PurchaseQueryUtil;
import com.novel.entity.Chapter;
import com.novel.entity.Novel;
import com.novel.entity.Purchase;
import com.novel.exception.BizException;
import com.novel.mapper.ChapterMapper;
import com.novel.mapper.NovelMapper;
import com.novel.mapper.PurchaseMapper;
import com.novel.service.PricingService;
import com.novel.service.impl.ChapterServiceImpl;
import com.novel.vo.ChapterContentVO;
import com.novel.vo.ChapterVO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 章节服务单元测试
 * 覆盖章节列表、章节内容阅读、权限检查等核心功能
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("章节服务测试")
class ChapterServiceTest {

    @Mock
    private ChapterMapper chapterMapper;

    @Mock
    private NovelMapper novelMapper;

    @Mock
    private PurchaseMapper purchaseMapper;

    @Mock
    private PricingService pricingService;

    @Mock
    private PriceCalculator priceCalculator;

    @Mock
    private PurchaseQueryUtil purchaseQueryUtil;

    @InjectMocks
    private ChapterServiceImpl chapterService;

    private Novel testNovel;
    private Chapter testChapter;
    private Chapter freeChapter;
    private Chapter paidChapter;

    @BeforeEach
    void setUp() {
        testNovel = new Novel();
        testNovel.setId(1L);
        testNovel.setTitle("测试小说");
        testNovel.setPrice(new BigDecimal("100"));
        testNovel.setStatus(StatusEnum.NOVEL_ONLINE);

        testChapter = new Chapter();
        testChapter.setId(10L);
        testChapter.setNovelId(1L);
        testChapter.setTitle("第一章");
        testChapter.setChapterOrder(1);
        testChapter.setStatus(StatusEnum.CHAPTER_APPROVED);
        testChapter.setContent("这是第一章的内容");
        testChapter.setWordCount(3000);

        freeChapter = new Chapter();
        freeChapter.setId(11L);
        freeChapter.setNovelId(1L);
        freeChapter.setTitle("第二章");
        freeChapter.setChapterOrder(2);
        freeChapter.setStatus(StatusEnum.CHAPTER_APPROVED);
        freeChapter.setContent("这是第二章的内容");
        freeChapter.setWordCount(3500);

        paidChapter = new Chapter();
        paidChapter.setId(12L);
        paidChapter.setNovelId(1L);
        paidChapter.setTitle("第四章");
        paidChapter.setChapterOrder(4);
        paidChapter.setStatus(StatusEnum.CHAPTER_APPROVED);
        paidChapter.setContent("这是第四章的内容");
        paidChapter.setWordCount(4000);
    }

    @Test
    @DisplayName("获取章节列表 - 成功场景")
    void getChapterList_Success() {
        when(novelMapper.selectById(1L)).thenReturn(testNovel);
        when(pricingService.getFreeChaptersCount()).thenReturn(3);
        when(purchaseQueryUtil.hasPurchasedNovel(1L, 1L)).thenReturn(false);
        when(purchaseQueryUtil.getPurchasedChapterIds(1L, 1L)).thenReturn(Collections.emptySet());

        Page<Chapter> pageResult = new Page<>(1, Integer.MAX_VALUE);
        pageResult.setRecords(Arrays.asList(testChapter, freeChapter, paidChapter));
        pageResult.setTotal(3L);
        when(chapterMapper.selectPage(any(), any(LambdaQueryWrapper.class))).thenReturn(pageResult);

        PageResult<ChapterVO> result = chapterService.getChapterListPaged(1L, 1L, 1, 100);

        assertNotNull(result);
        assertEquals(3, result.getTotal());
        assertEquals(3, result.getList().size());
    }

    @Test
    @DisplayName("获取章节列表 - 已购买整本小说")
    void getChapterList_PurchasedNovel() {
        when(novelMapper.selectById(1L)).thenReturn(testNovel);
        when(pricingService.getFreeChaptersCount()).thenReturn(3);
        when(purchaseQueryUtil.hasPurchasedNovel(1L, 1L)).thenReturn(true);

        Page<Chapter> pageResult = new Page<>(1, Integer.MAX_VALUE);
        pageResult.setRecords(Arrays.asList(testChapter, paidChapter));
        pageResult.setTotal(2L);
        when(chapterMapper.selectPage(any(), any(LambdaQueryWrapper.class))).thenReturn(pageResult);

        PageResult<ChapterVO> result = chapterService.getChapterListPaged(1L, 1L, 1, 100);

        assertNotNull(result);
        assertTrue(result.getList().stream().allMatch(ChapterVO::getIsPurchased));
    }

    @Test
    @DisplayName("获取章节列表 - 未登录用户")
    void getChapterList_NotLoggedIn() {
        when(novelMapper.selectById(1L)).thenReturn(testNovel);
        when(pricingService.getFreeChaptersCount()).thenReturn(3);

        Page<Chapter> pageResult = new Page<>(1, Integer.MAX_VALUE);
        pageResult.setRecords(Arrays.asList(testChapter));
        pageResult.setTotal(1L);
        when(chapterMapper.selectPage(any(), any(LambdaQueryWrapper.class))).thenReturn(pageResult);

        PageResult<ChapterVO> result = chapterService.getChapterListPaged(1L, null, 1, 100);

        assertNotNull(result);
        assertEquals(1, result.getList().size());
    }

    @Test
    @DisplayName("获取章节内容 - 免费小说")
    void getChapterContent_FreeNovel() {
        testNovel.setPrice(BigDecimal.ZERO);
        when(chapterMapper.selectById(10L)).thenReturn(testChapter);
        when(novelMapper.selectById(1L)).thenReturn(testNovel);

        ChapterContentVO result = chapterService.getChapterContent(10L, null);

        assertNotNull(result);
        assertTrue(result.getCanRead());
        assertTrue(result.getIsFree());
        assertNotNull(result.getContent());
    }

    @Test
    @DisplayName("获取章节内容 - 免费预览章节")
    void getChapterContent_FreePreview() {
        when(chapterMapper.selectById(10L)).thenReturn(testChapter);
        when(novelMapper.selectById(1L)).thenReturn(testNovel);
        when(pricingService.getFreeChaptersCount()).thenReturn(3);

        ChapterContentVO result = chapterService.getChapterContent(10L, null);

        assertNotNull(result);
        assertTrue(result.getCanRead());
        assertNotNull(result.getContent());
    }

    @Test
    @DisplayName("获取章节内容 - 章节不存在")
    void getChapterContent_ChapterNotFound() {
        when(chapterMapper.selectById(999L)).thenReturn(null);

        assertThrows(BizException.class, () -> chapterService.getChapterContent(999L, null));
    }

    @Test
    @DisplayName("获取章节内容 - 章节未审核")
    void getChapterContent_ChapterNotApproved() {
        testChapter.setStatus(StatusEnum.CHAPTER_PENDING);
        when(chapterMapper.selectById(10L)).thenReturn(testChapter);

        assertThrows(BizException.class, () -> chapterService.getChapterContent(10L, null));
    }

    @Test
    @DisplayName("获取章节内容 - 小说不存在")
    void getChapterContent_NovelNotFound() {
        when(chapterMapper.selectById(10L)).thenReturn(testChapter);
        when(novelMapper.selectById(1L)).thenReturn(null);

        assertThrows(BizException.class, () -> chapterService.getChapterContent(10L, null));
    }

    @Test
    @DisplayName("获取章节内容 - 小说已下架")
    void getChapterContent_NovelOffline() {
        testNovel.setStatus(StatusEnum.NOVEL_DOWN);
        when(chapterMapper.selectById(10L)).thenReturn(testChapter);
        when(novelMapper.selectById(1L)).thenReturn(testNovel);

        assertThrows(BizException.class, () -> chapterService.getChapterContent(10L, null));
    }

    @Test
    @DisplayName("获取章节内容 - 需要登录")
    void getChapterContent_NeedLogin() {
        when(chapterMapper.selectById(12L)).thenReturn(paidChapter);
        when(novelMapper.selectById(1L)).thenReturn(testNovel);
        when(pricingService.getFreeChaptersCount()).thenReturn(3);

        ChapterContentVO result = chapterService.getChapterContent(12L, null);

        assertNotNull(result);
        assertFalse(result.getCanRead());
        assertTrue(result.getNeedLogin());
        assertTrue(result.getLocked());
    }

    @Test
    @DisplayName("获取章节内容 - 用户已购买整本小说")
    void getChapterContent_PurchasedNovel() {
        when(chapterMapper.selectById(12L)).thenReturn(paidChapter);
        when(novelMapper.selectById(1L)).thenReturn(testNovel);
        when(pricingService.getFreeChaptersCount()).thenReturn(3);
        when(purchaseQueryUtil.hasPurchasedNovel(1L, 1L)).thenReturn(true);

        ChapterContentVO result = chapterService.getChapterContent(12L, 1L);

        assertNotNull(result);
        assertTrue(result.getCanRead());
        assertNotNull(result.getContent());
    }

    @Test
    @DisplayName("获取章节内容 - 用户已购买单章")
    void getChapterContent_PurchasedChapter() {
        when(chapterMapper.selectById(12L)).thenReturn(paidChapter);
        when(novelMapper.selectById(1L)).thenReturn(testNovel);
        when(pricingService.getFreeChaptersCount()).thenReturn(3);
        when(purchaseQueryUtil.hasPurchasedNovel(1L, 1L)).thenReturn(false);
        when(purchaseQueryUtil.hasPurchasedChapter(1L, 1L, 12L)).thenReturn(true);

        ChapterContentVO result = chapterService.getChapterContent(12L, 1L);

        assertNotNull(result);
        assertTrue(result.getCanRead());
        assertNotNull(result.getContent());
    }

    @Test
    @DisplayName("获取章节内容 - 需要购买")
    void getChapterContent_NeedPurchase() {
        when(chapterMapper.selectById(12L)).thenReturn(paidChapter);
        when(novelMapper.selectById(1L)).thenReturn(testNovel);
        when(pricingService.getFreeChaptersCount()).thenReturn(3);
        when(purchaseQueryUtil.hasPurchasedNovel(1L, 1L)).thenReturn(false);
        when(purchaseQueryUtil.hasPurchasedChapter(1L, 1L, 12L)).thenReturn(false);

        ChapterContentVO result = chapterService.getChapterContent(12L, 1L);

        assertNotNull(result);
        assertFalse(result.getCanRead());
        assertFalse(result.getNeedLogin());
        assertTrue(result.getLocked());
    }

    @Test
    @DisplayName("获取章节内容 - 预览内容不超过限制")
    void getChapterContent_PreviewContentLimit() {
        String longContent = "A".repeat(1000);
        testChapter.setContent(longContent);
        testChapter.setChapterOrder(1);

        when(chapterMapper.selectById(10L)).thenReturn(testChapter);
        when(novelMapper.selectById(1L)).thenReturn(testNovel);
        when(pricingService.getFreeChaptersCount()).thenReturn(3);

        ChapterContentVO result = chapterService.getChapterContent(10L, null);

        assertNotNull(result);
        assertNotNull(result.getContent());
        assertTrue(result.getContent().length() <= 503);
    }

    @Test
    @DisplayName("获取章节内容 - 短内容完整返回")
    void getChapterContent_ShortContent() {
        String shortContent = "短内容";
        testChapter.setContent(shortContent);
        testChapter.setChapterOrder(1);

        when(chapterMapper.selectById(10L)).thenReturn(testChapter);
        when(novelMapper.selectById(1L)).thenReturn(testNovel);
        when(pricingService.getFreeChaptersCount()).thenReturn(3);

        ChapterContentVO result = chapterService.getChapterContent(10L, null);

        assertNotNull(result);
        assertEquals(shortContent, result.getContent());
    }
}
