package com.novel.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.novel.common.PageResult;
import com.novel.entity.*;
import com.novel.mapper.*;
import com.novel.utils.RedisCacheUtil;
import com.novel.vo.NovelVO;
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
class RecommendServiceImplTest {

    @Mock
    private NovelMapper novelMapper;

    @Mock
    private ReadingHistoryMapper readingHistoryMapper;

    @Mock
    private FavoriteMapper favoriteMapper;

    @Mock
    private PurchaseMapper purchaseMapper;

    @Mock
    private RedisCacheUtil redisCacheUtil;

    @InjectMocks
    private RecommendServiceImpl recommendService;

    private Novel testNovel;
    private static final Long TEST_USER_ID = 1L;
    private static final Long TEST_NOVEL_ID = 10L;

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
        testNovel.setAuthorId(99L);
        testNovel.setCategory("玄幻");
        testNovel.setStatus(1);
        testNovel.setReadCount(1000);
        testNovel.setPrice(new BigDecimal("100"));
    }

    @Test
    @DisplayName("获取推荐 - 缓存命中")
    void testGetRecommendationsCacheHit() {
        NovelVO cachedNovel = NovelVO.builder().id(TEST_NOVEL_ID).title("斗破苍穹").build();
        when(redisCacheUtil.getCacheList(anyString(), eq(NovelVO.class))).thenReturn(Arrays.asList(cachedNovel));

        PageResult<NovelVO> result = recommendService.getRecommendations(TEST_USER_ID, 1, 10);

        assertNotNull(result);
        assertEquals(1, result.getRecords().size());
        verify(novelMapper, never()).selectList(any(LambdaQueryWrapper.class));
    }

    @Test
    @DisplayName("获取推荐 - 未登录用户返回热门推荐")
    void testGetRecommendationsNoUser() {
        when(redisCacheUtil.getCacheList(anyString(), eq(NovelVO.class))).thenReturn(null);
        when(novelMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Arrays.asList(testNovel));

        PageResult<NovelVO> result = recommendService.getRecommendations(null, 1, 10);

        assertNotNull(result);
        verify(redisCacheUtil).setCacheList(anyString(), anyList(), anyInt());
    }

    @Test
    @DisplayName("获取推荐 - 个性化推荐")
    void testGetRecommendationsPersonalized() {
        ReadingHistory history = new ReadingHistory();
        history.setUserId(TEST_USER_ID);
        history.setNovelId(TEST_NOVEL_ID);

        Favorite favorite = new Favorite();
        favorite.setUserId(TEST_USER_ID);
        favorite.setNovelId(TEST_NOVEL_ID);

        Novel otherNovel = new Novel();
        otherNovel.setId(20L);
        otherNovel.setTitle("武动乾坤");
        otherNovel.setAuthorId(99L);
        otherNovel.setCategory("玄幻");
        otherNovel.setStatus(1);
        otherNovel.setReadCount(800);

        when(redisCacheUtil.getCacheList(anyString(), eq(NovelVO.class))).thenReturn(null);
        when(readingHistoryMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Arrays.asList(history));
        when(novelMapper.selectById(TEST_NOVEL_ID)).thenReturn(testNovel);
        when(favoriteMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Arrays.asList(favorite));
        when(purchaseMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Collections.emptyList());
        when(novelMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Arrays.asList(otherNovel));

        PageResult<NovelVO> result = recommendService.getRecommendations(TEST_USER_ID, 1, 10);

        assertNotNull(result);
    }

    @Test
    @DisplayName("获取推荐 - 个性化推荐为空时回退热门")
    void testGetRecommendationsFallbackToHot() {
        when(redisCacheUtil.getCacheList(anyString(), eq(NovelVO.class))).thenReturn(null);
        when(readingHistoryMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Collections.emptyList());
        when(favoriteMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Collections.emptyList());
        when(novelMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Arrays.asList(testNovel));

        PageResult<NovelVO> result = recommendService.getRecommendations(TEST_USER_ID, 1, 10);

        assertNotNull(result);
    }

    @Test
    @DisplayName("获取推荐 - 分页参数为null使用默认值")
    void testGetRecommendationsNullPaging() {
        when(redisCacheUtil.getCacheList(anyString(), eq(NovelVO.class))).thenReturn(null);
        when(novelMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Arrays.asList(testNovel));

        PageResult<NovelVO> result = recommendService.getRecommendations(null, null, null);

        assertNotNull(result);
    }

    @Test
    @DisplayName("获取推荐 - size超过20限制为20")
    void testGetRecommendationsSizeLimit() {
        when(redisCacheUtil.getCacheList(anyString(), eq(NovelVO.class))).thenReturn(null);
        when(novelMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Arrays.asList(testNovel));

        PageResult<NovelVO> result = recommendService.getRecommendations(null, 1, 100);

        assertNotNull(result);
    }

    @Test
    @DisplayName("获取相似小说 - 成功")
    void testGetSimilarNovelsSuccess() {
        Novel similarNovel = new Novel();
        similarNovel.setId(20L);
        similarNovel.setTitle("武动乾坤");
        similarNovel.setCategory("玄幻");
        similarNovel.setStatus(1);
        similarNovel.setReadCount(800);

        when(novelMapper.selectById(TEST_NOVEL_ID)).thenReturn(testNovel);
        when(novelMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Arrays.asList(similarNovel));

        List<NovelVO> result = recommendService.getSimilarNovels(TEST_NOVEL_ID, 5);

        assertNotNull(result);
        assertFalse(result.isEmpty());
    }

    @Test
    @DisplayName("获取相似小说 - 小说不存在返回空")
    void testGetSimilarNovelsNotFound() {
        when(novelMapper.selectById(999L)).thenReturn(null);

        List<NovelVO> result = recommendService.getSimilarNovels(999L, 5);

        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("获取相似小说 - limit为null默认5")
    void testGetSimilarNovelsNullLimit() {
        when(novelMapper.selectById(TEST_NOVEL_ID)).thenReturn(testNovel);
        when(novelMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Collections.emptyList());

        List<NovelVO> result = recommendService.getSimilarNovels(TEST_NOVEL_ID, null);

        assertNotNull(result);
    }

    @Test
    @DisplayName("获取热门推荐 - 缓存命中")
    void testGetHotRecommendationsCacheHit() {
        NovelVO cachedNovel = NovelVO.builder().id(TEST_NOVEL_ID).title("斗破苍穹").build();
        when(redisCacheUtil.getCacheList(anyString(), eq(NovelVO.class))).thenReturn(Arrays.asList(cachedNovel));

        List<NovelVO> result = recommendService.getHotRecommendations(10);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(novelMapper, never()).selectList(any(LambdaQueryWrapper.class));
    }

    @Test
    @DisplayName("获取热门推荐 - 缓存未命中查询数据库")
    void testGetHotRecommendationsCacheMiss() {
        when(redisCacheUtil.getCacheList(anyString(), eq(NovelVO.class))).thenReturn(null);
        when(novelMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Arrays.asList(testNovel));

        List<NovelVO> result = recommendService.getHotRecommendations(10);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(redisCacheUtil).setCacheList(anyString(), anyList(), anyInt());
    }

    @Test
    @DisplayName("获取热门推荐 - limit为null默认10")
    void testGetHotRecommendationsNullLimit() {
        when(redisCacheUtil.getCacheList(anyString(), eq(NovelVO.class))).thenReturn(null);
        when(novelMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Collections.emptyList());

        List<NovelVO> result = recommendService.getHotRecommendations(null);

        assertNotNull(result);
    }

    @Test
    @DisplayName("获取热门推荐 - limit超过20限制为20")
    void testGetHotRecommendationsLimitOverMax() {
        when(redisCacheUtil.getCacheList(anyString(), eq(NovelVO.class))).thenReturn(null);
        when(novelMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Collections.emptyList());

        List<NovelVO> result = recommendService.getHotRecommendations(100);

        assertNotNull(result);
    }
}
