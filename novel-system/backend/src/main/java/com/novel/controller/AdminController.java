package com.novel.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.novel.common.PageResult;
import com.novel.common.Result;
import com.novel.common.enums.ErrorCode;
import com.novel.common.enums.RoleEnum;
import com.novel.dto.BatchReviewDTO;
import com.novel.dto.LoginDTO;
import com.novel.dto.OfflineChapterDTO;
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
import com.novel.vo.UserVO;
import com.novel.vo.AdminCommentVO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin")
public class AdminController {

    private static final Logger log = LoggerFactory.getLogger(AdminController.class);

    @Autowired
    private AdminService adminService;

    @Autowired
    private NotificationService notificationService;

    @PostMapping("/login")
    public Result<LoginVO> adminLogin(@Valid @RequestBody LoginDTO dto) {
        return Result.success(adminService.adminLogin(dto));
    }

    @GetMapping("/stats")
    public Result<DashboardStatsVO> getDashboardStats(@RequestAttribute("role") String role) {
        checkAdmin(role);
        return Result.success(adminService.getDashboardStats());
    }

    @GetMapping("/menu/unread-count")
    public Result<Map<String, Integer>> getMenuUnreadCount(@RequestAttribute("role") String role) {
        checkAdmin(role);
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

    @GetMapping("/reviews/novels")
    public Result<PageResult<NovelVO>> getPendingNovels(
            @RequestAttribute("role") String role,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String category) {
        checkAdmin(role);
        return Result.success(adminService.getPendingNovels(page, size, keyword, status, category));
    }

    @PostMapping("/reviews/novels/{id}")
    public Result<Void> reviewNovel(
            @RequestAttribute("role") String role,
            @PathVariable Long id,
            @Valid @RequestBody ReviewDTO dto) {
        checkAdmin(role);
        adminService.reviewNovel(id, dto);
        return Result.noContent();
    }

    @GetMapping("/reviews/chapters")
    public Result<PageResult<ChapterVO>> getPendingChapters(
            @RequestAttribute("role") String role,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status) {
        checkAdmin(role);
        return Result.success(adminService.getPendingChapters(page, size, keyword, status));
    }

    @PostMapping("/reviews/chapters/{id}")
    public Result<Void> reviewChapter(
            @RequestAttribute("role") String role,
            @PathVariable Long id,
            @Valid @RequestBody ReviewDTO dto) {
        checkAdmin(role);
        adminService.reviewChapter(id, dto);
        return Result.noContent();
    }

    @GetMapping("/users")
    public Result<PageResult<UserVO>> getUserList(
            @RequestAttribute("role") String role,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String roleFilter,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false, defaultValue = "createdAt_desc") String sort) {
        checkAdmin(role);
        return Result.success(adminService.getUserList(page, size, keyword, roleFilter, status, sort));
    }

    @PatchMapping("/users/{id}/status")
    public Result<Void> updateUserStatus(
            @RequestAttribute("role") String role,
            @PathVariable Long id,
            @RequestBody java.util.Map<String, Integer> body) {
        checkAdmin(role);
        Integer status = body.get("status");
        if (status == null) {
            return com.novel.common.Result.badRequest("状态参数不能为空");
        }
        adminService.updateUserStatus(id, status);
        return Result.noContent();
    }

    @PatchMapping("/users/{id}/role")
    public Result<Void> updateUserRole(
            @RequestAttribute("role") String role,
            @PathVariable Long id,
            @RequestBody Map<String, String> body) {
        checkAdmin(role);
        adminService.updateUserRole(id, body.get("role"));
        return Result.noContent();
    }

    @DeleteMapping("/users/{id}")
    public Result<Void> deleteUser(
            @RequestAttribute("role") String role,
            @PathVariable Long id) {
        checkAdmin(role);
        adminService.deleteUser(id);
        return Result.noContent();
    }

    @DeleteMapping("/users")
    public Result<Void> batchDeleteUsers(
            @RequestAttribute("role") String role,
            @RequestBody List<Long> ids) {
        checkAdmin(role);
        adminService.batchDeleteUsers(ids);
        return Result.noContent();
    }

    @DeleteMapping("/author-applies/{id}")
    public Result<Void> deleteAuthorApply(
            @RequestAttribute("role") String role,
            @PathVariable Long id) {
        checkAdmin(role);
        adminService.deleteAuthorApply(id);
        return Result.noContent();
    }

