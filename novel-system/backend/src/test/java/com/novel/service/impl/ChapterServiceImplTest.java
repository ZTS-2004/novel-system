package com.novel.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.novel.common.enums.ErrorCode;
import com.novel.common.enums.StatusEnum;
import com.novel.entity.Chapter;
import com.novel.entity.Novel;
import com.novel.entity.Purchase;
import com.novel.exception.BizException;
import com.novel.mapper.ChapterMapper;
import com.novel.mapper.NovelMapper;
import com.novel.mapper.PurchaseMapper;
import com.novel.vo.ChapterContentVO;
import com.novel.vo.ChapterVO;
import com.novel.util.MybatisPlusTestHelper;
import org.junit.jupiter.api.BeforeAll;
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
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class ChapterServiceImplTest {

    @Mock
    private ChapterMapper chapterMapper;

    @Mock
    private NovelMapper novelMapper;

    @Mock
    private PurchaseMapper purchaseMapper;

    @InjectMocks
    private ChapterServiceImpl chapterService;

    private Novel testNovel;
    private Chapter freeChapter;
    private Chapter paidChapter;
    private static final Long TEST_NOVEL_ID = 1L;
    private static final Long TEST_FREE_CHAPTER_ID = 10L;
    private static final Long TEST_PAID_CHAPTER_ID = 20L;
    private static final Long TEST_USER_ID = 5L;

    @BeforeEach
    void setUp() {
        testNovel = new Novel();
        testNovel.setId(TEST_NOVEL_ID);
        testNovel.setTitle("斗破苍穹");
        testNovel.setPrice(new BigDecimal("100"));
        testNovel.setStatus(StatusEnum.NOVEL_ONLINE);

        freeChapter = new Chapter();
        freeChapter.setId(TEST_FREE_CHAPTER_ID);
        freeChapter.setNovelId(TEST_NOVEL_ID);
        freeChapter.setTitle("第一章 陨落的天才");
        freeChapter.setChapterOrder(1);
        freeChapter.setWordCount(3000);
        freeChapter.setContent("这是第一章的内容，讲述主角萧炎的故事...");
        freeChapter.setStatus(StatusEnum.CHAPTER_APPROVED);

        paidChapter = new Chapter();
        paidChapter.setId(TEST_PAID_CHAPTER_ID);
        paidChapter.setNovelId(TEST_NOVEL_ID);
        paidChapter.setTitle("第五章 炼药师大会");
        paidChapter.setChapterOrder(5);
        paidChapter.setWordCount(4000);
        paidChapter.setContent("这是第五章的内容...");
        paidChapter.setStatus(StatusEnum.CHAPTER_APPROVED);
    }

    @BeforeAll
    static void initMybatisPlusCache() {
        MybatisPlusTestHelper.initCache();
    }

    @Test
    @DisplayName("获取章节列表 - 成功（未登录用户）")
    void testGetChapterListWithoutUser() {
        Page<Chapter> mockPage = new Page<>(1, Integer.MAX_VALUE);
        mockPage.setRecords(Arrays.asList(freeChapter, paidChapter));
        mockPage.setTotal(2);

        when(novelMapper.selectById(TEST_NOVEL_ID)).thenReturn(testNovel);
        when(chapterMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class))).thenReturn(mockPage);
        when(purchaseMapper.selectCount(any())).thenReturn(0L);

        List<ChapterVO> result = chapterService.getChapterList(TEST_NOVEL_ID, null);

        assertNotNull(result);
        assertEquals(2, result.size());
    }

    @Test
    @DisplayName("获取章节列表 - 已购买整本小说")
    void testGetChapterListWithPurchasedNovel() {
        Page<Chapter> mockPage = new Page<>(1, Integer.MAX_VALUE);
        mockPage.setRecords(Arrays.asList(freeChapter, paidChapter));
        mockPage.setTotal(2);

        when(novelMapper.selectById(TEST_NOVEL_ID)).thenReturn(testNovel);
        when(chapterMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class))).thenReturn(mockPage);
        when(purchaseMapper.selectCount(any())).thenReturn(1L);

        List<ChapterVO> result = chapterService.getChapterList(TEST_NOVEL_ID, TEST_USER_ID);

        assertNotNull(result);
        assertEquals(2, result.size());
    }

    @Test
    @DisplayName("获取章节内容 - 免费章节")
    void testGetChapterContentForFreeChapter() {
        Novel freeNovel = new Novel();
        freeNovel.setId(TEST_NOVEL_ID);
        freeNovel.setTitle("免费小说");
        freeNovel.setPrice(BigDecimal.ZERO);
        freeNovel.setStatus(StatusEnum.NOVEL_ONLINE);

        when(chapterMapper.selectById(TEST_FREE_CHAPTER_ID)).thenReturn(freeChapter);
        when(novelMapper.selectById(TEST_NOVEL_ID)).thenReturn(freeNovel);

        ChapterContentVO result = chapterService.getChapterContent(TEST_FREE_CHAPTER_ID, null);

        assertNotNull(result);
        assertEquals(TEST_FREE_CHAPTER_ID, result.getId());
        assertTrue(result.getCanRead());
        assertTrue(result.getIsPurchased());
        assertTrue(result.getIsFree());
        assertNotNull(result.getContent());
    }

    @Test
    @DisplayName("获取章节内容 - 免费范围内的付费章节（预览模式）")
    void testGetChapterContentForPreviewChapter() {
        Chapter previewChapter = new Chapter();
        previewChapter.setId(15L);
        previewChapter.setNovelId(TEST_NOVEL_ID);
        previewChapter.setTitle("第三章");
        previewChapter.setChapterOrder(3);
        previewChapter.setWordCount(2000);
        previewChapter.setContent("这是一段很长的内容..." + "x".repeat(600));
        previewChapter.setStatus(StatusEnum.CHAPTER_APPROVED);

        when(chapterMapper.selectById(15L)).thenReturn(previewChapter);
        when(novelMapper.selectById(TEST_NOVEL_ID)).thenReturn(testNovel);

        ChapterContentVO result = chapterService.getChapterContent(15L, null);

        assertNotNull(result);
        assertTrue(result.getCanRead());
        assertNotNull(result.getContent());
        assertTrue(result.getContent().length() <= 503);
    }

    @Test
    @DisplayName("获取章节内容 - 未登录用户访问付费章节")
    void testGetChapterContentPaidChapterNotLoggedIn() {
        when(chapterMapper.selectById(TEST_PAID_CHAPTER_ID)).thenReturn(paidChapter);
        when(novelMapper.selectById(TEST_NOVEL_ID)).thenReturn(testNovel);

        ChapterContentVO result = chapterService.getChapterContent(TEST_PAID_CHAPTER_ID, null);

        assertNotNull(result);
        assertFalse(result.getCanRead());
        assertTrue(result.getLocked());
        assertTrue(result.getNeedLogin());
        assertNull(result.getContent());
    }

    @Test
    @DisplayName("获取章节内容 - 已购买该章节")
    void testGetChapterContentPurchasedChapter() {
        when(chapterMapper.selectById(TEST_PAID_CHAPTER_ID)).thenReturn(paidChapter);
        when(novelMapper.selectById(TEST_NOVEL_ID)).thenReturn(testNovel);
        when(purchaseMapper.selectCount(any())).thenReturn(1L);

        ChapterContentVO result = chapterService.getChapterContent(TEST_PAID_CHAPTER_ID, TEST_USER_ID);

        assertNotNull(result);
        assertTrue(result.getCanRead());
        assertTrue(result.getIsPurchased());
        assertNotNull(result.getContent());
    }

    @Test
    @DisplayName("获取章节内容 - 未购买需解锁")
    void testGetChapterContentNotPurchased() {
        when(chapterMapper.selectById(TEST_PAID_CHAPTER_ID)).thenReturn(paidChapter);
        when(novelMapper.selectById(TEST_NOVEL_ID)).thenReturn(testNovel);
        when(purchaseMapper.selectCount(any())).thenReturn(0L);

        ChapterContentVO result = chapterService.getChapterContent(TEST_PAID_CHAPTER_ID, TEST_USER_ID);

        assertNotNull(result);
        assertFalse(result.getCanRead());
        assertTrue(result.getLocked());
        assertFalse(result.getNeedLogin());
        assertNull(result.getContent());
    }

    @Test
    @DisplayName("获取章节内容 - 章节不存在")
    void testGetChapterContentNotFound() {
        when(chapterMapper.selectById(999L)).thenReturn(null);

        BizException exception = assertThrows(BizException.class, () -> chapterService.getChapterContent(999L, null));
        assertEquals(4006, exception.getCode());
    }

    @Test
    @DisplayName("获取章节内容 - 章节未审核")
    void testGetChapterContentPendingReview() {
        Chapter pendingChapter = new Chapter();
        pendingChapter.setId(30L);
        pendingChapter.setNovelId(TEST_NOVEL_ID);
        pendingChapter.setStatus(StatusEnum.CHAPTER_PENDING);

        when(chapterMapper.selectById(30L)).thenReturn(pendingChapter);

        BizException exception = assertThrows(BizException.class, () -> chapterService.getChapterContent(30L, null));
        assertEquals(4009, exception.getCode());
    }

    @Test
    @DisplayName("获取章节内容 - 小说已下架")
    void testGetChapterContentNovelOffline() {
        Novel offlineNovel = new Novel();
        offlineNovel.setId(TEST_NOVEL_ID);
        offlineNovel.setStatus(StatusEnum.NOVEL_DOWN);

        when(chapterMapper.selectById(TEST_PAID_CHAPTER_ID)).thenReturn(paidChapter);
        when(novelMapper.selectById(TEST_NOVEL_ID)).thenReturn(offlineNovel);

        BizException exception = assertThrows(BizException.class, () -> chapterService.getChapterContent(TEST_PAID_CHAPTER_ID, null));
        assertEquals(4008, exception.getCode());
    }

    @Test
    @DisplayName("获取章节内容 - 关联小说不存在")
    void testGetChapterContentNovelNotFound() {
        when(chapterMapper.selectById(TEST_PAID_CHAPTER_ID)).thenReturn(paidChapter);
        when(novelMapper.selectById(TEST_NOVEL_ID)).thenReturn(null);

        BizException exception = assertThrows(BizException.class, () -> chapterService.getChapterContent(TEST_PAID_CHAPTER_ID, null));
        assertEquals(4005, exception.getCode());
    }
}
