import { Page, Locator, expect } from '@playwright/test';
import { BasePage } from './BasePage';

export class UserCenterPage extends BasePage {
  readonly userInfo: Locator;
  readonly usernameDisplay: Locator;
  readonly avatarImg: Locator;
  readonly editProfileBtn: Locator;
  readonly favoritesTab: Locator;
  readonly historyTab: Locator;
  readonly purchasesTab: Locator;
  readonly rechargeBtn: Locator;
  readonly feedbackBtn: Locator;
  readonly notificationBtn: Locator;
  readonly favoriteList: Locator;
  readonly favoriteItems: Locator;
  readonly historyList: Locator;
  readonly purchaseList: Locator;
  readonly penNameInput: Locator;
  readonly saveProfileBtn: Locator;
  readonly applyAuthorBtn: Locator;
  readonly applyDialog: Locator;
  readonly logoutBtn: Locator;

  constructor(page: Page) {
    super(page);
    this.userInfo = page.locator('.user-info, .profile-info').first();
    this.usernameDisplay = page.locator('.username, .user-name').first();
    this.avatarImg = page.locator('.avatar img, .user-avatar img').first();
    this.editProfileBtn = page.locator('button:has-text("编辑"), button:has-text("修改")').first();
    this.favoritesTab = page.locator('button:has-text("收藏"), .tab:has-text("收藏"), a:has-text("收藏")').first();
    this.historyTab = page.locator('button:has-text("历史"), .tab:has-text("历史"), a:has-text("历史")').first();
    this.purchasesTab = page.locator('button:has-text("购买"), .tab:has-text("已购"), a:has-text("已购")').first();
    this.rechargeBtn = page.locator('button:has-text("充值"), a:has-text("充值")').first();
    this.feedbackBtn = page.locator('button:has-text("反馈"), a:has-text("反馈")').first();
    this.notificationBtn = page.locator('button:has-text("通知"), a:has-text("通知")').first();
    this.favoriteList = page.locator('.favorite-list, .favorites').first();
    this.favoriteItems = page.locator('.favorite-item, .fav-novel');
    this.historyList = page.locator('.history-list, .reading-history').first();
    this.purchaseList = page.locator('.purchase-list, .purchases').first();
    this.penNameInput = page.locator('input[placeholder*="笔名"]').first();
    this.saveProfileBtn = page.locator('button:has-text("保存"), button:has-text("确认")').first();
    this.applyAuthorBtn = page.locator('button:has-text("申请作者"), a:has-text("申请作者")').first();
    this.applyDialog = page.locator('.el-dialog:has-text("申请")').first();
    this.logoutBtn = page.locator('button:has-text("退出"), .logout-btn').first();
  }

  async navigate(): Promise<void> {
    await this.goto('/user');
    await this.waitForPageLoad();
  }

  async goToRecharge(): Promise<void> {
    await this.goto('/user/recharge');
    await this.waitForPageLoad();
  }

  async goToFeedback(): Promise<void> {
    await this.goto('/user/feedback');
    await this.waitForPageLoad();
  }

  async goToNotifications(): Promise<void> {
    await this.goto('/user/notifications');
    await this.waitForPageLoad();
  }

  async clickFavoritesTab(): Promise<void> {
    await this.favoritesTab.click();
    await this.page.waitForTimeout(500);
  }

  async clickHistoryTab(): Promise<void> {
    await this.historyTab.click();
    await this.page.waitForTimeout(500);
  }

  async clickPurchasesTab(): Promise<void> {
    await this.purchasesTab.click();
    await this.page.waitForTimeout(500);
  }

  async getFavoriteCount(): Promise<number> {
    return this.favoriteItems.count();
  }

  async removeFavorite(index: number): Promise<void> {
    const removeBtn = this.favoriteItems.nth(index).locator('button:has-text("取消收藏"), .remove-btn').first();
    await removeBtn.click();
    await this.page.waitForTimeout(500);
  }

  async assertUserCenterVisible(): Promise<void> {
    await this.assertUrlContains('user');
    await expect(this.userInfo).toBeVisible({ timeout: 15000 });
  }
}