    @DeleteMapping("/author-applies")
    public Result<Void> batchDeleteAuthorApplies(
            @RequestAttribute("role") String role,
            @RequestBody List<Long> ids) {
        checkAdmin(role);
        adminService.batchDeleteAuthorApplies(ids);
        return Result.noContent();
    }

    @DeleteMapping("/orders/{id}")
    public Result<Void> deleteOrder(
            @RequestAttribute("role") String role,
            @PathVariable Long id) {
        checkAdmin(role);
        adminService.deleteOrder(id);
        return Result.noContent();
    }

    @DeleteMapping("/orders")
    public Result<Void> batchDeleteOrders(
            @RequestAttribute("role") String role,
            @RequestBody List<Long> ids) {
        checkAdmin(role);
        adminService.batchDeleteOrders(ids);
        return Result.noContent();
    }

    @GetMapping("/novels/hot")
    public Result<List<NovelRankVO>> getHotNovels(
            @RequestAttribute("role") String role,
            @RequestParam(defaultValue = "7") Integer days) {
        checkAdmin(role);
        return Result.success(adminService.getHotNovels(days));
    }

    @GetMapping("/novels/purchase-ranking")
    public Result<List<NovelPurchaseRankVO>> getPurchaseRanking(
            @RequestAttribute("role") String role,
            @RequestParam(defaultValue = "7") Integer days) {
        checkAdmin(role);
        return Result.success(adminService.getPurchaseRanking(days));
    }

