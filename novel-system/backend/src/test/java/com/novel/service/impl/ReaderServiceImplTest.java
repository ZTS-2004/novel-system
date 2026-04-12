package com.novel.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.novel.common.PageResult;
import com.novel.common.enums.ErrorCode;
import com.novel.common.enums.StatusEnum;
import com.novel.entity.*;
import com.novel.exception.BizException;
import com.novel.mapper.*;
import com.novel.utils.RedisCacheUtil;
import com.novel.vo.NovelVO;
import com.novel.vo.ReadingHistoryVO;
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

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class ReaderServiceImplTest {

    @Mock
    private NovelMapper novelMapper;

    @Mock
    private ChapterMapper chapterMapper;

    @Mock
    private PurchaseMapper purchaseMapper;

    @Mock
    private FavoriteMapper favoriteMapper;

    @Mock
    private ReviewMapper reviewMapper;

    @Mock
    private UserMapper userMapper;

    @Mock
    private ReadingHistoryMapper readingHistoryMapper;

    @Mock
    private RedisCacheUtil redisCacheUtil;

    @InjectMocks
    private ReaderServiceImpl readerService;

    private Novel testNovel;
    private Chapter testChapter;
    private User testUser;
    private static final Long TEST_USER_ID = 1L;
    private static final Long TEST_NOVEL_ID = 10L;
    private static final Long TEST_CHAPTER_ID = 100L;

    @BeforeAll
    static void initMybatisPlusCache() {
        MybatisPlusTestHelper.initCache();
    }

    @BeforeEach
    void setUp() {
        testNovel = new Novel();
        testNovel.setId(TEST_NOVEL_ID);
        testNovel.setTitle("斗破苍穹");
        testNovel.setAuthorName("天蚕土豆");
        testNovel.setCategory("玄幻");
        testNovel.setStatus(StatusEnum.NOVEL_ONLINE);
        testNovel.setPrice(new java.math.BigDecimal("100"));
        testNovel.setReadCount(1000);
        testNovel.setWordCount(100000);

        testChapter = new Chapter();
        testChapter.setId(TEST_CHAPTER_ID);
        testChapter.setNovelId(TEST_NOVEL_ID);
        testChapter.setTitle("第一章");
        testChapter.setChapterOrder(1);
        testChapter.setStatus(StatusEnum.CHAPTER_APPROVED);

        testUser = new User();
        testUser.setId(TEST_USER_ID);
        testUser.setUsername("testuser");
        testUser.setRole(0);
    }

    @Test
    @DisplayName("搜索小说 - 成功")
    void testSearchNovelsSuccess() {
        Page<Novel> mockPage = new Page<>(1, 20);
        mockPage.setRecords(Arrays.asList(testNovel));
        mockPage.setTotal(1);

        when(novelMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class))).thenReturn(mockPage);
        when(userMapper.selectById(any())).thenReturn(testUser);
        when(chapterMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(10L);

        PageResult<NovelVO> result = readerService.searchNovels("斗破", 1, 20);

        assertNotNull(result);
        assertFalse(result.getRecords().isEmpty());
    }

    @Test
    @DisplayName("搜索小说 - 关键词为空返回空列表")
    void testSearchNovelsEmptyKeyword() {
        PageResult<NovelVO> result = readerService.searchNovels("", 1, 20);

        assertNotNull(result);
        assertTrue(result.getRecords().isEmpty());
    }

    @Test
    @DisplayName("搜索小说 - 关键词少于2个字符抛异常")
    void testSearchNovelsKeywordTooShort() {
        BizException exception = assertThrows(BizException.class, () -> readerService.searchNovels("斗", 1, 20));
        assertEquals(ErrorCode.SEARCH_KEYWORD_TOO_SHORT.getCode(), exception.getCode());
    }

    @Test
    @DisplayName("获取热门小说 - 缓存命中")
    void testGetHotNovelsCacheHit() {
        when(redisCacheUtil.getCacheList(anyString(), any())).thenReturn(Arrays.asList(NovelVO.builder().id(TEST_NOVEL_ID).title("斗破苍穹").build()));

        List<NovelVO> result = readerService.getHotNovels(10);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(novelMapper, never()).selectList(any(LambdaQueryWrapper.class));
    }

    @Test
    @DisplayName("获取热门小说 - 缓存未命中查询数据库")
    void testGetHotNovelsCacheMiss() {
        when(redisCacheUtil.getCacheList(anyString(), any())).thenReturn(null);
        when(novelMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Arrays.asList(testNovel));
        when(userMapper.selectById(any())).thenReturn(testUser);
        when(chapterMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Collections.emptyList());

        List<NovelVO> result = readerService.getHotNovels(10);

        assertNotNull(result);
        assertFalse(result.isEmpty());
    }

    @Test
    @DisplayName("添加收藏 - 成功")
    void testAddFavoriteSuccess() {
        when(novelMapper.selectById(TEST_NOVEL_ID)).thenReturn(testNovel);
        when(favoriteMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(0L);
        when(favoriteMapper.insert(any(Favorite.class))).thenReturn(1);

        assertDoesNotThrow(() -> readerService.addFavorite(TEST_USER_ID, TEST_NOVEL_ID));
        verify(favoriteMapper).insert(any(Favorite.class));
    }

    @Test
    @DisplayName("添加收藏 - 未登录")
    void testAddFavoriteNotLogin() {
        BizException exception = assertThrows(BizException.class, () -> readerService.addFavorite(null, TEST_NOVEL_ID));
        assertEquals(ErrorCode.UNAUTHORIZED.getCode(), exception.getCode());
    }

    @Test
    @DisplayName("添加收藏 - 小说不存在")
    void testAddFavoriteNovelNotFound() {
        when(novelMapper.selectById(999L)).thenReturn(null);

        BizException exception = assertThrows(BizException.class, () -> readerService.addFavorite(TEST_USER_ID, 999L));
        assertEquals(ErrorCode.NOVEL_NOT_FOUND.getCode(), exception.getCode());
    }

    @Test
    @DisplayName("添加收藏 - 小说已下架")
    void testAddFavoriteNovelOffline() {
        testNovel.setStatus(StatusEnum.NOVEL_DOWN);
        when(novelMapper.selectById(TEST_NOVEL_ID)).thenReturn(testNovel);

        BizException exception = assertThrows(BizException.class, () -> readerService.addFavorite(TEST_USER_ID, TEST_NOVEL_ID));
        assertEquals(ErrorCode.NOVEL_OFFLINE.getCode(), exception.getCode());
    }

    @Test
    @DisplayName("添加收藏 - 已收藏")
    void testAddFavoriteAlreadyExists() {
        when(novelMapper.selectById(TEST_NOVEL_ID)).thenReturn(testNovel);
        when(favoriteMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(1L);

        BizException exception = assertThrows(BizException.class, () -> readerService.addFavorite(TEST_USER_ID, TEST_NOVEL_ID));
        assertEquals(ErrorCode.FAVORITE_EXISTS.getCode(), exception.getCode());
        verify(favoriteMapper, never()).insert(any(Favorite.class));
    }

    @Test
    @DisplayName("取消收藏 - 成功")
    void testRemoveFavoriteSuccess() {
        when(favoriteMapper.delete(any(LambdaQueryWrapper.class))).thenReturn(1);

        assertDoesNotThrow(() -> readerService.removeFavorite(TEST_USER_ID, TEST_NOVEL_ID));
        verify(favoriteMapper).delete(any(LambdaQueryWrapper.class));
    }

    @Test
    @DisplayName("检查收藏状态 - 已收藏")
    void testIsFavoriteTrue() {
        when(favoriteMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(1L);

        boolean result = readerService.isFavorite(TEST_USER_ID, TEST_NOVEL_ID);

        assertTrue(result);
    }

    @Test
    @DisplayName("检查收藏状态 - 未收藏")
    void testIsFavoriteFalse() {
        when(favoriteMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(0L);

        boolean result = readerService.isFavorite(TEST_USER_ID, TEST_NOVEL_ID);

        assertFalse(result);
    }

    @Test
    @DisplayName("检查收藏状态 - 用户为null返回false")
    void testIsFavoriteUserNull() {
        boolean result = readerService.isFavorite(null, TEST_NOVEL_ID);

        assertFalse(result);
    }

    @Test
    @DisplayName("保存阅读历史 - 新增记录")
    void testSaveReadingHistoryInsert() {
        when(novelMapper.selectById(TEST_NOVEL_ID)).thenReturn(testNovel);
        when(chapterMapper.selectById(TEST_CHAPTER_ID)).thenReturn(testChapter);
        when(readingHistoryMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);
        when(readingHistoryMapper.insert(any(ReadingHistory.class))).thenReturn(1);

        assertDoesNotThrow(() -> readerService.saveReadingHistory(TEST_USER_ID, TEST_NOVEL_ID, TEST_CHAPTER_ID, 1, 50));
        verify(readingHistoryMapper).insert(any(ReadingHistory.class));
    }

    @Test
    @DisplayName("保存阅读历史 - 更新已有记录")
    void testSaveReadingHistoryUpdate() {
        ReadingHistory existingHistory = new ReadingHistory();
        existingHistory.setId(1L);
        existingHistory.setUserId(TEST_USER_ID);
        existingHistory.setNovelId(TEST_NOVEL_ID);
        existingHistory.setChapterId(TEST_CHAPTER_ID);
        existingHistory.setProgress(30);

        when(novelMapper.selectById(TEST_NOVEL_ID)).thenReturn(testNovel);
        when(chapterMapper.selectById(TEST_CHAPTER_ID)).thenReturn(testChapter);
        when(readingHistoryMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(existingHistory);
        when(readingHistoryMapper.updateById(any(ReadingHistory.class))).thenReturn(1);

        assertDoesNotThrow(() -> readerService.saveReadingHistory(TEST_USER_ID, TEST_NOVEL_ID, TEST_CHAPTER_ID, 2, 80));
        verify(readingHistoryMapper).updateById(any(ReadingHistory.class));
        verify(readingHistoryMapper, never()).insert(any(ReadingHistory.class));
    }

    @Test
    @DisplayName("保存阅读历史 - 未登录")
    void testSaveReadingHistoryNotLogin() {
        BizException exception = assertThrows(BizException.class, () -> readerService.saveReadingHistory(null, TEST_NOVEL_ID, TEST_CHAPTER_ID, 1, 0));
        assertEquals(ErrorCode.UNAUTHORIZED.getCode(), exception.getCode());
    }

    @Test
    @DisplayName("保存阅读历史 - 小说不存在")
    void testSaveReadingHistoryNovelNotFound() {
        when(novelMapper.selectById(999L)).thenReturn(null);

        BizException exception = assertThrows(BizException.class, () -> readerService.saveReadingHistory(TEST_USER_ID, 999L, TEST_CHAPTER_ID, 1, 0));
        assertEquals(ErrorCode.NOVEL_NOT_FOUND.getCode(), exception.getCode());
    }

    @Test
    @DisplayName("保存阅读历史 - 章节不存在")
    void testSaveReadingHistoryChapterNotFound() {
        when(novelMapper.selectById(TEST_NOVEL_ID)).thenReturn(testNovel);
        when(chapterMapper.selectById(999L)).thenReturn(null);

        BizException exception = assertThrows(BizException.class, () -> readerService.saveReadingHistory(TEST_USER_ID, TEST_NOVEL_ID, 999L, 1, 0));
        assertEquals(ErrorCode.CHAPTER_NOT_FOUND.getCode(), exception.getCode());
    }

    @Test
    @DisplayName("获取阅读历史 - 成功")
    void testGetReadingHistorySuccess() {
        ReadingHistory history = new ReadingHistory();
        history.setId(1L);
        history.setUserId(TEST_USER_ID);
        history.setNovelId(TEST_NOVEL_ID);
        history.setChapterId(TEST_CHAPTER_ID);
        history.setChapterOrder(1);
        history.setProgress(50);
        history.setUpdateTime(LocalDateTime.now());

        Page<ReadingHistory> mockPage = new Page<>(1, 20);
        mockPage.setRecords(Arrays.asList(history));
        mockPage.setTotal(1);

        when(readingHistoryMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class))).thenReturn(mockPage);
        when(novelMapper.selectBatchIds(any())).thenReturn(Arrays.asList(testNovel));
        when(chapterMapper.selectBatchIds(any())).thenReturn(Arrays.asList(testChapter));

        PageResult<ReadingHistoryVO> result = readerService.getReadingHistory(TEST_USER_ID, 1, 20);

        assertNotNull(result);
        assertEquals(1, result.getRecords().size());
        assertEquals("斗破苍穹", result.getRecords().get(0).getNovelTitle());
    }

    @Test
    @DisplayName("获取阅读历史 - 用户为null返回空")
    void testGetReadingHistoryUserNull() {
        PageResult<ReadingHistoryVO> result = readerService.getReadingHistory(null, 1, 20);

        assertNotNull(result);
        assertTrue(result.getRecords().isEmpty());
    }

    @Test
    @DisplayName("获取阅读进度 - 成功")
    void testGetReadingProgressSuccess() {
        ReadingHistory history = new ReadingHistory();
        history.setId(1L);
        history.setUserId(TEST_USER_ID);
        history.setNovelId(TEST_NOVEL_ID);
        history.setChapterId(TEST_CHAPTER_ID);
        history.setChapterOrder(1);
        history.setProgress(50);

        when(readingHistoryMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(history);
        when(chapterMapper.selectById(TEST_CHAPTER_ID)).thenReturn(testChapter);
        when(novelMapper.selectById(TEST_NOVEL_ID)).thenReturn(testNovel);

        ReadingHistoryVO result = readerService.getReadingProgress(TEST_USER_ID, TEST_NOVEL_ID);

        assertNotNull(result);
        assertEquals(50, result.getProgress());
        assertEquals("第一章", result.getChapterTitle());
    }

    @Test
    @DisplayName("获取阅读进度 - 无记录返回null")
    void testGetReadingProgressNotFound() {
        when(readingHistoryMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);

        ReadingHistoryVO result = readerService.getReadingProgress(TEST_USER_ID, TEST_NOVEL_ID);

        assertNull(result);
    }

    @Test
    @DisplayName("获取阅读进度 - 参数为null返回null")
    void testGetReadingProgressNullParams() {
        assertNull(readerService.getReadingProgress(null, TEST_NOVEL_ID));
        assertNull(readerService.getReadingProgress(TEST_USER_ID, null));
    }

    @Test
    @DisplayName("获取分类列表 - 缓存命中")
    void testGetCategoriesCacheHit() {
        when(redisCacheUtil.get(anyString(), any())).thenReturn(Arrays.asList("玄幻", "都市"));

        List<String> result = readerService.getCategories();

        assertNotNull(result);
        assertEquals(2, result.size());
        verify(novelMapper, never()).selectList(any(LambdaQueryWrapper.class));
    }

    @Test
    @DisplayName("获取阅读统计 - 用户为null返回默认值")
    void testGetReadingStatsUserNull() {
        Map<String, Object> stats = readerService.getReadingStats(null);

        assertNotNull(stats);
        assertEquals(0, stats.get("readingDays"));
        assertEquals(0, stats.get("totalReadCount"));
        assertEquals(0, stats.get("purchasedCount"));
        assertEquals(0, stats.get("favoriteCount"));
    }
}
