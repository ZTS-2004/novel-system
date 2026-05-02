package com.novel.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.novel.annotation.RequireAdmin;
import com.novel.common.PageResult;
import com.novel.common.Result;
import com.novel.common.enums.ErrorCode;
import com.novel.dto.BatchReviewDTO;
import com.novel.dto.LoginDTO;
import com.novel.dto.OfflineChapterDTO;
import com.novel.dto.ReviewAuthorApplyDTO;
import com.novel.dto.ReviewDTO;
import com.novel.dto.UpdateNovelCoverDTO;
import com.novel.entity.Notification;
import com.novel.exception.BizException;
import com.novel.service.AdminService;
import com.novel.service.NotificationService;
import com.novel.vo.AuthorApplyVO;
import com.novel.vo.BatchReviewResultVO;
import com.novel.vo.ChapterVO;
import com.novel.vo.ContentCheckResultVO;
import com.novel.vo.DashboardStatsVO;
import com.novel.vo.LoginVO;
import com.novel.vo.NovelRankVO;
import com.novel.vo.NovelPurchaseRankVO;
import com.novel.vo.NovelVO;
import com.novel.vo.PurchaseVO;
import com.novel.vo.RechargeVO;
import com.novel.vo.RechargeListVO;
import com.novel.vo.UserVO;
import com.novel.vo.AdminCommentVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 管理员控制器
 * 使用 @RequireAdmin 注解进行权限校验，替代重复的 checkAdmin(role) 调用
 */
@Tag(name = "管理员接口", description = "后台管理相关接口，需要管理员权限")
@RestController
@RequestMapping("/admin")
public class AdminController {

    private static final Logger log = LoggerFactory.getLogger(AdminController.class);

    @Autowired
    private AdminService adminService;

    @Autowired
    private NotificationService notificationService;

    /**
     * 管理员登录（不需要管理员权限）
     */
    @Operation(summary = "管理员登录", description = "管理员账号登录，返回JWT Token")
    @PostMapping("/login")
    public Result<LoginVO> adminLogin(@Valid @RequestBody LoginDTO dto) {
        return Result.success(adminService.adminLogin(dto));
    }

    /**
     * 获取仪表盘统计数据
     */
    @Operation(summary = "获取仪表盘统计", description = "获取后台管理仪表盘统计数据")
    @RequireAdmin
    @GetMapping("/stats")
    public Result<DashboardStatsVO> getDashboardStats() {
        return Result.success(adminService.getDashboardStats());
    }

    /**
     * 获取菜单未读数量
     */
    @Operation(summary = "获取菜单未读数量", description = "获取各管理模块的未读/待处理数量")
    @RequireAdmin
    @GetMapping("/menu/unread-count")
    public Result<Map<String, Integer>> getMenuUnreadCount() {
        Map<String, Integer> unreadMap = new HashMap<>();
        try {
            unreadMap.put("novelAudit", adminService.getPendingNovelsCount());
        } catch (Exception e) {
            log.error("获取待审核小说数量失败", e);
            unreadMap.put("novelAudit", 0);
        }
        try {
            unreadMap.put("chapterAudit", adminService.getPendingChaptersCount());
        } catch (Exception e) {
            log.error("获取待审核章节数量失败", e);
            unreadMap.put("chapterAudit", 0);
        }
        try {
            unreadMap.put("commentManage", adminService.getPendingCommentsCount());
        } catch (Exception e) {
            log.error("获取待处理评论数量失败", e);
            unreadMap.put("commentManage", 0);
        }
        try {
            unreadMap.put("authorApply", adminService.getPendingAuthorAppliesCount());
        } catch (Exception e) {
            log.error("获取待处理作者申请数量失败", e);
            unreadMap.put("authorApply", 0);
        }
        try {
            unreadMap.put("orderManage", adminService.getPendingOrdersCount());
        } catch (Exception e) {
            log.error("获取待处理订单数量失败", e);
            unreadMap.put("orderManage", 0);
        }
        try {
            unreadMap.put("feedbackManage", adminService.getPendingFeedbacksCount());
        } catch (Exception e) {
            log.error("获取待处理反馈数量失败", e);
            unreadMap.put("feedbackManage", 0);
        }
        return Result.success(unreadMap);
    }

