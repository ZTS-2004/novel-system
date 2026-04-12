import { Page, Locator, expect } from '@playwright/test';
import { BasePage } from './BasePage';

export class AdminDashboardPage extends BasePage {
  readonly sidebar: Locator;
  readonly dashboardMenu: Locator;
  readonly contentAuditMenu: Locator;
  readonly userMgmtMenu: Locator;
  readonly orderMgmtMenu: Locator;
  readonly financeMenu: Locator;
  readonly newsMenu: Locator;
  readonly feedbackMenu: Locator;
  readonly statsCards: Locator;
  readonly novelReviewList: Locator;
  readonly chapterReviewList: Locator;
  readonly approveBtn: Locator;
  readonly rejectBtn: Locator;
  readonly newsCreateBtn: Locator;
  readonly newsTitleInput: Locator;
  readonly newsContentInput: Locator;
  readonly newsSubmitBtn: Locator;
  readonly logoutBtn: Locator;
  readonly mainContent: Locator;

  constructor(page: Page) {
    super(page);
    this.sidebar = page.locator('.sidebar, aside').first();
    this.dashboardMenu = page.locator('.sidebar a:has-text("仪表盘"), .sidebar a:has-text("概览"), .menu-item:has-text("仪表盘")').first();
    this.contentAuditMenu = page.locator('.sidebar a:has-text("内容审核"), .sidebar a:has-text("审核"), .menu-item:has-text("审核")').first();
    this.userMgmtMenu = page.locator('.sidebar a:has-text("用户管理"), .menu-item:has-text("用户")').first();
    this.orderMgmtMenu = page.locator('.sidebar a:has-text("订单管理"), .menu-item:has-text("订单")').first();
    this.financeMenu = page.locator('.sidebar a:has-text("财务管理"), .menu-item:has-text("财务")').first();
    this.newsMenu = page.locator('.sidebar a:has-text("公告管理"), .sidebar a:has-text("新闻"), .menu-item:has-text("公告")').first();
    this.feedbackMenu = page.locator('.sidebar a:has-text("反馈管理"), .menu-item:has-text("反馈")').first();
    this.statsCards = page.locator('.stat-card, .stats-card, .dashboard-card');
    this.novelReviewList = page.locator('.review-list, .pending-list').first();
    this.chapterReviewList = page.locator('.chapter-review-list').first();
    this.approveBtn = page.locator('button:has-text("通过"), button:has-text("批准")').first();
    this.rejectBtn = page.locator('button:has-text("拒绝"), button:has-text("驳回")').first();
    this.newsCreateBtn = page.locator('button:has-text("创建公告"), button:has-text("新建公告"), button:has-text("添加")').first();
    this.newsTitleInput = page.locator('.el-dialog input[placeholder*="标题"], .el-dialog input[placeholder*="公告"]').first();
    this.newsContentInput = page.locator('.el-dialog textarea, .el-dialog .ql-editor').first();
    this.newsSubmitBtn = page.locator('.el-dialog button:has-text("发布"), .el-dialog button:has-text("确定")').first();
    this.logoutBtn = page.locator('button:has-text("退出"), .logout-btn').first();
    this.mainContent = page.locator('.main-content, .admin-content').first();
  }

  async navigate(): Promise<void> {
    await this.goto('/admin/dashboard');
    await this.waitForPageLoad();
  }

  async goToContentAudit(): Promise<void> {
    await this.goto('/admin/content-audit');
    await this.waitForPageLoad();
  }

  async goToUserManagement(): Promise<void> {
    await this.goto('/admin/users');
    await this.waitForPageLoad();
  }

  async goToOrderManagement(): Promise<void> {
    await this.goto('/admin/orders');
    await this.waitForPageLoad();
  }

  async goToFinance(): Promise<void> {
    await this.goto('/admin/finance');
    await this.waitForPageLoad();
  }

  async goToNewsManagement(): Promise<void> {
    await this.goto('/admin/news');
    await this.waitForPageLoad();
  }

  async goToFeedbackManagement(): Promise<void> {
    await this.goto('/admin/feedbacks');
    await this.waitForPageLoad();
  }

  async approveFirstNovel(): Promise<void> {
    await this.goToContentAudit();
    const firstApproveBtn = this.page.locator('button:has-text("通过")').first();
    await firstApproveBtn.click();
    await this.page.waitForTimeout(1000);
  }

  async rejectFirstNovel(reason: string = '内容不符合规范'): Promise<void> {
    await this.goToContentAudit();
    const firstRejectBtn = this.page.locator('button:has-text("拒绝"), button:has-text("驳回")').first();
    await firstRejectBtn.click();
    const reasonInput = this.page.locator('.el-dialog textarea, .el-dialog input[placeholder*="原因"]').first();
    if (await reasonInput.isVisible()) {
      await reasonInput.fill(reason);
    }
    const confirmBtn = this.page.locator('.el-dialog button:has-text("确定"), .el-dialog button:has-text("确认")').first();
    if (await confirmBtn.isVisible()) {
      await confirmBtn.click();
    }
    await this.page.waitForTimeout(1000);
  }

  async createAnnouncement(title: string, content: string): Promise<void> {
    await this.goToNewsManagement();
    await this.newsCreateBtn.click();
    await this.page.waitForTimeout(500);
    await this.newsTitleInput.fill(title);
    await this.newsContentInput.fill(content);
    await this.newsSubmitBtn.click();
    await this.page.waitForTimeout(1500);
  }

  async getStatsCardCount(): Promise<number> {
    return this.statsCards.count();
  }

  async logout(): Promise<void> {
    await this.logoutBtn.click();
    await this.page.waitForTimeout(1000);
  }

  async assertDashboardVisible(): Promise<void> {
    await this.assertUrlContains('admin');
    await expect(this.sidebar).toBeVisible({ timeout: 15000 });
  }
}
