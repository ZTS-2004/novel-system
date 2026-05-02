package com.novel.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.novel.dto.BatchReviewDTO;
import com.novel.dto.LoginDTO;
import com.novel.dto.ReviewDTO;
import com.novel.common.PageResult;
import com.novel.entity.Withdrawal;
import com.novel.vo.AuthorApplyVO;
import com.novel.vo.BatchReviewResultVO;
import com.novel.vo.ContentCheckResultVO;
import com.novel.vo.DashboardStatsVO;
import com.novel.vo.LoginVO;
import com.novel.vo.NovelRankVO;
import com.novel.vo.NovelPurchaseRankVO;
import com.novel.vo.NovelVO;
import com.novel.vo.ChapterVO;
import com.novel.vo.UserVO;
import com.novel.vo.RechargeVO;
import com.novel.vo.RechargeListVO;
import com.novel.vo.PurchaseVO;
import com.novel.vo.AdminCommentVO;
import java.util.List;

public interface AdminService {
    LoginVO adminLogin(LoginDTO dto);
    PageResult<NovelVO> getPendingNovels(Integer page, Integer size, String keyword, Integer status, String category, String sortField, String sortOrder);
    Integer getPendingNovelsCount();
    Integer getPendingChaptersCount();
    Integer getPendingCommentsCount();
    Integer getPendingAuthorAppliesCount();
    Integer getPendingOrdersCount();
    Integer getPendingFeedbacksCount();
    void reviewNovel(Long id, ReviewDTO dto, Long reviewerId);
    PageResult<ChapterVO> getPendingChapters(Integer page, Integer size, String keyword, Integer status, String startDate, String endDate, String sortField, String sortOrder);
    void reviewChapter(Long id, ReviewDTO dto, Long reviewerId);
    PageResult<UserVO> getUserList(Integer page, Integer size, String keyword, String roleFilter, Integer status, String sort);
    void updateUserStatus(Long id, Integer status);
    void updateUserRole(Long id, String role);
    PageResult<NovelVO> getAllNovels(Integer page, Integer size, String keyword, Integer status, String category, String sortField, String sortOrder);
    PageResult<ChapterVO> getNovelChapters(Long novelId, Integer page, Integer size);
    void offlineNovel(Long id);
    void onlineNovel(Long id);
    void updateNovelCover(Long id, String cover);
    void deleteNovel(Long id);
    void batchDeleteNovels(List<Long> ids);
    void approveAuthorApply(Long userId);

    DashboardStatsVO getDashboardStats();
    PageResult<AuthorApplyVO> getAuthorApplies(Integer page, Integer size, Integer status, String keyword, String sortField, String sortOrder);
    String reviewAuthorApply(Long applyId, boolean approved, String rejectReason, Long adminId);
    RechargeListVO getRechargeList(Integer page, Integer size, String username, Integer status, String sortBy, String sortOrder);
    PageResult<PurchaseVO> getPurchaseList(Integer page, Integer size, String username, String novelTitle);

    Page<Withdrawal> getPendingWithdrawals(Integer page, Integer size);
    void approveWithdrawal(Long id, boolean approved, String reason);

    void refundPurchase(Long purchaseId, String reason, Long adminId);
    void refundRecharge(Long rechargeId, String reason, Long adminId);
    void cancelRecharge(Long rechargeId, Long adminId);
    PageResult<PurchaseVO> searchPurchases(Integer page, Integer size, String orderNo, String username, String novelTitle, String keyword, String minAmount, String maxAmount, String startDate, String endDate, Integer status);
    void deleteChapter(Long id);
    void batchDeleteChapters(List<Long> ids);
    void offlineChapter(Long id, String reason, Long operatorId);
    void deleteUser(Long id);
    void batchDeleteUsers(List<Long> ids);
    void deleteAuthorApply(Long id);
    void batchDeleteAuthorApplies(List<Long> ids);
    void deleteOrder(Long id);
    void batchDeleteOrders(List<Long> ids);
    List<NovelRankVO> getHotNovels(Integer days);
    List<NovelPurchaseRankVO> getPurchaseRanking(Integer days);

    PageResult<AdminCommentVO> getCommentList(Integer page, Integer size, String keyword, String sort, String order, Integer status);
    void deleteComment(Long id);
    void batchDeleteComments(List<Long> ids);
    void reviewComment(Long id, ReviewDTO dto, Long reviewerId);

    BatchReviewResultVO batchReview(BatchReviewDTO dto, Long adminId);
    ContentCheckResultVO preCheckNovel(Long novelId);
    ContentCheckResultVO preCheckChapter(Long chapterId);
    void resubmitNovel(Long novelId, Long userId);
    void resubmitChapter(Long chapterId, Long userId);

    java.util.Map<String, Object> getFinancialTrend(Integer months);
    java.util.Map<String, Object> getPaymentDistribution();
    java.util.Map<String, Object> getFinancialComparison();
    
    /**
     * 全量重排指定表的ID，修复历史删除造成的ID断层
     * @param tableName 表名（novel/chapter/user/comment/order/news/feedback/aiconfig/authorapply）
     * @return 重排结果信息
     */
    String reorganizeAllIds(String tableName);
}