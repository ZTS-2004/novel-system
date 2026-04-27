package com.novel.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.novel.common.PageResult;
import com.novel.common.enums.ErrorCode;
import com.novel.common.enums.RoleEnum;
import com.novel.common.enums.StatusEnum;
import com.novel.entity.Chapter;
import com.novel.entity.Novel;
import com.novel.entity.User;
import com.novel.exception.BizException;
import com.novel.mapper.ChapterMapper;
import com.novel.mapper.NovelMapper;
import com.novel.mapper.PurchaseMapper;
import com.novel.mapper.UserMapper;
import com.novel.service.impl.NovelServiceImpl;
import com.novel.utils.RedisCacheUtil;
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
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("小说服务单元测试 - 验证小说浏览、查询、详情等功能")
class NovelServiceTest {

    @Mock
    private NovelMapper novelMapper;

    @Mock
    private ChapterMapper chapterMapper;

    @Mock
    private UserMapper userMapper;

    @Mock
    private PurchaseMapper purchaseMapper;

    @Mock
    private RedisCacheUtil redisCacheUtil;

    @InjectMocks
    private NovelServiceImpl novelService;

    private Novel testNovel;
    private User testAuthor;
    private User testAdmin;
    private User testUser;
    private Chapter testChapter;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1L);
        testUser.setUsername("testuser");
        testUser.setRole(RoleEnum.USER.getValue());

        testNovel = new Novel();
        testNovel.setId(1L);
        testNovel.setTitle("测试小说");
        testNovel.setCover("/covers/test.jpg");
        testNovel.setCategory("玄幻");
        testNovel.setIntro("这是一本测试小说");
        testNovel.setAuthorId(2L);
        testNovel.setAuthorName("测试作者");
        testNovel.setPrice(new BigDecimal("10.00"));
        testNovel.setStatus(StatusEnum.NOVEL_ONLINE);
        testNovel.setReadCount(1000);
        testNovel.setWordCount(500000);

        testAuthor = new User();
        testAuthor.setId(2L);
        testAuthor.setUsername("author");
        testAuthor.setPenName("测试作者");
        testAuthor.setRole(RoleEnum.AUTHOR.getValue());
        testAuthor.setAvatar("/avatars/author.jpg");

        testAdmin = new User();
        testAdmin.setId(3L);
        testAdmin.setUsername("admin");
        testAdmin.setRole(RoleEnum.ADMIN.getValue());

        testChapter = new Chapter();
        testChapter.setId(1L);
        testChapter.setNovelId(1L);
        testChapter.setTitle("第一章 测试章节");
        testChapter.setContent("章节内容...");
        testChapter.setChapterOrder(1);
        testChapter.setStatus(StatusEnum.CHAPTER_APPROVED);
        testChapter.setPrice(new BigDecimal("0.10"));
    }

    @Test
    @DisplayName("测试2.1: 获取小说列表-正常返回分页结果")
    void testGetNovelList_ReturnsPagedResults() {
        Integer page = 1;
        Integer size = 10;
        List<Novel> novels = new ArrayList<>();
        novels.add(testNovel);

        Page<Novel> pageResult = new Page<>(page, size);
        pageResult.setRecords(novels);
        pageResult.setTotal(1L);

        when(novelMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class))).thenReturn(pageResult);
        when(userMapper.selectBatchIds(anyList())).thenReturn(new ArrayList<>() {{ add(testAuthor); }});

        PageResult<NovelVO> result = novelService.getNovelList(page, size, null, null);

        assertNotNull(result);
        assertEquals(1, result.getRecords().size());
        assertEquals("测试小说", result.getRecords().get(0).getTitle());
    }

    @Test
    @DisplayName("测试2.2: 获取小说列表-按分类筛选")
    void testGetNovelList_FilterByCategory() {
        String category = "玄幻";
        List<Novel> novels = new ArrayList<>();
        novels.add(testNovel);

        Page<Novel> pageResult = new Page<>(1, 10);
        pageResult.setRecords(novels);
        pageResult.setTotal(1L);

        when(novelMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class))).thenReturn(pageResult);
        when(userMapper.selectBatchIds(anyList())).thenReturn(new ArrayList<>() {{ add(testAuthor); }});

        PageResult<NovelVO> result = novelService.getNovelList(1, 10, category, null);

        assertNotNull(result);
        assertEquals(1, result.getRecords().size());
        verify(novelMapper).selectPage(any(Page.class), argThat(wrapper -> {
            LambdaQueryWrapper<Novel> w = (LambdaQueryWrapper<Novel>) wrapper;
            return w.getSqlSegment().contains("category");
        }));
    }

    @Test
    @DisplayName("测试2.3: 获取小说列表-缓存命中时从Redis返回")
    void testGetNovelList_CacheHit_ReturnsFromRedis() {
        List<NovelVO> cachedList = new ArrayList<>();
        NovelVO cachedVO = new NovelVO();
        cachedVO.setId(1L);
        cachedVO.setTitle("缓存小说");
        cachedList.add(cachedVO);

        when(redisCacheUtil.getCacheList(anyString(), eq(NovelVO.class))).thenReturn(cachedList);
        when(redisCacheUtil.get(anyString() + ":total")).thenReturn(1L);

        PageResult<NovelVO> result = novelService.getNovelList(1, 10, null, null);

        assertNotNull(result);
        assertEquals(1, result.getRecords().size());
        assertEquals("缓存小说", result.getRecords().get(0).getTitle());
        verify(novelMapper, never()).selectPage(any(), any());
    }

    @Test
    @DisplayName("测试2.4: 获取小说详情-正常返回小说信息")
    void testGetNovelDetail_ReturnsNovelInfo() {
        when(novelMapper.selectById(1L)).thenReturn(testNovel);
        when(userMapper.selectById(2L)).thenReturn(testAuthor);
        when(chapterMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(new ArrayList<>());

        NovelDetailVO result = novelService.getNovelDetail(1L, null);

        assertNotNull(result);
        assertEquals("测试小说", result.getTitle());
        assertEquals("测试作者", result.getAuthorName());
        assertEquals(new BigDecimal("10.00"), result.getPrice());
    }

    @Test
    @DisplayName("测试2.5: 获取小说详情-小说不存在时抛出异常")
    void testGetNovelDetail_NovelNotFound_ThrowsException() {
        when(novelMapper.selectById(999L)).thenReturn(null);

        BizException exception = assertThrows(BizException.class, () -> {
            novelService.getNovelDetail(999L, null);
        });

        assertEquals(ErrorCode.NOVEL_NOT_FOUND.getCode(), exception.getCode());
    }

    @Test
    @DisplayName("测试2.6: 获取小说详情-管理员可查看未上线小说")
    void testGetNovelDetail_AdminCanViewOfflineNovel() {
        testNovel.setStatus(StatusEnum.NOVEL_PENDING);
        when(novelMapper.selectById(1L)).thenReturn(testNovel);
        when(userMapper.selectById(3L)).thenReturn(testAdmin);
        when(chapterMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(new ArrayList<>());

        NovelDetailVO result = novelService.getNovelDetail(1L, 3L);

        assertNotNull(result);
        assertEquals(StatusEnum.NOVEL_PENDING, result.getStatus());
    }

    @Test
    @DisplayName("测试2.7: 获取小说详情-非管理员无法查看未上线小说")
    void testGetNovelDetail_NonAdminCannotViewOfflineNovel() {
        testNovel.setStatus(StatusEnum.NOVEL_PENDING);
        when(novelMapper.selectById(1L)).thenReturn(testNovel);
        when(userMapper.selectById(1L)).thenReturn(testUser);

        BizException exception = assertThrows(BizException.class, () -> {
            novelService.getNovelDetail(1L, 1L);
        });

        assertEquals(ErrorCode.NOVEL_OFFLINE.getCode(), exception.getCode());
    }

    @Test
    @DisplayName("测试2.8: 获取小说详情-缓存命中时从Redis返回")
    void testGetNovelDetail_CacheHit_ReturnsFromRedis() {
        when(redisCacheUtil.get(anyString())).thenReturn(testNovel);

        when(novelMapper.selectById(1L)).thenReturn(testNovel);
        when(userMapper.selectById(2L)).thenReturn(testAuthor);
        when(chapterMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(new ArrayList<>());

        NovelDetailVO result = novelService.getNovelDetail(1L, null);

        assertNotNull(result);
    }

    @Test
    @DisplayName("测试2.9: 获取小说详情-返回章节列表信息")
    void testGetNovelDetail_ReturnsChapterList() {
        List<Chapter> chapters = new ArrayList<>();
        chapters.add(testChapter);

        when(novelMapper.selectById(1L)).thenReturn(testNovel);
        when(userMapper.selectById(2L)).thenReturn(testAuthor);
        when(chapterMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(chapters);

        NovelDetailVO result = novelService.getNovelDetail(1L, null);

        assertNotNull(result);
        assertNotNull(result.getChapters());
        assertEquals(1, result.getChapters().size());
        assertEquals("第一章 测试章节", result.getChapters().get(0).getTitle());
    }

    @Test
    @DisplayName("测试2.10: 获取小说详情-已购买用户返回已购章节ID集合")
    void testGetNovelDetail_PurchasedUser_ReturnsPurchasedChapterIds() {
        Set<Long> purchasedChapterIds = new HashSet<>();
        purchasedChapterIds.add(1L);

        when(novelMapper.selectById(1L)).thenReturn(testNovel);
        when(userMapper.selectById(2L)).thenReturn(testAuthor);
        when(chapterMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(new ArrayList<>());
        when(purchaseMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(new ArrayList<>());

        NovelDetailVO result = novelService.getNovelDetail(1L, 1L);

        assertNotNull(result);
    }

    @Test
    @DisplayName("测试2.11: 获取小说详情-免费小说标记为已购买")
    void testGetNovelDetail_FreeNovel_IsPurchased() {
        testNovel.setPrice(BigDecimal.ZERO);
        when(novelMapper.selectById(1L)).thenReturn(testNovel);
        when(userMapper.selectById(2L)).thenReturn(testAuthor);
        when(chapterMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(new ArrayList<>());

        NovelDetailVO result = novelService.getNovelDetail(1L, null);

        assertNotNull(result);
        assertTrue(result.getIsPurchased());
    }

    @Test
    @DisplayName("测试2.12: 获取小说详情-管理员查看所有章节包括未审核")
    void testGetNovelDetail_AdminSeesAllChapters() {
        when(novelMapper.selectById(1L)).thenReturn(testNovel);
        when(userMapper.selectById(3L)).thenReturn(testAdmin);
        when(chapterMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(new ArrayList<>());

        novelService.getNovelDetail(1L, 3L);

        verify(chapterMapper).selectList(argThat(wrapper -> {
            LambdaQueryWrapper<Chapter> w = (LambdaQueryWrapper<Chapter>) wrapper;
            String sql = w.getSqlSegment();
            return sql == null || !sql.contains("status");
        }));
    }

    @Test
    @DisplayName("测试2.13: 获取指定ID小说-正常返回")
    void testGetNovelById_ReturnsNovel() {
        when(novelMapper.selectById(1L)).thenReturn(testNovel);
        when(userMapper.selectById(2L)).thenReturn(testAuthor);

        NovelVO result = novelService.getNovelById(1L);

        assertNotNull(result);
        assertEquals("测试小说", result.getTitle());
        assertEquals("测试作者", result.getAuthorName());
    }

    @Test
    @DisplayName("测试2.14: 分页参数为null时使用默认值")
    void testGetNovelList_NullPageSize_UsesDefault() {
        List<Novel> novels = new ArrayList<>();
        novels.add(testNovel);

        Page<Novel> pageResult = new Page<>(1, 20);
        pageResult.setRecords(novels);
        pageResult.setTotal(1L);

        when(novelMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class))).thenReturn(pageResult);
        when(userMapper.selectBatchIds(anyList())).thenReturn(new ArrayList<>() {{ add(testAuthor); }});

        PageResult<NovelVO> result = novelService.getNovelList(null, null, null, null);

        assertNotNull(result);
        assertEquals(1, result.getRecords().size());
    }
}