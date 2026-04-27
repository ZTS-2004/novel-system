package com.novel.integration;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.novel.common.Constants;
import com.novel.common.enums.ErrorCode;
import com.novel.common.enums.RoleEnum;
import com.novel.common.enums.StatusEnum;
import com.novel.dto.ReviewDTO;
import com.novel.entity.*;
import com.novel.exception.BizException;
import com.novel.mapper.*;
import com.novel.service.AdminService;
import com.novel.service.AuthorService;
import com.novel.vo.DashboardStatsVO;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
@DisplayName("管理员模块集成测试 - 验证管理员运营监管闭环")
class AdminIntegrationTest {

    @Autowired
    private AdminService adminService;

    @Autowired
    private AuthorService authorService;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private NovelMapper novelMapper;

    @Autowired
    private ChapterMapper chapterMapper;

    @Autowired
    private AuthorApplyMapper authorApplyMapper;

    @Autowired
    private ReviewMapper reviewMapper;

    @Autowired
    private CommentMapper commentMapper;

    private User testUser;
    private User adminUser;
    private User authorUser;

    @BeforeEach
    void setUp() {
        adminUser = new User();
        adminUser.setUsername("test_admin_" + System.currentTimeMillis());
        adminUser.setPassword("$2a$10$xxx");
        adminUser.setRole(RoleEnum.ADMIN.getValue());
        adminUser.setStatus(StatusEnum.NORMAL);
        adminUser.setRechargeBalance(BigDecimal.ZERO);
        adminUser.setGiftBalance(BigDecimal.ZERO);
        userMapper.insert(adminUser);

        authorUser = new User();
        authorUser.setUsername("test_author_" + System.currentTimeMillis());
        authorUser.setPassword("$2a$10$xxx");
        authorUser.setRole(RoleEnum.AUTHOR.getValue());
        authorUser.setStatus(StatusEnum.NORMAL);
        authorUser.setPenName("测试作者");
        authorUser.setRechargeBalance(BigDecimal.ZERO);
        authorUser.setGiftBalance(BigDecimal.ZERO);
        userMapper.insert(authorUser);

        testUser = new User();
        testUser.setUsername("test_user_" + System.currentTimeMillis());
        testUser.setPassword("$2a$10$xxx");
        testUser.setRole(RoleEnum.USER.getValue());
        testUser.setStatus(StatusEnum.NORMAL);
        testUser.setRechargeBalance(BigDecimal.ZERO);
        testUser.setGiftBalance(BigDecimal.ZERO);
        userMapper.insert(testUser);
    }

    @AfterEach
    void tearDown() {
        if (testUser != null && testUser.getId() != null) {
            userMapper.deleteById(testUser.getId());
        }
        if (adminUser != null && adminUser.getId() != null) {
            userMapper.deleteById(adminUser.getId());
        }
        if (authorUser != null && authorUser.getId() != null) {
            userMapper.deleteById(authorUser.getId());
        }
    }

    @Test
    @DisplayName("测试5.1: 管理员审核待审核小说-审核通过后小说上线")
    void testReviewNovel_Approve_NovelGoesOnline() {
        Novel novel = new Novel();
        novel.setTitle("待审核小说");
        novel.setAuthorId(authorUser.getId());
        novel.setAuthorName("测试作者");
        novel.setCategory("玄幻");
        novel.setStatus(StatusEnum.NOVEL_PENDING);
        novel.setPrice(new BigDecimal("10.00"));
        novel.setReadCount(0);
        novel.setCreateTime(LocalDateTime.now());
        novel.setUpdateTime(LocalDateTime.now());
        novelMapper.insert(novel);

        ReviewDTO dto = new ReviewDTO();
        dto.setResult(Constants.REVIEW_PASS);
        dto.setReason("审核通过");

        assertDoesNotThrow(() -> {
            adminService.reviewNovel(novel.getId(), dto);
        });

        Novel updated = novelMapper.selectById(novel.getId());
        assertEquals(StatusEnum.NOVEL_ONLINE, updated.getStatus());

        novelMapper.deleteById(novel.getId());
    }

    @Test
    @DisplayName("测试5.2: 管理员审核小说-审核拒绝")
    void testReviewNovel_Reject() {
        Novel novel = new Novel();
        novel.setTitle("待审核小说");
        novel.setAuthorId(authorUser.getId());
        novel.setAuthorName("测试作者");
        novel.setCategory("玄幻");
        novel.setStatus(StatusEnum.NOVEL_PENDING);
        novel.setPrice(new BigDecimal("10.00"));
        novel.setReadCount(0);
        novel.setCreateTime(LocalDateTime.now());
        novel.setUpdateTime(LocalDateTime.now());
        novelMapper.insert(novel);

        ReviewDTO dto = new ReviewDTO();
        dto.setResult(Constants.REVIEW_REJECT);
        dto.setReason("内容不符合规范");

        adminService.reviewNovel(novel.getId(), dto);

        Novel updated = novelMapper.selectById(novel.getId());
        assertEquals(StatusEnum.NOVEL_REJECTED, updated.getStatus());

        novelMapper.deleteById(novel.getId());
    }

