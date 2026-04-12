package com.novel.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.novel.common.PageResult;
import com.novel.entity.News;
import com.novel.mapper.NewsMapper;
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

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class NewsServiceImplTest {

    @Mock
    private NewsMapper newsMapper;

    @InjectMocks
    private NewsServiceImpl newsService;

    private News testNews;

    @BeforeEach
    void setUp() {
        testNews = new News();
        testNews.setId(1L);
        testNews.setTitle("测试新闻");
        testNews.setContent("新闻内容");
        testNews.setCategory("公告");
        testNews.setStatus(1);
        testNews.setIsCarousel(0);
        testNews.setCarouselOrder(99);
        testNews.setViewCount(10);
        testNews.setPublishTime(LocalDateTime.now());
    }

    @Test
    @DisplayName("获取新闻列表 - 成功")
    void testGetNewsListSuccess() {
        Page<News> mockPage = new Page<>(1, 10);
        mockPage.setRecords(Arrays.asList(testNews));
        mockPage.setTotal(1);

        when(newsMapper.selectPage(any(Page.class), any())).thenReturn(mockPage);

        PageResult<News> result = newsService.getNewsList(1, 10, null, null, null, null);

        assertNotNull(result);
        assertEquals(1, result.getRecords().size());
    }

    @Test
    @DisplayName("获取新闻列表 - 带分类过滤")
    void testGetNewsListWithCategory() {
        Page<News> mockPage = new Page<>(1, 10);
        when(newsMapper.selectPage(any(Page.class), any())).thenReturn(mockPage);

        PageResult<News> result = newsService.getNewsList(1, 10, "公告", null, null, null);

        assertNotNull(result);
    }

    @Test
    @DisplayName("获取新闻列表 - 带关键词搜索")
    void testGetNewsListWithKeyword() {
        Page<News> mockPage = new Page<>(1, 10);
        when(newsMapper.selectPage(any(Page.class), any())).thenReturn(mockPage);

        PageResult<News> result = newsService.getNewsList(1, 10, null, null, null, "测试");

        assertNotNull(result);
    }

    @Test
    @DisplayName("获取新闻列表 - 分页参数为null使用默认值")
    void testGetNewsListNullPaging() {
        Page<News> mockPage = new Page<>(1, 10);
        when(newsMapper.selectPage(any(Page.class), any())).thenReturn(mockPage);

        PageResult<News> result = newsService.getNewsList(null, null, null, null, null, null);

        assertNotNull(result);
    }

    @Test
    @DisplayName("获取新闻详情 - 成功")
    void testGetNewsByIdSuccess() {
        when(newsMapper.selectById(1L)).thenReturn(testNews);

        News result = newsService.getNewsById(1L);

        assertNotNull(result);
        assertEquals("测试新闻", result.getTitle());
    }

    @Test
    @DisplayName("获取新闻详情 - 不存在返回null")
    void testGetNewsByIdNotFound() {
        when(newsMapper.selectById(999L)).thenReturn(null);

        News result = newsService.getNewsById(999L);

        assertNull(result);
    }

    @Test
    @DisplayName("创建新闻 - 成功")
    void testCreateNewsSuccess() {
        News news = new News();
        news.setTitle("新新闻");
        news.setContent("内容");

        when(newsMapper.insert(any(News.class))).thenReturn(1);

        assertDoesNotThrow(() -> newsService.createNews(news));
        verify(newsMapper).insert(any(News.class));
    }

    @Test
    @DisplayName("创建新闻 - 默认值填充")
    void testCreateNewsDefaultValues() {
        News news = new News();
        news.setTitle("新新闻");

        when(newsMapper.insert(any(News.class))).thenReturn(1);

        newsService.createNews(news);

        assertNotNull(news.getPublishTime());
        assertEquals(1, news.getStatus());
        assertEquals(0, news.getViewCount());
        assertEquals(99, news.getCarouselOrder());
        assertEquals(0, news.getIsCarousel());
    }

    @Test
    @DisplayName("更新新闻 - 成功")
    void testUpdateNewsSuccess() {
        when(newsMapper.updateById(any(News.class))).thenReturn(1);

        assertDoesNotThrow(() -> newsService.updateNews(testNews));
    }

    @Test
    @DisplayName("删除新闻 - 成功")
    void testDeleteNewsSuccess() {
        when(newsMapper.deleteById(1L)).thenReturn(1);

        assertDoesNotThrow(() -> newsService.deleteNews(1L));
        verify(newsMapper).deleteById(1L);
    }

    @Test
    @DisplayName("更新状态 - 成功")
    void testUpdateStatusSuccess() {
        when(newsMapper.updateById(any(News.class))).thenReturn(1);

        assertDoesNotThrow(() -> newsService.updateStatus(1L, 0));
    }

    @Test
    @DisplayName("更新轮播 - 成功")
    void testUpdateCarouselSuccess() {
        when(newsMapper.updateById(any(News.class))).thenReturn(1);

        assertDoesNotThrow(() -> newsService.updateCarousel(1L, 1));
    }

    @Test
    @DisplayName("获取轮播新闻 - 成功")
    void testGetCarouselNewsSuccess() {
        testNews.setIsCarousel(1);
        Page<News> mockPage = new Page<>(1, 10);
        mockPage.setRecords(Arrays.asList(testNews));

        when(newsMapper.selectPage(any(Page.class), any())).thenReturn(mockPage);

        PageResult<News> result = newsService.getCarouselNews(1, 10);

        assertNotNull(result);
        assertEquals(1, result.getRecords().size());
    }

    @Test
    @DisplayName("获取轮播新闻 - 分页参数为null使用默认值")
    void testGetCarouselNewsNullPaging() {
        Page<News> mockPage = new Page<>(1, 10);
        when(newsMapper.selectPage(any(Page.class), any())).thenReturn(mockPage);

        PageResult<News> result = newsService.getCarouselNews(null, null);

        assertNotNull(result);
    }

    @Test
    @DisplayName("增加浏览量 - 成功")
    void testIncrementViewCountSuccess() {
        when(newsMapper.selectById(1L)).thenReturn(testNews);
        when(newsMapper.updateById(any(News.class))).thenReturn(1);

        newsService.incrementViewCount(1L);

        assertEquals(11, testNews.getViewCount());
        verify(newsMapper).updateById(testNews);
    }

    @Test
    @DisplayName("增加浏览量 - 新闻不存在不操作")
    void testIncrementViewCountNotFound() {
        when(newsMapper.selectById(999L)).thenReturn(null);

        newsService.incrementViewCount(999L);

        verify(newsMapper, never()).updateById(any(News.class));
    }

    @Test
    @DisplayName("批量删除 - 成功")
    void testBatchDeleteSuccess() {
        when(newsMapper.deleteBatchIds(anyList())).thenReturn(2);

        newsService.batchDelete(Arrays.asList(1L, 2L));

        verify(newsMapper).deleteBatchIds(anyList());
    }

    @Test
    @DisplayName("批量删除 - 空列表不操作")
    void testBatchDeleteEmptyList() {
        newsService.batchDelete(Collections.emptyList());

        verify(newsMapper, never()).deleteBatchIds(anyList());
    }

    @Test
    @DisplayName("批量删除 - null不操作")
    void testBatchDeleteNull() {
        newsService.batchDelete(null);

        verify(newsMapper, never()).deleteBatchIds(anyList());
    }

    @Test
    @DisplayName("批量更新状态 - 成功")
    void testBatchUpdateStatusSuccess() {
        when(newsMapper.updateById(any(News.class))).thenReturn(1);

        newsService.batchUpdateStatus(Arrays.asList(1L, 2L), 0);

        verify(newsMapper, times(2)).updateById(any(News.class));
    }

    @Test
    @DisplayName("批量更新轮播 - 成功")
    void testBatchUpdateCarouselSuccess() {
        when(newsMapper.updateById(any(News.class))).thenReturn(1);

        newsService.batchUpdateCarousel(Arrays.asList(1L, 2L), 1);

        verify(newsMapper, times(2)).updateById(any(News.class));
    }
}
