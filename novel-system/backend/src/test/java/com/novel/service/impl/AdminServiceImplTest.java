package com.novel.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.novel.common.enums.StatusEnum;
import com.novel.dto.ReviewDTO;
import com.novel.entity.*;
import com.novel.exception.BizException;
import com.novel.mapper.*;
import com.novel.security.JwtUtil;
import com.novel.service.IncomeService;
import com.novel.service.NotificationService;
import com.novel.utils.PasswordEncoder;
import com.novel.vo.DashboardStatsVO;
import com.novel.util.MybatisPlusTestHelper;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdminServiceImplTest {

    @Mock
    private UserMapper userMapper;

    @Mock
    private NovelMapper novelMapper;

    @Mock
    private ChapterMapper chapterMapper;

    @Mock
    private AuthorApplyMapper authorApplyMapper;

    @Mock
    private ReviewMapper reviewMapper;

    @Mock
    private RechargeMapper rechargeMapper;

    @Mock
    private PurchaseMapper purchaseMapper;

    @Mock
    private CommentMapper commentMapper;

    @Mock
    private FeedbackMapper feedbackMapper;

    @Mock
    private FavoriteMapper favoriteMapper;

    @Mock
    private JwtUtil jwtUtil;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private NotificationService notificationService;

    @Mock
    private IncomeService incomeService;

    @InjectMocks
    private AdminServiceImpl adminService;

    private Novel testNovel;
    private User testUser;
    private ReviewDTO approveDTO;
    private ReviewDTO rejectDTO;

    @BeforeAll
    static void initMybatisPlusCache() {
        MybatisPlusTestHelper.initCache();
    }

    @BeforeEach
    void setUp() {
        // 初始化测试小说（待审核状态）
        testNovel = new Novel();
        testNovel.setId(1L);
        testNovel.setTitle("测试小说");
        testNovel.setAuthorId(100L);
        testNovel.setStatus(StatusEnum.NOVEL_PENDING);

        // 初始化测试用户
        testUser = new User();
        testUser.setId(1L);
        testUser.setUsername("testuser");
        testUser.setRole(0);
        testUser.setStatus(1);

        // 初始化审核通过DTO
        approveDTO = new ReviewDTO();
        approveDTO.setResult(1); // 通过

        // 初始化审核驳回DTO
        rejectDTO = new ReviewDTO();
        rejectDTO.setResult(0); // 驳回
        rejectDTO.setReason("内容不符合规范");
    }

    // ==================== 测试场景 1: 数据看板统计 ====================

    @Test
    @DisplayName("获取数据看板统计 - 成功")
    void testGetDashboardStats() {
        lenient().when(userMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(100L, 10L, 5L);
        lenient().when(novelMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(50L, 20L, 10L);
        lenient().when(chapterMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(8L);
        lenient().when(authorApplyMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(3L);
        lenient().when(commentMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(2L);
        lenient().when(feedbackMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(1L);
        lenient().when(rechargeMapper.selectSumOfAmount()).thenReturn(new BigDecimal("1000"));
        lenient().when(purchaseMapper.selectSumOfAmount()).thenReturn(new BigDecimal("500"));
        lenient().when(rechargeMapper.selectTodayRechargeSum(anyString())).thenReturn(new BigDecimal("200"));

        Purchase purchase = new Purchase();
        purchase.setAmount(new BigDecimal("500"));
        purchase.setUserId(1L);
        purchase.setNovelId(1L);
        lenient().when(purchaseMapper.selectList(any(LambdaQueryWrapper.class)))
            .thenReturn(Arrays.asList(purchase));
        lenient().when(userMapper.selectBatchIds(any())).thenReturn(Collections.emptyList());
        lenient().when(novelMapper.selectBatchIds(any())).thenReturn(Collections.emptyList());

        DashboardStatsVO result = adminService.getDashboardStats();

        assertNotNull(result);
        assertNotNull(result.getTotalUsers());
        assertNotNull(result.getTotalNovels());
        assertNotNull(result.getOnlineNovels());
        assertNotNull(result.getPendingNovels());
        assertNotNull(result.getPendingChaptersCount());
        assertNotNull(result.getPendingAuthorAppliesCount());
        assertNotNull(result.getPendingCommentsCount());
        assertNotNull(result.getPendingFeedbacksCount());
        assertNotNull(result.getTotalRecharge());
        assertNotNull(result.getTotalPurchase());
    }

    // ==================== 测试场景 2: 审核小说 - 小说不存在 ====================

    @Test
    @DisplayName("审核小说 - 小说不存在")
    void testReviewNovelNotFound() {
        when(novelMapper.selectById(999L)).thenReturn(null);

        BizException exception = assertThrows(BizException.class, () -> {
            adminService.reviewNovel(999L, approveDTO);
        });

        assertEquals(com.novel.common.enums.ErrorCode.NOVEL_NOT_FOUND.getCode(), exception.getCode());
    }

    // ==================== 测试场景 3: 验证审核DTO ====================

    @Test
    @DisplayName("验证审核DTO - 通过结果")
    void testApproveDTOValidation() {
        ReviewDTO dto = new ReviewDTO();
        dto.setResult(1);
        
        assertEquals(1, dto.getResult());
        assertNull(dto.getReason()); // 通过时原因可以为空
    }

    @Test
    @DisplayName("验证审核DTO - 驳回结果")
    void testRejectDTOValidation() {
        ReviewDTO dto = new ReviewDTO();
        dto.setResult(0);
        dto.setReason("内容不符合规范");
        
        assertEquals(0, dto.getResult());
        assertEquals("内容不符合规范", dto.getReason());
    }

    // ==================== 测试场景 4: 禁用/启用用户账号 ====================

    @Test
    @DisplayName("禁用用户账号 - 成功")
    void testDisableUser() {
        when(userMapper.selectById(1L)).thenReturn(testUser);

        assertDoesNotThrow(() -> {
            adminService.updateUserStatus(1L, 0);
        });

        verify(userMapper).updateById(argThat(user -> user.getStatus() == 0));
        verify(notificationService).sendNotification(
            eq(1L),
            eq("SYSTEM"),
            eq("账号已禁用"),
            contains("已被禁用"),
            eq(1L),
            eq("USER")
        );
    }

    @Test
    @DisplayName("启用用户账号 - 成功")
    void testEnableUser() {
        User disabledUser = new User();
        disabledUser.setId(2L);
        disabledUser.setStatus(0);

        when(userMapper.selectById(2L)).thenReturn(disabledUser);

        assertDoesNotThrow(() -> {
            adminService.updateUserStatus(2L, 1);
        });

        verify(userMapper).updateById(argThat(user -> user.getStatus() == 1));
        verify(notificationService).sendNotification(
            eq(2L),
            eq("SYSTEM"),
            eq("账号已启用"),
            contains("恢复正常"),
            eq(2L),
            eq("USER")
        );
    }

    // ==================== 测试场景 5: 修改用户角色 ====================

    @Test
    @DisplayName("修改用户角色 - 成功")
    void testChangeUserRole() {
        when(userMapper.selectById(1L)).thenReturn(testUser);

        assertDoesNotThrow(() -> {
            adminService.updateUserRole(1L, "AUTHOR");
        });

        verify(userMapper).updateById(argThat(user -> user.getRole() != null && user.getRole().equals(1)));
    }

    @Test
    @DisplayName("修改用户角色 - 用户不存在")
    void testChangeUserRoleUserNotFound() {
        when(userMapper.selectById(999L)).thenReturn(null);

        BizException exception = assertThrows(BizException.class, () -> {
            adminService.updateUserRole(999L, "AUTHOR");
        });

        assertEquals(com.novel.common.enums.ErrorCode.USER_NOT_FOUND.getCode(), exception.getCode());
    }

    // ==================== 测试场景 6: 待审核数量统计 ====================

    @Test
    @DisplayName("获取待审核小说数量 - 成功")
    void testGetPendingReviewsCount() {
        when(novelMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(15L);

        Integer count = adminService.getPendingNovelsCount();

        assertNotNull(count);
        assertEquals(15, count);
    }

    @Test
    @DisplayName("获取待审核章节数量 - 成功")
    void testGetPendingChaptersCount() {
        when(chapterMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(8L);

        Integer count = adminService.getPendingChaptersCount();

        assertNotNull(count);
        assertEquals(8, count);
    }

    @Test
    @DisplayName("获取待审核评论数量 - 成功")
    void testGetPendingCommentsCount() {
        Feedback fb1 = new Feedback();
        fb1.setTargetId(1L);
        Feedback fb2 = new Feedback();
        fb2.setTargetId(2L);
        when(feedbackMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Arrays.asList(fb1, fb2));
        when(commentMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(3L);

        Integer count = adminService.getPendingCommentsCount();

        assertNotNull(count);
        assertEquals(3, count);
    }

    @Test
    @DisplayName("获取待审核作者申请数量 - 成功")
    void testGetPendingAuthorAppliesCount() {
        when(authorApplyMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(5L);

        Integer count = adminService.getPendingAuthorAppliesCount();

        assertNotNull(count);
        assertEquals(5, count);
    }

    // ==================== 补充边界测试场景 ====================

    @Test
    @DisplayName("禁用用户 - 用户不存在")
    void testDisableUserNotFound() {
        when(userMapper.selectById(999L)).thenReturn(null);

        BizException exception = assertThrows(BizException.class, () -> {
            adminService.updateUserStatus(999L, 0);
        });

        assertEquals(com.novel.common.enums.ErrorCode.USER_NOT_FOUND.getCode(), exception.getCode());
    }

    @Test
    @DisplayName("下架小说 - 小说不存在")
    void testOfflineNovelNotFound() {
        when(novelMapper.selectById(999L)).thenReturn(null);

        BizException exception = assertThrows(BizException.class, () -> {
            adminService.offlineNovel(999L);
        });

        assertEquals(com.novel.common.enums.ErrorCode.NOVEL_NOT_FOUND.getCode(), exception.getCode());
    }
}