    @GetMapping("/comments")
    public Result<PageResult<AdminCommentVO>> getCommentList(
            @RequestAttribute("role") String role,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false, defaultValue = "createTime") String sort,
            @RequestParam(required = false, defaultValue = "desc") String order,
            @RequestParam(required = false) Integer status) {
        checkAdmin(role);
        return Result.success(adminService.getCommentList(page, size, keyword, sort, order, status));
    }

    @DeleteMapping("/comments/{id}")
    public Result<Void> deleteComment(
            @RequestAttribute("role") String role,
            @PathVariable Long id) {
        checkAdmin(role);
        adminService.deleteComment(id);
        return Result.noContent();
    }

    @DeleteMapping("/comments")
    public Result<Void> batchDeleteComments(
            @RequestAttribute("role") String role,
            @RequestBody List<Long> ids) {
        checkAdmin(role);
        adminService.batchDeleteComments(ids);
        return Result.noContent();
    }

    @GetMapping("/novels")
    public Result<PageResult<NovelVO>> getAllNovels(
            @RequestAttribute("role") String role,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String category) {
        checkAdmin(role);
        return Result.success(adminService.getAllNovels(page, size, keyword, status, category));
    }

    @PatchMapping("/novels/{id}/offline")
    public Result<Void> offlineNovel(
            @RequestAttribute("role") String role,
            @PathVariable Long id) {
        checkAdmin(role);
        adminService.offlineNovel(id);
        return Result.noContent();
    }

    @PatchMapping("/novels/{id}/online")
    public Result<Void> onlineNovel(
            @RequestAttribute("role") String role,
            @PathVariable Long id) {
        checkAdmin(role);
        adminService.onlineNovel(id);
        return Result.noContent();
    }

    @PatchMapping("/novels/{id}/cover")
    public Result<Void> updateNovelCover(
            @RequestAttribute("role") String role,
            @PathVariable Long id,
            @RequestBody UpdateNovelCoverDTO dto) {
        checkAdmin(role);
        adminService.updateNovelCover(id, dto.getCover());
        return Result.noContent();
    }

    @DeleteMapping("/novels/{id}")
    public Result<Void> deleteNovel(
            @RequestAttribute("role") String role,
            @PathVariable Long id) {
        checkAdmin(role);
        adminService.deleteNovel(id);
        return Result.noContent();
    }

    @DeleteMapping("/novels")
    public Result<Void> batchDeleteNovels(
            @RequestAttribute("role") String role,
            @RequestBody List<Long> ids) {
        checkAdmin(role);
        adminService.batchDeleteNovels(ids);
        return Result.noContent();
    }

    @PostMapping("/author-applies/{userId}/approve")
    public Result<Void> approveAuthorApply(
            @RequestAttribute("role") String role,
            @PathVariable Long userId) {
        checkAdmin(role);
        adminService.approveAuthorApply(userId);
        return Result.noContent();
    }

    @GetMapping("/author-applies")
    public Result<PageResult<AuthorApplyVO>> getAuthorApplies(
            @RequestAttribute("role") String role,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String keyword) {
        checkAdmin(role);
        return Result.success(adminService.getAuthorApplies(page, size, status, keyword));
    }

    @PostMapping("/author-applies/{id}/review")
    public Result<String> reviewAuthorApply(
            @RequestAttribute("role") String role,
            @RequestAttribute("userId") Long adminId,
            @PathVariable Long id,
            @RequestBody java.util.Map<String, Object> body) {
        checkAdmin(role);
        log.info("[管理员操作] 审核作者申请 - applyId:{}, adminId:{}, body:{}", id, adminId, body);
        Boolean approved = body.get("approved") != null ? (Boolean) body.get("approved") : false;
        String rejectReason = body.get("rejectReason") != null ? (String) body.get("rejectReason") : null;
        String newToken = adminService.reviewAuthorApply(id, approved, rejectReason, adminId);
        log.info("[管理员操作] 审核作者申请完成 - applyId:{}, approved:{}", id, approved);
        return Result.success("审核完成", newToken);
    }

    @GetMapping("/recharges")
    public Result<PageResult<RechargeVO>> getRechargeList(
            @RequestAttribute("role") String role,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String sortBy,
            @RequestParam(required = false) String sortOrder) {
        checkAdmin(role);
        log.info("[管理员操作] 查询充值订单列表 - page:{}, size:{}, username:{}, status:{}, sortBy:{}, sortOrder:{}",
                page, size, username, status, sortBy, sortOrder);
        Integer statusCode = convertRechargeStatusStringToInt(status);
        return Result.success(adminService.getRechargeList(page, size, username, statusCode, sortBy, sortOrder));
    }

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

    @GetMapping("/purchases")
    public Result<PageResult<PurchaseVO>> getPurchaseList(
            @RequestAttribute("role") String role,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String novelTitle) {
        checkAdmin(role);
        return Result.success(adminService.getPurchaseList(page, size, username, novelTitle));
    }

    @GetMapping("/withdrawals")
    public Result<Page<com.novel.entity.Withdrawal>> getWithdrawalList(
            @RequestAttribute("role") String role,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size) {
        checkAdmin(role);
        return Result.success(adminService.getPendingWithdrawals(page, size));
    }

    @PatchMapping("/withdrawals/{id}")
    public Result<Void> approveWithdrawal(
            @RequestAttribute("role") String role,
            @PathVariable Long id,
            @RequestBody java.util.Map<String, Object> body) {
        checkAdmin(role);
        Boolean approved = body.get("approved") != null ? (Boolean) body.get("approved") : false;
        String reason = body.get("reason") != null ? (String) body.get("reason") : null;
        adminService.approveWithdrawal(id, approved, reason);
        return Result.noContent();
    }

    @PostMapping("/purchases/{id}/refund")
    public Result<Void> refundPurchase(
            @RequestAttribute("role") String role,
            @RequestAttribute("userId") Long adminId,
            @PathVariable Long id,
            @RequestBody java.util.Map<String, String> body) {
        checkAdmin(role);
        String reason = body.get("reason");
        if (reason == null || reason.trim().isEmpty()) {
            return com.novel.common.Result.badRequest("退款原因不能为空");
        }
        adminService.refundPurchase(id, reason, adminId);
        return Result.noContent();
    }

    @PostMapping("/recharges/{id}/refund")
    public Result<Void> refundRecharge(
            @RequestAttribute("role") String role,
            @RequestAttribute("userId") Long adminId,
            @PathVariable Long id,
            @RequestParam String reason) {
        checkAdmin(role);
        adminService.refundRecharge(id, reason, adminId);
        return Result.noContent();
    }

    @PostMapping("/recharges/{id}/cancel")
    public Result<Void> cancelRecharge(
            @RequestAttribute("role") String role,
            @RequestAttribute("userId") Long adminId,
            @PathVariable Long id) {
        checkAdmin(role);
        adminService.cancelRecharge(id, adminId);
        return Result.noContent();
    }

    @GetMapping("/purchases/search")
    public Result<PageResult<PurchaseVO>> searchPurchases(
            @RequestAttribute("role") String role,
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
        checkAdmin(role);
        return Result.success(adminService.searchPurchases(page, size, orderNo, username, novelTitle, keyword, minAmount, maxAmount, startDate, endDate, status));
    }

    @GetMapping("/notifications")
    public Result<Page<Notification>> getAllNotifications(
            @RequestAttribute("role") String role,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) Integer isRead) {
        checkAdmin(role);
        return Result.success(notificationService.getAllNotifications(page, size, keyword, type, isRead));
    }

    @DeleteMapping("/notifications")
    public Result<Void> deleteNotifications(
            @RequestAttribute("role") String role,
            @RequestBody List<Long> ids) {
        checkAdmin(role);
        notificationService.deleteNotifications(ids);
        return Result.noContent();
    }

    @PatchMapping("/notifications/{id}/read")
    public Result<Void> markNotificationAsRead(
            @RequestAttribute("role") String role,
            @PathVariable Long id) {
        checkAdmin(role);
        notificationService.markAsReadForAdmin(id);
        return Result.noContent();
    }

    @DeleteMapping("/chapters/{id}")
    public Result<Void> deleteChapter(
            @RequestAttribute("role") String role,
            @PathVariable Long id) {
        checkAdmin(role);
        adminService.deleteChapter(id);
        return Result.noContent();
    }

    @PatchMapping("/chapters/{id}/offline")
    public Result<Void> offlineChapter(
            @RequestAttribute("role") String role,
            @PathVariable Long id,
            @RequestBody OfflineChapterDTO dto) {
        checkAdmin(role);
        adminService.offlineChapter(id, dto.getReason(), dto.getOperatorId());
        return Result.noContent();
    }

    @DeleteMapping("/chapters")
    public Result<Void> batchDeleteChapters(
            @RequestAttribute("role") String role,
            @RequestBody List<Long> ids) {
        checkAdmin(role);
        adminService.batchDeleteChapters(ids);
        return Result.noContent();
    }

    @PostMapping("/reviews/batch")
    public Result<BatchReviewResultVO> batchReview(
            @RequestAttribute("role") String role,
            @RequestAttribute("userId") Long adminId,
            @Valid @RequestBody BatchReviewDTO dto) {
        checkAdmin(role);
        return Result.success(adminService.batchReview(dto, adminId));
    }

    @GetMapping("/reviews/novels/{id}/precheck")
    public Result<ContentCheckResultVO> preCheckNovel(
            @RequestAttribute("role") String role,
            @PathVariable Long id) {
        checkAdmin(role);
        return Result.success(adminService.preCheckNovel(id));
    }

    @GetMapping("/reviews/chapters/{id}/precheck")
    public Result<ContentCheckResultVO> preCheckChapter(
            @RequestAttribute("role") String role,
            @PathVariable Long id) {
        checkAdmin(role);
        return Result.success(adminService.preCheckChapter(id));
    }

    @PostMapping("/author-applies/{id}/verify-identity")
    public Result<Boolean> verifyIdentity(
            @RequestAttribute("role") String role,
            @RequestAttribute("userId") Long adminId,
            @PathVariable Long id,
            @RequestBody java.util.Map<String, Object> body) {
        checkAdmin(role);
        Boolean verified = body.get("verified") != null ? (Boolean) body.get("verified") : false;
        String comment = body.get("comment") != null ? (String) body.get("comment") : null;
        return Result.success(authorService.verifyIdentity(id, verified, comment, adminId));
    }

    @PostMapping("/author-applies/{id}/evaluate-writing")
    public Result<Boolean> evaluateWriting(
            @RequestAttribute("role") String role,
            @RequestAttribute("userId") Long adminId,
            @PathVariable Long id,
            @RequestBody com.novel.dto.WritingEvaluationDTO dto) {
        checkAdmin(role);
        return Result.success(authorService.evaluateWriting(id, dto, adminId));
    }

    @GetMapping("/authors/performance/{authorId}")
    public Result<com.novel.vo.AuthorPerformanceVO> getAuthorPerformance(
            @RequestAttribute("role") String role,
            @PathVariable Long authorId) {
        checkAdmin(role);
        return Result.success(authorService.getAuthorPerformance(authorId));
    }

    @GetMapping("/authors/ranking")
    public Result<java.util.List<com.novel.vo.AuthorPerformanceVO>> getAuthorRanking(
            @RequestAttribute("role") String role,
            @RequestParam(defaultValue = "readCount") String orderBy,
            @RequestParam(defaultValue = "10") int limit) {
        checkAdmin(role);
        return Result.success(authorService.getAuthorRanking(orderBy, limit));
    }

    @Autowired
    private com.novel.service.AuthorService authorService;

    private void checkAdmin(String role) {
        if (!RoleEnum.ADMIN.getCode().equals(role)) {
            throw new BizException(ErrorCode.FORBIDDEN);
        }
    }
}
