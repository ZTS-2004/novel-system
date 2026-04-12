package com.novel.service.impl;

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
import com.novel.vo.NovelDetailVO;
import com.novel.vo.NovelVO;
import com.novel.vo.ShelveCheckResultVO;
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
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class NovelServiceImplTest {

    @Mock
    private NovelMapper novelMapper;

    @Mock
    private ChapterMapper chapterMapper;

    @Mock
    private UserMapper userMapper;

    @Mock
    private PurchaseMapper purchaseMapper;

    @InjectMocks
    private NovelServiceImpl novelService;

    private Novel testNovel;
    private User testAuthor;
    private User adminUser;
    private Chapter testChapter1;
    private Chapter testChapter2;
    private static final Long TEST_NOVEL_ID = 1L;
    private static final Long TEST_AUTHOR_ID = 10L;

    @BeforeAll
    static void initMybatisPlusCache() {
        MybatisPlusTestHelper.initCache();
    }

    @BeforeEach
    void setUp() {
        testNovel = new Novel();
        testNovel.setId(TEST_NOVEL_ID);
        testNovel.setTitle("斗破苍穹");
        testNovel.setCover("cover.jpg");
        testNovel.setCategory("玄幻");
        testNovel.setIntro("这是一个玄幻故事");
        testNovel.setAuthorId(TEST_AUTHOR_ID);
        testNovel.setAuthorName("天蚕土豆");
        testNovel.setPrice(new BigDecimal("100"));
        testNovel.setStatus(StatusEnum.NOVEL_ONLINE);
        testNovel.setWordCount(100000);
        testNovel.setReadCount(5000);

        testAuthor = new User();
        testAuthor.setId(TEST_AUTHOR_ID);
        testAuthor.setUsername("author_user");
        testAuthor.setAvatar("author_avatar.jpg");

        adminUser = new User();
        adminUser.setId(99L);
        adminUser.setUsername("admin");
        adminUser.setRole(Constants.ROLE_CODE_ADMIN);

        testChapter1 = new Chapter();
        testChapter1.setId(101L);
        testChapter1.setNovelId(TEST_NOVEL_ID);
        testChapter1.setTitle("第一章 陨落的天才");
        testChapter1.setChapterOrder(1);
        testChapter1.setWordCount(3000);
        testChapter1.setStatus(StatusEnum.CHAPTER_APPROVED);

        testChapter2 = new Chapter();
        testChapter2.setId(102L);
        testChapter2.setNovelId(TEST_NOVEL_ID);
        testChapter2.setTitle("第二章 退婚风波");
        testChapter2.setChapterOrder(2);
        testChapter2.setWordCount(3500);
        testChapter2.setStatus(StatusEnum.CHAPTER_APPROVED);
    }

    @Test
    @DisplayName("获取小说列表 - 成功")
    void testGetNovelListSuccess() {
        Page<Novel> pageResult = new Page<>(1, 20);
        pageResult.setRecords(Arrays.asList(testNovel));
        pageResult.setTotal(1);

        when(novelMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class))).thenReturn(pageResult);
        when(userMapper.selectById(anyLong())).thenReturn(testAuthor);

        PageResult<NovelVO> result = novelService.getNovelList(1, 20, null, null);

        assertNotNull(result);
        assertEquals(1, result.getRecords().size());
        assertEquals("斗破苍穹", result.getRecords().get(0).getTitle());
    }

    @Test
    @DisplayName("获取小说列表 - 按分类筛选")
    void testGetNovelListByCategory() {
        Page<Novel> pageResult = new Page<>(1, 20);
        pageResult.setRecords(Arrays.asList(testNovel));
        pageResult.setTotal(1);

        when(novelMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class))).thenReturn(pageResult);
        when(userMapper.selectById(anyLong())).thenReturn(testAuthor);

        PageResult<NovelVO> result = novelService.getNovelList(1, 20, "玄幻", null);

        assertNotNull(result);
        assertEquals(1, result.getRecords().size());
    }

    @Test
    @DisplayName("根据ID获取小说 - 成功")
    void testGetNovelByIdSuccess() {
        when(novelMapper.selectById(TEST_NOVEL_ID)).thenReturn(testNovel);
        when(userMapper.selectById(TEST_AUTHOR_ID)).thenReturn(testAuthor);

        NovelVO result = novelService.getNovelById(TEST_NOVEL_ID);

        assertNotNull(result);
        assertEquals(TEST_NOVEL_ID, result.getId());
        assertEquals("斗破苍穹", result.getTitle());
    }

    @Test
    @DisplayName("根据ID获取小说 - 小说不存在")
    void testGetNovelByIdNotFound() {
        when(novelMapper.selectById(999L)).thenReturn(null);

        BizException exception = assertThrows(BizException.class, () -> novelService.getNovelById(999L));
        assertEquals(ErrorCode.NOVEL_NOT_FOUND.getCode(), exception.getCode());
    }

    @Test
    @DisplayName("获取小说详情 - 成功（普通用户）")
    void testGetNovelDetailSuccessForNormalUser() {
        Long userId = 5L;

        when(novelMapper.selectById(TEST_NOVEL_ID)).thenReturn(testNovel);
        when(userMapper.selectById(userId)).thenReturn(new User());
        when(userMapper.selectById(TEST_AUTHOR_ID)).thenReturn(testAuthor);
        when(chapterMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Arrays.asList(testChapter1, testChapter2));
        when(purchaseMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(0L);

        NovelDetailVO result = novelService.getNovelDetail(TEST_NOVEL_ID, userId);

        assertNotNull(result);
        assertEquals(TEST_NOVEL_ID, result.getId());
        assertEquals("斗破苍穹", result.getTitle());
        assertFalse(result.getIsPurchased());
        assertNotNull(result.getChapters());
        assertEquals(2, result.getChapters().size());
    }

    @Test
    @DisplayName("获取小说详情 - 管理员可查看所有状态")
    void testGetNovelDetailForAdmin() {
        Long adminUserId = 99L;
        testNovel.setStatus(StatusEnum.NOVEL_PENDING);

        when(novelMapper.selectById(TEST_NOVEL_ID)).thenReturn(testNovel);
        when(userMapper.selectById(adminUserId)).thenReturn(adminUser);
        when(userMapper.selectById(TEST_AUTHOR_ID)).thenReturn(testAuthor);
        when(chapterMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Collections.emptyList());

        NovelDetailVO result = novelService.getNovelDetail(TEST_NOVEL_ID, adminUserId);

        assertNotNull(result);
        assertEquals(TEST_NOVEL_ID, result.getId());
    }

    @Test
    @DisplayName("获取小说详情 - 小说已下架（普通用户）")
    void testGetNovelDetailOffline() {
        Long userId = 5L;
        testNovel.setStatus(StatusEnum.NOVEL_DOWN);

        when(novelMapper.selectById(TEST_NOVEL_ID)).thenReturn(testNovel);
        when(userMapper.selectById(userId)).thenReturn(new User());

        BizException exception = assertThrows(BizException.class, () -> novelService.getNovelDetail(TEST_NOVEL_ID, userId));
        assertEquals(ErrorCode.NOVEL_OFFLINE.getCode(), exception.getCode());
    }

    @Test
    @DisplayName("获取小说详情 - 小说不存在")
    void testGetNovelDetailNotFound() {
        when(novelMapper.selectById(999L)).thenReturn(null);

        BizException exception = assertThrows(BizException.class, () -> novelService.getNovelDetail(999L, null));
        assertEquals(ErrorCode.NOVEL_NOT_FOUND.getCode(), exception.getCode());
    }

    @Test
    @DisplayName("检查上架条件 - 可以上架")
    void testCheckShelveCanShelve() {
        when(novelMapper.selectById(TEST_NOVEL_ID)).thenReturn(testNovel);
        when(chapterMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Arrays.asList(testChapter1, testChapter2));

        ShelveCheckResultVO result = novelService.checkShelve(TEST_NOVEL_ID);

        assertNotNull(result);
        assertTrue(result.getCanShelve());
        assertTrue(result.getReason().contains("可以上架"));
        assertEquals(2, result.getApprovedChapterCount());
    }

    @Test
    @DisplayName("检查上架条件 - 小说待审核")
    void testCheckShelvePendingReview() {
        testNovel.setStatus(StatusEnum.NOVEL_PENDING);

        when(novelMapper.selectById(TEST_NOVEL_ID)).thenReturn(testNovel);
        when(chapterMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Arrays.asList(testChapter1));

        ShelveCheckResultVO result = novelService.checkShelve(TEST_NOVEL_ID);

        assertNotNull(result);
        assertFalse(result.getCanShelve());
        assertTrue(result.getReason().contains("待审核"));
    }

    @Test
    @DisplayName("检查上架条件 - 无章节内容")
    void testCheckShelveNoChapters() {
        when(novelMapper.selectById(TEST_NOVEL_ID)).thenReturn(testNovel);
        when(chapterMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Collections.emptyList());

        ShelveCheckResultVO result = novelService.checkShelve(TEST_NOVEL_ID);

        assertNotNull(result);
        assertFalse(result.getCanShelve());
        assertTrue(result.getReason().contains("暂无章节"));
    }

    @Test
    @DisplayName("检查上架条件 - 无已审核章节")
    void testCheckShelveNoApprovedChapters() {
        Chapter pendingChapter = new Chapter();
        pendingChapter.setId(201L);
        pendingChapter.setNovelId(TEST_NOVEL_ID);
        pendingChapter.setStatus(StatusEnum.CHAPTER_PENDING);

        when(novelMapper.selectById(TEST_NOVEL_ID)).thenReturn(testNovel);
        when(chapterMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Arrays.asList(pendingChapter));

        ShelveCheckResultVO result = novelService.checkShelve(TEST_NOVEL_ID);

        assertNotNull(result);
        assertFalse(result.getCanShelve());
        assertTrue(result.getReason().contains("暂无已审核通过"));
    }

    @Test
    @DisplayName("检查上架条件 - 小说不存在")
    void testCheckShelveNotFound() {
        when(novelMapper.selectById(999L)).thenReturn(null);

        BizException exception = assertThrows(BizException.class, () -> novelService.checkShelve(999L));
        assertEquals(ErrorCode.NOVEL_NOT_FOUND.getCode(), exception.getCode());
    }
}