    /**
     * 获取待审核小说列表
     */
    @Operation(summary = "获取待审核小说列表", description = "分页获取待审核小说列表，支持关键词搜索和排序")
    @RequireAdmin
    @GetMapping("/reviews/novels")
    public Result<PageResult<NovelVO>> getPendingNovels(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer page,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "20") Integer size,
            @Parameter(description = "搜索关键词") @RequestParam(required = false) String keyword,
            @Parameter(description = "状态筛选") @RequestParam(required = false) Integer status,
            @Parameter(description = "分类筛选") @RequestParam(required = false) String category,
            @Parameter(description = "排序字段") @RequestParam(required = false, defaultValue = "id") String sortField,
            @Parameter(description = "排序方向") @RequestParam(required = false, defaultValue = "desc") String sortOrder) {
        return Result.success(adminService.getPendingNovels(page, size, keyword, status, category, sortField, sortOrder));
    }

    /**
     * 审核小说
     */
    @Operation(summary = "审核小说", description = "通过或拒绝小说发布申请")
    @RequireAdmin
    @PostMapping("/reviews/novels/{id}")
    public Result<Void> reviewNovel(
            @Parameter(description = "小说ID") @PathVariable Long id,
            @Valid @RequestBody ReviewDTO dto,
            HttpServletRequest request) {
        Long adminId = getUserIdFromRequest(request);
        adminService.reviewNovel(id, dto, adminId);
        return Result.noContent();
    }

    /**
     * 获取待审核章节列表
     */
    @Operation(summary = "获取待审核章节列表", description = "分页获取待审核章节列表，支持排序")
    @RequireAdmin
    @GetMapping("/reviews/chapters")
    public Result<PageResult<ChapterVO>> getPendingChapters(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer page,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "20") Integer size,
            @Parameter(description = "搜索关键词") @RequestParam(required = false) String keyword,
            @Parameter(description = "状态筛选") @RequestParam(required = false) Integer status,
            @Parameter(description = "开始日期") @RequestParam(required = false) String startDate,
            @Parameter(description = "结束日期") @RequestParam(required = false) String endDate,
            @Parameter(description = "排序字段") @RequestParam(required = false, defaultValue = "id") String sortField,
            @Parameter(description = "排序方向") @RequestParam(required = false, defaultValue = "desc") String sortOrder) {
        return Result.success(adminService.getPendingChapters(page, size, keyword, status, startDate, endDate, sortField, sortOrder));
    }

    /**
     * 审核章节
     */
    @Operation(summary = "审核章节", description = "通过或拒绝章节发布申请")
    @RequireAdmin
    @PostMapping("/reviews/chapters/{id}")
    public Result<Void> reviewChapter(
            @Parameter(description = "章节ID") @PathVariable Long id,
            @Valid @RequestBody ReviewDTO dto,
            HttpServletRequest request) {
        Long adminId = getUserIdFromRequest(request);
        adminService.reviewChapter(id, dto, adminId);
        return Result.noContent();
    }

    /**
     * 获取用户列表
     */
    @Operation(summary = "获取用户列表", description = "分页获取用户列表，支持角色/状态/关键词筛选")
    @RequireAdmin
    @GetMapping("/users")
    public Result<PageResult<UserVO>> getUserList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String roleFilter,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false, defaultValue = "createdAt_desc") String sort) {
        return Result.success(adminService.getUserList(page, size, keyword, roleFilter, status, sort));
    }

    /**
     * 更新用户状态
     */
    @RequireAdmin
    @PatchMapping("/users/{id}/status")
    public Result<Void> updateUserStatus(
            @PathVariable Long id,
            @RequestBody Map<String, Integer> body) {
        Integer status = body.get("status");
        if (status == null) {
            return Result.badRequest("状态参数不能为空");
        }
        adminService.updateUserStatus(id, status);
        return Result.noContent();
    }

    /**
     * 更新用户角色
     */
    @RequireAdmin
    @PatchMapping("/users/{id}/role")
    public Result<Void> updateUserRole(
            @PathVariable Long id,
            @RequestBody Map<String, String> body) {
        adminService.updateUserRole(id, body.get("role"));
        return Result.noContent();
    }

    /**
     * 删除用户
     */
    @RequireAdmin
    @DeleteMapping("/users/{id}")
    public Result<Void> deleteUser(
            @PathVariable Long id) {
        adminService.deleteUser(id);
        return Result.noContent();
    }

    /**
     * 批量删除用户（限制最多100个）
     */
    @RequireAdmin
    @Transactional(rollbackFor = Exception.class)
    @DeleteMapping("/users")
    public Result<Void> batchDeleteUsers(
            @RequestBody @Size(max = 100, message = "批量删除数量不能超过100") List<Long> ids) {
        adminService.batchDeleteUsers(ids);
        return Result.noContent();
    }

    /**
     * 删除作者申请
     */
    @RequireAdmin
    @DeleteMapping("/author-applies/{id}")
    public Result<Void> deleteAuthorApply(
            @PathVariable Long id) {
        adminService.deleteAuthorApply(id);
        return Result.noContent();
    }

    /**
     * 批量删除作者申请
     */
    @RequireAdmin
    @Transactional(rollbackFor = Exception.class)
    @DeleteMapping("/author-applies")
    public Result<Void> batchDeleteAuthorApplies(
            @RequestBody @Size(max = 100, message = "批量删除数量不能超过100") List<Long> ids) {
        adminService.batchDeleteAuthorApplies(ids);
        return Result.noContent();
    }

    /**
     * 删除订单
     */
    @RequireAdmin
    @DeleteMapping("/orders/{id}")
    public Result<Void> deleteOrder(
            @PathVariable Long id) {
        adminService.deleteOrder(id);
        return Result.noContent();
    }

    /**
     * 批量删除订单
     */
    @RequireAdmin
    @Transactional(rollbackFor = Exception.class)
    @DeleteMapping("/orders")
    public Result<Void> batchDeleteOrders(
            @RequestBody @Size(max = 100, message = "批量删除数量不能超过100") List<Long> ids) {
        adminService.batchDeleteOrders(ids);
        return Result.noContent();
    }

    /**
     * 获取热门小说排行榜
     */
    @RequireAdmin
    @GetMapping("/novels/hot")
    public Result<List<NovelRankVO>> getHotNovels(
            @RequestParam(defaultValue = "7") Integer days) {
        return Result.success(adminService.getHotNovels(days));
    }

    /**
     * 获取小说购买排行榜
     */
    @RequireAdmin
    @GetMapping("/novels/purchase-ranking")
    public Result<List<NovelPurchaseRankVO>> getPurchaseRanking(
            @RequestParam(defaultValue = "7") Integer days) {
        return Result.success(adminService.getPurchaseRanking(days));
    }

    /**
     * 获取评论列表
     */
    @RequireAdmin
    @GetMapping("/comments")
    public Result<PageResult<AdminCommentVO>> getCommentList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false, defaultValue = "createTime") String sort,
            @RequestParam(required = false, defaultValue = "desc") String order,
            @RequestParam(required = false) Integer status) {
        return Result.success(adminService.getCommentList(page, size, keyword, sort, order, status));
    }

    /**
     * 删除评论
     */
    @RequireAdmin
    @DeleteMapping("/comments/{id}")
    public Result<Void> deleteComment(
            @PathVariable Long id) {
        adminService.deleteComment(id);
        return Result.noContent();
    }

    /**
     * 批量删除评论
     */
    @RequireAdmin
    @Transactional(rollbackFor = Exception.class)
    @DeleteMapping("/comments")
    public Result<Void> batchDeleteComments(
            @RequestBody @Size(max = 100, message = "批量删除数量不能超过100") List<Long> ids) {
        adminService.batchDeleteComments(ids);
        return Result.noContent();
    }

    /**
     * 审核评论
     */
    @RequireAdmin
    @PutMapping("/comments/{id}/review")
    public Result<Void> reviewComment(
            @PathVariable Long id,
            @RequestBody ReviewDTO dto) {
        adminService.reviewComment(id, dto, null);
        return Result.noContent();
    }

    /**
     * 获取所有小说列表
     */
    @RequireAdmin
    @GetMapping("/novels")
    public Result<PageResult<NovelVO>> getAllNovels(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String category,
            @RequestParam(required = false, defaultValue = "id") String sortField,
            @RequestParam(required = false, defaultValue = "desc") String sortOrder) {
        return Result.success(adminService.getAllNovels(page, size, keyword, status, category, sortField, sortOrder));
    }

    /**
     * 下架小说
     */
    @RequireAdmin
    @PatchMapping("/novels/{id}/offline")
    public Result<Void> offlineNovel(
            @PathVariable Long id) {
        adminService.offlineNovel(id);
        return Result.noContent();
    }

    /**
     * 上架小说
     */
    @RequireAdmin
    @PatchMapping("/novels/{id}/online")
    public Result<Void> onlineNovel(
            @PathVariable Long id) {
        adminService.onlineNovel(id);
        return Result.noContent();
    }

    /**
     * 更新小说封面
     */
    @RequireAdmin
    @PatchMapping("/novels/{id}/cover")
    public Result<Void> updateNovelCover(
            @PathVariable Long id,
            @RequestBody UpdateNovelCoverDTO dto) {
        adminService.updateNovelCover(id, dto.getCover());
        return Result.noContent();
    }

    /**
     * 删除小说
     */
    @RequireAdmin
    @DeleteMapping("/novels/{id}")
    public Result<Void> deleteNovel(
            @PathVariable Long id) {
        adminService.deleteNovel(id);
        return Result.noContent();
    }

    /**
     * 批量删除小说
     */
    @RequireAdmin
    @Transactional(rollbackFor = Exception.class)
    @DeleteMapping("/novels")
    public Result<Void> batchDeleteNovels(
            @RequestBody @Size(max = 100, message = "批量删除数量不能超过100") List<Long> ids) {
        adminService.batchDeleteNovels(ids);
        return Result.noContent();
    }

    /**
     * 获取小说章节列表（管理员）
     */
    @RequireAdmin
    @GetMapping("/novels/{novelId}/chapters")
    public Result<PageResult<ChapterVO>> getNovelChapters(
            @PathVariable Long novelId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "50") Integer size) {
        return Result.success(adminService.getNovelChapters(novelId, page, size));
    }

    /**
     * 通过作者申请
     */
    @RequireAdmin
    @PostMapping("/author-applies/{userId}/approve")
    public Result<Void> approveAuthorApply(
            @PathVariable Long userId) {
        adminService.approveAuthorApply(userId);
        return Result.noContent();
    }

    /**
     * 获取作者申请列表
     */
    @RequireAdmin
    @GetMapping("/author-applies")
    public Result<PageResult<AuthorApplyVO>> getAuthorApplies(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false, defaultValue = "id") String sortField,
            @RequestParam(required = false, defaultValue = "desc") String sortOrder) {
        return Result.success(adminService.getAuthorApplies(page, size, status, keyword, sortField, sortOrder));
    }

    /**
     * 审核作者申请
     */
    @RequireAdmin
    @PostMapping("/author-applies/{id}/review")
    public Result<String> reviewAuthorApply(
            @RequestAttribute("userId") Long adminId,
            @PathVariable Long id,
            @Valid @RequestBody ReviewAuthorApplyDTO dto) {
        log.info("[管理员操作] 审核作者申请 - applyId:{}, adminId:{}, approved:{}", id, adminId, dto.getApproved());
        String newToken = adminService.reviewAuthorApply(id, dto.getApproved(), dto.getRejectReason(), adminId);
        log.info("[管理员操作] 审核作者申请完成 - applyId:{}, approved:{}", id, dto.getApproved());
        return Result.success("审核完成", newToken);
    }

    /**
     * 获取充值订单列表
     */
    @RequireAdmin
    @GetMapping("/recharges")
    public Result<RechargeListVO> getRechargeList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String sortBy,
            @RequestParam(required = false) String sortOrder) {
        log.info("[管理员操作] 查询充值订单列表 - page:{}, size:{}, username:{}, status:{}, sortBy:{}, sortOrder:{}",
                page, size, username, status, sortBy, sortOrder);
        Integer statusCode = convertRechargeStatusStringToInt(status);
        return Result.success(adminService.getRechargeList(page, size, username, statusCode, sortBy, sortOrder));
    }

    /**
     * 获取购买订单列表
     */
    @RequireAdmin
    @GetMapping("/purchases")
    public Result<PageResult<PurchaseVO>> getPurchaseList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String novelTitle) {
        return Result.success(adminService.getPurchaseList(page, size, username, novelTitle));
    }

    /**
     * 获取提现列表
     */
    @RequireAdmin
    @GetMapping("/withdrawals")
    public Result<Page<com.novel.entity.Withdrawal>> getWithdrawalList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size) {
        return Result.success(adminService.getPendingWithdrawals(page, size));
    }

    /**
     * 审核提现
     */
    @RequireAdmin
    @PatchMapping("/withdrawals/{id}")
    public Result<Void> approveWithdrawal(
            @PathVariable Long id,
            @RequestBody Map<String, Object> body) {
        Boolean approved = body.get("approved") != null ? (Boolean) body.get("approved") : false;
        String reason = body.get("reason") != null ? (String) body.get("reason") : null;
        adminService.approveWithdrawal(id, approved, reason);
        return Result.noContent();
    }

    /**
     * 退款购买订单
     */
    @RequireAdmin
    @PostMapping("/purchases/{id}/refund")
    public Result<Void> refundPurchase(
            @RequestAttribute("userId") Long adminId,
            @PathVariable Long id,
            @RequestBody Map<String, String> body) {
        String reason = body.get("reason");
        if (reason == null || reason.trim().isEmpty()) {
            return Result.badRequest("退款原因不能为空");
        }
        adminService.refundPurchase(id, reason, adminId);
        return Result.noContent();
    }

    /**
     * 退款充值订单
     */
    @RequireAdmin
    @PostMapping("/recharges/{id}/refund")
    public Result<Void> refundRecharge(
            @RequestAttribute("userId") Long adminId,
            @PathVariable Long id,
            @RequestParam String reason) {
        adminService.refundRecharge(id, reason, adminId);
        return Result.noContent();
    }

    /**
     * 取消充值订单
     */
    @RequireAdmin
    @PostMapping("/recharges/{id}/cancel")
    public Result<Void> cancelRecharge(
            @RequestAttribute("userId") Long adminId,
            @PathVariable Long id) {
        adminService.cancelRecharge(id, adminId);
        return Result.noContent();
    }

    /**
     * 搜索购买订单
     */
    @RequireAdmin
    @GetMapping("/purchases/search")
    public Result<PageResult<PurchaseVO>> searchPurchases(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size,
            @RequestParam(required = false) String orderNo,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String novelTitle,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String minAmount,
            @RequestParam(required = false) String maxAmount,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(required = false) Integer status) {
        return Result.success(adminService.searchPurchases(page, size, orderNo, username, novelTitle, keyword, minAmount, maxAmount, startDate, endDate, status));
    }

    /**
     * 获取所有通知列表
     */
    @RequireAdmin
    @GetMapping("/notifications")
    public Result<Page<Notification>> getAllNotifications(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) Integer isRead) {
        return Result.success(notificationService.getAllNotifications(page, size, keyword, type, isRead));
    }

    /**
     * 批量删除通知
     */
    @RequireAdmin
    @Transactional(rollbackFor = Exception.class)
    @DeleteMapping("/notifications")
    public Result<Void> deleteNotifications(
            @RequestBody @Size(max = 100, message = "批量删除数量不能超过100") List<Long> ids) {
        notificationService.deleteNotifications(ids);
        return Result.noContent();
    }

    /**
     * 标记通知为已读
     */
    @RequireAdmin
    @PatchMapping("/notifications/{id}/read")
    public Result<Void> markNotificationAsRead(
            @PathVariable Long id) {
        notificationService.markAsReadForAdmin(id);
        return Result.noContent();
    }

    /**
     * 批量审核
     */
    @RequireAdmin
    @Transactional(rollbackFor = Exception.class)
    @PostMapping("/reviews/batch")
    public Result<BatchReviewResultVO> batchReview(
            @Valid @RequestBody BatchReviewDTO dto,
            HttpServletRequest request) {
        Long adminId = getUserIdFromRequest(request);
        return Result.success(adminService.batchReview(dto, adminId));
    }

    /**
     * 获取内容检查结果
     */
    @RequireAdmin
    @GetMapping("/content-check/{id}")
    public Result<ContentCheckResultVO> getContentCheckResult(
            @PathVariable Long id) {
        // TODO: 实现内容检查结果获取逻辑
        return Result.success(null);
    }

    /**
     * 下架章节
     */
    @RequireAdmin
    @PostMapping("/chapters/{id}/offline")
    public Result<Void> offlineChapter(
            @PathVariable Long id,
            @Valid @RequestBody OfflineChapterDTO dto,
            HttpServletRequest request) {
        Long adminId = getUserIdFromRequest(request);
        adminService.offlineChapter(id, dto.getReason(), adminId);
        return Result.noContent();
    }

    /**
     * 从请求中获取用户ID
     */
    private Long getUserIdFromRequest(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            throw new BizException(ErrorCode.UNAUTHORIZED);
        }
        return userId;
    }

    /**
     * 充值状态字符串转整数
     */
    private Integer convertRechargeStatusStringToInt(String status) {
        if (status == null || status.isEmpty()) {
            return null;
        }
        switch (status.toUpperCase()) {
            case "PENDING":
                return 0;
            case "PAID":
                return 1;
            case "FAILED":
                return 2;
            case "REFUNDED":
                return 3;
            default:
                return null;
        }
    }

    /**
     * 财务趋势统计
     */
    @RequireAdmin
    @GetMapping("/stats/trend")
    public Result<Map<String, Object>> getFinancialTrend(
            @RequestParam(defaultValue = "6") Integer months) {
        return Result.success(adminService.getFinancialTrend(months));
    }

    /**
     * 支付方式分布统计
     */
    @RequireAdmin
    @GetMapping("/stats/payment-distribution")
    public Result<Map<String, Object>> getPaymentDistribution() {
        return Result.success(adminService.getPaymentDistribution());
    }

    /**
     * 财务数据对比统计
     */
    @RequireAdmin
    @GetMapping("/stats/comparison")
    public Result<Map<String, Object>> getFinancialComparison() {
        return Result.success(adminService.getFinancialComparison());
    }

    /**
     * 全量重排指定表的ID，修复历史删除造成的ID断层
     * @param tableName 表名（novel/chapter/user/comment/purchase/news/feedback/aiconfig/authorapply）
     */
    @RequireAdmin
    @PostMapping("/reorganize-ids")
    @Operation(summary = "全量ID重排", description = "修复历史删除造成的ID断层，使ID从1开始连续排列")
    public Result<String> reorganizeAllIds(
            @Parameter(description = "表名：novel/chapter/user/comment/purchase/news/feedback/aiconfig/authorapply")
            @RequestParam String tableName) {
        String result = adminService.reorganizeAllIds(tableName);
        return Result.success(result);
    }
}
