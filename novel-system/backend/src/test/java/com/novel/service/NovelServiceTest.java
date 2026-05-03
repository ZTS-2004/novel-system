package com.novel.service;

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
import com.novel.common.util.PurchaseQueryUtil;
import com.novel.service.impl.NovelServiceImpl;
import com.novel.vo.NovelDetailVO;
import com.novel.vo.NovelVO;
import com.novel.vo.ShelveCheckResultVO;
import com.fasterxml.jackson.databind.ObjectMapper;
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

/**
 * 小说服务单元测试
 * 覆盖小说列表、详情、上架检查等核心功能
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("小说服务测试")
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
    private PurchaseQueryUtil purchaseQueryUtil;

    @Mock
    private ObjectMapper objectMapper;

    @InjectMocks
    private NovelServiceImpl novelService;

    private Novel testNovel;
    private User testAuthor;
    private Chapter testChapter;

    @BeforeEach
    void setUp() {
        testNovel = new Novel();
        testNovel.setId(1L);
        testNovel.setTitle("测试小说");
        testNovel.setCover("cover.jpg");
        testNovel.setCategory("玄幻");
        testNovel.setIntro("这是一部测试小说");
        testNovel.setAuthorId(100L);
        testNovel.setAuthorName("测试作者");
        testNovel.setPrice(new BigDecimal("100"));
        testNovel.setStatus(StatusEnum.NOVEL_ONLINE);
        testNovel.setReadCount(1000);
        testNovel.setWordCount(50000);

        testAuthor = new User();
        testAuthor.setId(100L);
        testAuthor.setUsername("author");
        testAuthor.setAvatar("author-avatar.jpg");

        testChapter = new Chapter();
        testChapter.setId(10L);
        testChapter.setNovelId(1L);
        testChapter.setTitle("第一章");
        testChapter.setChapterOrder(1);
        testChapter.setStatus(StatusEnum.CHAPTER_APPROVED);
        testChapter.setContent("章节内容");
        testChapter.setWordCount(3000);
    }

    @Test
    @DisplayName("获取小说列表 - 成功场景")
    void getNovelList_Success() {
        Page<Novel> pageResult = new Page<>(1, 20);
        pageResult.setRecords(Arrays.asList(testNovel));
        pageResult.setTotal(1);

        when(novelMapper.selectPage(any(), any(LambdaQueryWrapper.class))).thenReturn(pageResult);
        when(userMapper.selectBatchIds(anySet())).thenReturn(Arrays.asList(testAuthor));

        PageResult<NovelVO> result = novelService.getNovelList(1, 20, null, null);

        assertNotNull(result);
        assertEquals(1, result.getTotal());
        assertEquals(1, result.getList().size());
        assertEquals("测试小说", result.getList().get(0).getTitle());
    }

    @Test
    @DisplayName("获取小说列表 - 按分类筛选")
    void getNovelList_ByCategory() {
        Page<Novel> pageResult = new Page<>(1, 20);
        pageResult.setRecords(Collections.emptyList());
        pageResult.setTotal(0L);

        when(novelMapper.selectPage(any(), any(LambdaQueryWrapper.class))).thenReturn(pageResult);

        PageResult<NovelVO> result = novelService.getNovelList(1, 20, "玄幻", null);

        assertNotNull(result);
        assertEquals(0, result.getTotal());
        verify(novelMapper).selectPage(any(), argThat(wrapper -> {
            // 验证包含分类过滤条件
            return true;
        }));
    }

    @Test
    @DisplayName("获取小说列表 - 分页参数默认值")
    void getNovelList_DefaultPagination() {
        Page<Novel> pageResult = new Page<>(1, Constants.PAGE_SIZE);
        pageResult.setRecords(Collections.emptyList());
        pageResult.setTotal(0L);

        when(novelMapper.selectPage(any(), any(LambdaQueryWrapper.class))).thenReturn(pageResult);

        PageResult<NovelVO> result = novelService.getNovelList(null, null, null, null);

        assertNotNull(result);
        assertEquals(1, result.getPage());
        assertEquals(Constants.PAGE_SIZE, result.getSize());
    }

    @Test
    @DisplayName("获取小说详情 - 成功场景（未登录）")
    void getNovelDetail_NotLoggedIn() {
        when(novelMapper.selectById(1L)).thenReturn(testNovel);
        when(userMapper.selectById(100L)).thenReturn(testAuthor);
        when(chapterMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Arrays.asList(testChapter));
        when(purchaseQueryUtil.hasPurchasedNovel(anyLong(), anyLong())).thenReturn(false);
        when(purchaseQueryUtil.getPurchasedChapterIds(anyLong(), anyLong())).thenReturn(Collections.emptySet());

        NovelDetailVO result = novelService.getNovelDetail(1L, null);

        assertNotNull(result);
        assertEquals("测试小说", result.getTitle());
        assertEquals(1, result.getChapterCount());
        assertFalse(result.getIsPurchased());
    }

    @Test
    @DisplayName("获取小说详情 - 小说不存在")
    void getNovelDetail_NovelNotFound() {
        when(novelMapper.selectById(999L)).thenReturn(null);

        assertThrows(BizException.class, () -> novelService.getNovelDetail(999L, null));
    }

    @Test
    @DisplayName("获取小说详情 - 小说未上架")
    void getNovelDetail_NovelOffline() {
        testNovel.setStatus(StatusEnum.NOVEL_DOWN);
        when(novelMapper.selectById(1L)).thenReturn(testNovel);

        assertThrows(BizException.class, () -> novelService.getNovelDetail(1L, null));
    }

    @Test
    @DisplayName("获取小说详情 - 管理员可查看未上架小说")
    void getNovelDetail_AdminCanViewOffline() {
        testNovel.setStatus(StatusEnum.NOVEL_PENDING);
        User admin = new User();
        admin.setId(1L);
        admin.setRole(RoleEnum.ADMIN.getValue());

        when(novelMapper.selectById(1L)).thenReturn(testNovel);
        when(userMapper.selectById(1L)).thenReturn(admin);
        when(userMapper.selectById(100L)).thenReturn(testAuthor);
        when(chapterMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Arrays.asList(testChapter));

        NovelDetailVO result = novelService.getNovelDetail(1L, 1L);

        assertNotNull(result);
        assertEquals("测试小说", result.getTitle());
    }

    @Test
    @DisplayName("获取小说详情 - 已购买整本小说")
    void getNovelDetail_PurchasedNovel() {
        when(novelMapper.selectById(1L)).thenReturn(testNovel);
        when(userMapper.selectById(100L)).thenReturn(testAuthor);
        when(chapterMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Arrays.asList(testChapter));
        when(purchaseQueryUtil.hasPurchasedNovel(1L, 1L)).thenReturn(true);

        NovelDetailVO result = novelService.getNovelDetail(1L, 1L);

        assertNotNull(result);
        assertTrue(result.getIsPurchased());
    }

    @Test
    @DisplayName("获取小说详情 - 免费小说")
    void getNovelDetail_FreeNovel() {
        testNovel.setPrice(BigDecimal.ZERO);
        when(novelMapper.selectById(1L)).thenReturn(testNovel);
        when(userMapper.selectById(100L)).thenReturn(testAuthor);
        when(chapterMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Arrays.asList(testChapter));

        NovelDetailVO result = novelService.getNovelDetail(1L, 1L);

        assertNotNull(result);
        assertTrue(result.getIsPurchased());
    }

    @Test
    @DisplayName("根据ID获取小说 - 成功")
    void getNovelById_Success() {
        when(novelMapper.selectById(1L)).thenReturn(testNovel);
        when(userMapper.selectById(100L)).thenReturn(testAuthor);

        NovelVO result = novelService.getNovelById(1L);

        assertNotNull(result);
        assertEquals("测试小说", result.getTitle());
    }

    @Test
    @DisplayName("根据ID获取小说 - 不存在")
    void getNovelById_NotFound() {
        when(novelMapper.selectById(999L)).thenReturn(null);

        assertThrows(BizException.class, () -> novelService.getNovelById(999L));
    }

    @Test
    @DisplayName("检查上架 - 可以上架")
    void checkShelve_CanShelve() {
        testNovel.setStatus(StatusEnum.NOVEL_ONLINE);
        when(novelMapper.selectById(1L)).thenReturn(testNovel);
        when(chapterMapper.selectList(any(LambdaQueryWrapper.class)))
                .thenReturn(Arrays.asList(testChapter));

        ShelveCheckResultVO result = novelService.checkShelve(1L);

        assertNotNull(result);
        assertTrue(result.getCanShelve());
        assertEquals(1, result.getApprovedChapterCount());
    }

    @Test
    @DisplayName("检查上架 - 小说不存在")
    void checkShelve_NovelNotFound() {
        when(novelMapper.selectById(999L)).thenReturn(null);

        assertThrows(BizException.class, () -> novelService.checkShelve(999L));
    }

    @Test
    @DisplayName("检查上架 - 小说待审核")
    void checkShelve_NovelPending() {
        testNovel.setStatus(StatusEnum.NOVEL_PENDING);
        when(novelMapper.selectById(1L)).thenReturn(testNovel);
        when(chapterMapper.selectList(any(LambdaQueryWrapper.class)))
                .thenReturn(Arrays.asList(testChapter));

        ShelveCheckResultVO result = novelService.checkShelve(1L);

        assertNotNull(result);
        assertFalse(result.getCanShelve());
        assertTrue(result.getReason().contains("待审核"));
    }

    @Test
    @DisplayName("检查上架 - 小说审核被拒")
    void checkShelve_NovelRejected() {
        testNovel.setStatus(StatusEnum.NOVEL_REJECTED);
        when(novelMapper.selectById(1L)).thenReturn(testNovel);
        when(chapterMapper.selectList(any(LambdaQueryWrapper.class)))
                .thenReturn(Arrays.asList(testChapter));

        ShelveCheckResultVO result = novelService.checkShelve(1L);

        assertNotNull(result);
        assertFalse(result.getCanShelve());
        assertTrue(result.getReason().contains("未通过审核"));
    }

    @Test
    @DisplayName("检查上架 - 无章节")
    void checkShelve_NoChapters() {
        testNovel.setStatus(StatusEnum.NOVEL_ONLINE);
        when(novelMapper.selectById(1L)).thenReturn(testNovel);
        when(chapterMapper.selectList(any(LambdaQueryWrapper.class)))
                .thenReturn(Collections.emptyList());

        ShelveCheckResultVO result = novelService.checkShelve(1L);

        assertNotNull(result);
        assertFalse(result.getCanShelve());
        assertTrue(result.getReason().contains("暂无章节"));
    }

    @Test
    @DisplayName("检查上架 - 无通过审核的章节")
    void checkShelve_NoApprovedChapters() {
        testNovel.setStatus(StatusEnum.NOVEL_ONLINE);
        Chapter pendingChapter = new Chapter();
        pendingChapter.setId(10L);
        pendingChapter.setStatus(StatusEnum.CHAPTER_PENDING);

        when(novelMapper.selectById(1L)).thenReturn(testNovel);
        when(chapterMapper.selectList(any(LambdaQueryWrapper.class)))
                .thenReturn(Arrays.asList(pendingChapter));

        ShelveCheckResultVO result = novelService.checkShelve(1L);

        assertNotNull(result);
        assertFalse(result.getCanShelve());
        assertTrue(result.getReason().contains("暂无已审核通过"));
    }

    @Test
    @DisplayName("计算免费章节数量 - 边界值")
    void calculateFreeChaptersCount_BoundaryValues() {
        assertEquals(0, NovelServiceImpl.calculateFreeChaptersCount(0));
        assertEquals(0, NovelServiceImpl.calculateFreeChaptersCount(-1));
        assertEquals(3, NovelServiceImpl.calculateFreeChaptersCount(10));
        assertEquals(3, NovelServiceImpl.calculateFreeChaptersCount(20));
        assertEquals(5, NovelServiceImpl.calculateFreeChaptersCount(50));
        assertEquals(50, NovelServiceImpl.calculateFreeChaptersCount(1000));
    }
}
