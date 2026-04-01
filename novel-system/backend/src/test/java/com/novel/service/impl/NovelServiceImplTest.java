package com.novel.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.novel.common.PageResult;
import com.novel.entity.Chapter;
import com.novel.entity.Novel;
import com.novel.entity.User;
import com.novel.exception.BizException;
import com.novel.mapper.ChapterMapper;
import com.novel.mapper.NovelMapper;
import com.novel.mapper.PurchaseMapper;
import com.novel.mapper.SubscriptionMapper;
import com.novel.mapper.UserMapper;
import com.novel.vo.NovelDetailVO;
import com.novel.vo.NovelVO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NovelServiceImplTest {

    @Mock
    private NovelMapper novelMapper;

    @Mock
    private ChapterMapper chapterMapper;

    @Mock
    private UserMapper userMapper;

    @Mock
    private PurchaseMapper purchaseMapper;

    @Mock
    private SubscriptionMapper subscriptionMapper;

    @InjectMocks
    private NovelServiceImpl novelService;

    private Novel testNovel;
    private User testAuthor;
    private Chapter testChapter;

    @BeforeEach
    void setUp() {
        testAuthor = new User();
        testAuthor.setId(1L);
        testAuthor.setUsername("author1");
        testAuthor.setAvatar("/upload/avatars/avatar1.jpg");

        testNovel = new Novel();
        testNovel.setId(1L);
        testNovel.setTitle("测试小说");
        testNovel.setAuthorId(1L);
        testNovel.setAuthorName("author1");
        testNovel.setCategory("玄幻");
        testNovel.setIntro("这是一本测试小说");
        testNovel.setPrice(BigDecimal.ZERO);
        testNovel.setStatus(1);
        testNovel.setReadCount(1000);
        testNovel.setWordCount(100000);
        testNovel.setRating(BigDecimal.valueOf(4.5));
        testNovel.setRatingCount(100);
        testNovel.setCreateTime(LocalDateTime.now());
        testNovel.setUpdateTime(LocalDateTime.now());

        testChapter = new Chapter();
        testChapter.setId(1L);
        testChapter.setNovelId(1L);
        testChapter.setTitle("第一章");
        testChapter.setChapterOrder(1);
        testChapter.setStatus(1);
        testChapter.setWordCount(3000);
    }

    @Test
    @DisplayName("获取小说详情 - 成功")
    void testGetNovelDetailSuccess() {
        when(novelMapper.selectById(1L)).thenReturn(testNovel);
        when(userMapper.selectById(1L)).thenReturn(testAuthor);
        when(chapterMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Arrays.asList(testChapter));
        when(subscriptionMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(10L);

        NovelDetailVO result = novelService.getNovelDetail(1L, null);

        assertNotNull(result);
        assertEquals("测试小说", result.getTitle());
        assertEquals("author1", result.getAuthorName());
        assertEquals(1, result.getChapters().size());
        assertTrue(result.getIsPurchased());
    }

    @Test
    @DisplayName("获取小说详情 - 小说不存在")
    void testGetNovelDetailNotFound() {
        when(novelMapper.selectById(999L)).thenReturn(null);

        BizException exception = assertThrows(BizException.class, () -> {
            novelService.getNovelDetail(999L, null);
        });

        assertEquals(4005, exception.getCode());
    }

    @Test
    @DisplayName("获取小说列表 - 成功")
    void testGetNovelListSuccess() {
        List<Novel> novels = Arrays.asList(testNovel);
        when(novelMapper.selectPage(any(), any(LambdaQueryWrapper.class))).thenAnswer(invocation -> {
            com.baomidou.mybatisplus.extension.plugins.pagination.Page<Novel> page = invocation.getArgument(0);
            page.setRecords(novels);
            page.setTotal(1);
            return page;
        });

        PageResult<NovelVO> result = novelService.getNovelList(1, 10, null, null);

        assertNotNull(result);
        assertEquals(1, result.getTotal());
        assertEquals(1, result.getRecords().size());
    }

    @Test
    @DisplayName("获取小说列表 - 按分类筛选")
    void testGetNovelListWithCategory() {
        List<Novel> novels = Arrays.asList(testNovel);
        when(novelMapper.selectPage(any(), any(LambdaQueryWrapper.class))).thenAnswer(invocation -> {
            com.baomidou.mybatisplus.extension.plugins.pagination.Page<Novel> page = invocation.getArgument(0);
            page.setRecords(novels);
            page.setTotal(1);
            return page;
        });

        PageResult<NovelVO> result = novelService.getNovelList(1, 10, "玄幻", null);

        assertNotNull(result);
        assertEquals(1, result.getRecords().size());
    }

    @Test
    @DisplayName("获取小说详情 - 付费小说未购买")
    void testGetNovelDetailPaidNotPurchased() {
        testNovel.setPrice(BigDecimal.valueOf(30));
        when(novelMapper.selectById(1L)).thenReturn(testNovel);
        when(userMapper.selectById(1L)).thenReturn(testAuthor);
        when(chapterMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Collections.emptyList());
        when(purchaseMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(0L);
        when(subscriptionMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(0L);

        NovelDetailVO result = novelService.getNovelDetail(1L, 2L);

        assertNotNull(result);
        assertFalse(result.getIsPurchased());
    }

    @Test
    @DisplayName("获取小说详情 - 付费小说已购买")
    void testGetNovelDetailPaidPurchased() {
        testNovel.setPrice(BigDecimal.valueOf(30));
        when(novelMapper.selectById(1L)).thenReturn(testNovel);
        when(userMapper.selectById(1L)).thenReturn(testAuthor);
        when(chapterMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Collections.emptyList());
        when(purchaseMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(1L);
        when(subscriptionMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(0L);

        NovelDetailVO result = novelService.getNovelDetail(1L, 2L);

        assertNotNull(result);
        assertTrue(result.getIsPurchased());
    }
}