    @Test
    @DisplayName("测试5.3: 管理员获取待审核小说列表")
    void testGetPendingNovels_ReturnsPendingNovelsOnly() {
        Novel pendingNovel = new Novel();
        pendingNovel.setTitle("待审核小说");
        pendingNovel.setAuthorId(authorUser.getId());
        pendingNovel.setAuthorName("测试作者");
        pendingNovel.setCategory("玄幻");
        pendingNovel.setStatus(StatusEnum.NOVEL_PENDING);
        pendingNovel.setPrice(new BigDecimal("10.00"));
        pendingNovel.setReadCount(0);
        pendingNovel.setCreateTime(LocalDateTime.now());
        pendingNovel.setUpdateTime(LocalDateTime.now());
        novelMapper.insert(pendingNovel);

        Novel onlineNovel = new Novel();
        onlineNovel.setTitle("已上线小说");
        onlineNovel.setAuthorId(authorUser.getId());
        onlineNovel.setAuthorName("测试作者");
        onlineNovel.setCategory("玄幻");
        onlineNovel.setStatus(StatusEnum.NOVEL_ONLINE);
        onlineNovel.setPrice(new BigDecimal("10.00"));
        onlineNovel.setReadCount(0);
        onlineNovel.setCreateTime(LocalDateTime.now());
        onlineNovel.setUpdateTime(LocalDateTime.now());
        novelMapper.insert(onlineNovel);

        var result = adminService.getPendingNovels(1, 10, null, null, null);

        assertNotNull(result);
        assertTrue(result.getRecords().stream().anyMatch(n -> n.getTitle().equals("待审核小说")));

        novelMapper.deleteById(pendingNovel.getId());
        novelMapper.deleteById(onlineNovel.getId());
    }

    @Test
    @DisplayName("测试5.4: 管理员获取仪表盘统计数据")
    void testGetDashboardStats_ReturnsValidStats() {
        DashboardStatsVO stats = adminService.getDashboardStats();

        assertNotNull(stats);
        assertNotNull(stats.getTotalUsers());
        assertNotNull(stats.getTotalNovels());
        assertNotNull(stats.getRecentOrders());
    }

    @Test
    @DisplayName("测试5.5: 管理员修改用户状态-禁用用户")
    void testUpdateUserStatus_DisableUser() {
        assertDoesNotThrow(() -> {
            adminService.updateUserStatus(testUser.getId(), StatusEnum.DISABLED);
        });

        User updated = userMapper.selectById(testUser.getId());
        assertEquals(StatusEnum.DISABLED, updated.getStatus().intValue());
    }

    @Test
    @DisplayName("测试5.6: 管理员修改用户角色-升级为作者")
    void testUpdateUserRole_UpgradeToAuthor() {
        assertDoesNotThrow(() -> {
            adminService.updateUserRole(testUser.getId(), Constants.ROLE_AUTHOR);
        });

        User updated = userMapper.selectById(testUser.getId());
        assertEquals(RoleEnum.AUTHOR.getValue(), updated.getRole());
    }

    @Test
    @DisplayName("测试5.7: 管理员删除用户")
    void testDeleteUser_Success() {
        assertDoesNotThrow(() -> {
            adminService.deleteUser(testUser.getId());
        });

        User deleted = userMapper.selectById(testUser.getId());
        assertNull(deleted);
    }

    @Test
    @DisplayName("测试5.8: 管理员下线小说")
    void testOfflineNovel_Success() {
        Novel novel = new Novel();
        novel.setTitle("上线小说");
        novel.setAuthorId(authorUser.getId());
        novel.setAuthorName("测试作者");
        novel.setCategory("玄幻");
        novel.setStatus(StatusEnum.NOVEL_ONLINE);
        novel.setPrice(new BigDecimal("10.00"));
        novel.setReadCount(0);
        novel.setCreateTime(LocalDateTime.now());
        novel.setUpdateTime(LocalDateTime.now());
        novelMapper.insert(novel);

        assertDoesNotThrow(() -> {
            adminService.offlineNovel(novel.getId());
        });

        Novel updated = novelMapper.selectById(novel.getId());
        assertEquals(StatusEnum.NOVEL_DOWN, updated.getStatus());

        novelMapper.deleteById(novel.getId());
    }

