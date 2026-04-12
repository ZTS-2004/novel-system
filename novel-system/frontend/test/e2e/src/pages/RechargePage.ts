import { Page, Locator, expect } from '@playwright/test';
import { BasePage } from './BasePage';

export class RechargePage extends BasePage {
  readonly balanceDisplay: Locator;
  readonly packageCards: Locator;
  readonly customAmountInput: Locator;
  readonly rechargeBtn: Locator;
  readonly rechargeHistory: Locator;
  readonly balanceDetail: Locator;
  readonly homeBtn: Locator;
  readonly userCenterBtn: Locator;

  constructor(page: Page) {
    super(page);
    this.balanceDisplay = page.locator('.balance-value, .balance-amount').first();
    this.packageCards = page.locator('.package-card, .recharge-package');
    this.customAmountInput = page.locator('input[placeholder*="金额"], input[placeholder*="自定义"]').first();
    this.rechargeBtn = page.locator('button:has-text("充值"), button:has-text("支付"), .recharge-btn').first();
    this.rechargeHistory = page.locator('.recharge-history, .history-list').first();
    this.balanceDetail = page.locator('.balance-detail, .detail-item').first();
    this.homeBtn = page.locator('button:has-text("首页"), .nav-btn:has-text("首页")').first();
    this.userCenterBtn = page.locator('button:has-text("个人中心"), .nav-btn:has-text("个人中心")').first();
  }

  async navigate(): Promise<void> {
    await this.goto('/user/recharge');
    await this.waitForPageLoad();
  }

  async selectPackage(index: number): Promise<void> {
    await this.packageCards.nth(index).click();
    await this.page.waitForTimeout(300);
  }

  async selectRecommendedPackage(): Promise<void> {
    const recommended = this.page.locator('.package-card.recommended, .package-card:has(.recommend-tag)').first();
    if (await recommended.isVisible()) {
      await recommended.click();
    } else {
      await this.selectPackage(1);
    }
  }

  async enterCustomAmount(amount: number): Promise<void> {
    await this.customAmountInput.fill(amount.toString());
  }

  async confirmRecharge(): Promise<void> {
    await this.rechargeBtn.click();
    await this.page.waitForTimeout(1000);
  }

  async getBalance(): Promise<string | null> {
    if (await this.balanceDisplay.isVisible()) {
      return this.balanceDisplay.textContent();
    }
    return null;
  }

  async getPackageCount(): Promise<number> {
    return this.packageCards.count();
  }

  async assertRechargePageVisible(): Promise<void> {
    await this.assertUrlContains('recharge');
    await expect(this.balanceDisplay).toBeVisible({ timeout: 10000 });
  }
}
