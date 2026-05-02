package com.novel.vo;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
public class DashboardStatsVO {
    private Long totalUsers;
    private Long authorCount;
    private Long adminCount;
    private Long userCount;
    private Long todayNewUsers;
    private Long monthNewUsers;
    private Long activeUsers;
    private Long totalNovels;
    private Long onlineNovels;
    private Long pendingNovels;
    private Long pendingChaptersCount;
    private Long pendingAuthorAppliesCount;
    private Long pendingCommentsCount;
    private Long pendingFeedbacksCount;
    private BigDecimal totalRecharge;
    private BigDecimal totalPurchase;
    private BigDecimal platformIncome;
    private BigDecimal authorIncome;
    private BigDecimal todayRecharge;
    private Long todayNewNovels;
    private BigDecimal todayIncome;
    private BigDecimal totalIncome;
    private Double userGrowthRate;
    private Double incomeGrowthRate;
    private List<PurchaseVO> recentOrders;
    private List<UserVO> recentUsers;
    private Long todayReviewed;
    private Long weekReviewed;
    private Long totalApproved;
    private Long totalRejected;
}