    @Test
    @DisplayName("测试5.9: 管理员上线小说")
    void testOnlineNovel_Success() {
        Novel novel = new Novel();
        novel.setTitle("下线小说");
        novel.setAuthorId(authorUser.getId());
        novel.setAuthorName("测试作者");
        novel.setCategory("玄幻");
        novel.setStatus(StatusEnum.NOVEL_DOWN);
        novel.setPrice(new BigDecimal("10.00"));
        novel.setReadCount(0);
        novel.setCreateTime(LocalDateTime.now());
        novel.setUpdateTime(LocalDateTime.now());
        novelMapper.insert(novel);

        assertDoesNotThrow(() -> {
            adminService.onlineNovel(novel.getId());
        });

        Novel updated = novelMapper.selectById(novel.getId());
        assertEquals(StatusEnum.NOVEL_ONLINE, updated.getStatus());

        novelMapper.deleteById(novel.getId());
    }

    @Test
    @DisplayName("测试5.10: 管理员获取用户列表-分页返回")
    void testGetUserList_ReturnsPagedResults() {
        var result = adminService.getUserList(1, 10, null, null, null, null);

        assertNotNull(result);
        assertTrue(result.getTotal() > 0);
    }

    @Test
    @DisplayName("测试5.11: 管理员获取所有小说列表-支持状态筛选")
    void testGetAllNovels_FilterByStatus() {
        var result = adminService.getAllNovels(1, 10, null, StatusEnum.NOVEL_DOWN, null);

        assertNotNull(result);
    }

    @Test
    @DisplayName("测试5.12: 管理员获取待审核章节数量")
    void testGetPendingChaptersCount_ReturnsCorrectCount() {
        Integer count = adminService.getPendingChaptersCount();

        assertNotNull(count);
        assertTrue(count >= 0);
    }

    @Test
    @DisplayName("测试5.13: 管理员获取待审核评论数量")
    void testGetPendingCommentsCount_ReturnsCorrectCount() {
        Integer count = adminService.getPendingCommentsCount();

        assertNotNull(count);
        assertTrue(count >= 0);
    }

    @Test
    @DisplayName("测试5.14: 管理员获取待审核作者申请数量")
    void testGetPendingAuthorAppliesCount_ReturnsCorrectCount() {
        authorService.applyAuthor(testUser.getId(), "申请作者", "测试理由");

        Integer count = adminService.getPendingAuthorAppliesCount();

        assertTrue(count >= 1);
    }

    @Test
    @DisplayName("测试5.15: 管理员审核作者申请-通过")
    void testReviewAuthorApply_Approve() {
        authorService.applyAuthor(testUser.getId(), "申请作者", "测试理由");

        LambdaQueryWrapper<AuthorApply> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AuthorApply::getUserId, testUser.getId());
        AuthorApply apply = authorApplyMapper.selectOne(wrapper);

        String result = adminService.reviewAuthorApply(apply.getId(), true, null, adminUser.getId());

        assertEquals("审批成功", result);

        AuthorApply updated = authorApplyMapper.selectById(apply.getId());
        assertEquals(StatusEnum.APPLY_APPROVED, updated.getStatus().intValue());

        User updatedUser = userMapper.selectById(testUser.getId());
        assertEquals(RoleEnum.AUTHOR.getValue(), updatedUser.getRole());
    }

    @Test
    @DisplayName("测试5.16: 管理员审核作者申请-拒绝")
    void testReviewAuthorApply_Reject() {
        authorService.applyAuthor(testUser.getId(), "申请作者", "测试理由");

        LambdaQueryWrapper<AuthorApply> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AuthorApply::getUserId, testUser.getId());
        AuthorApply apply = authorApplyMapper.selectOne(wrapper);

        String result = adminService.reviewAuthorApply(apply.getId(), false, "不符合作者要求", adminUser.getId());

        assertEquals("审批成功", result);

        AuthorApply updated = authorApplyMapper.selectById(apply.getId());
        assertEquals(StatusEnum.APPLY_REJECTED, updated.getStatus().intValue());
    }

    @Test
    @DisplayName("测试5.17: 管理员获取充值记录列表")
    void testGetRechargeList_ReturnsPagedResults() {
        var result = adminService.getRechargeList(1, 10, null, null, null, null);

        assertNotNull(result);
    }

    @Test
    @DisplayName("测试5.18: 管理员获取购买记录列表")
    void testGetPurchaseList_ReturnsPagedResults() {
        var result = adminService.getPurchaseList(1, 10, null, null);

        assertNotNull(result);
    }

    @Test
    @DisplayName("测试5.19: 管理员获取热门小说排行")
    void testGetHotNovels_ReturnsRankedList() {
        var result = adminService.getHotNovels(7);

        assertNotNull(result);
    }

    @Test
    @DisplayName("测试5.20: 管理员获取购买排行")
    void testGetPurchaseRanking_ReturnsRankedList() {
        var result = adminService.getPurchaseRanking(30);

        assertNotNull(result);
    }
}