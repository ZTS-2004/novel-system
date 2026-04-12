import { Page, Locator, expect } from '@playwright/test';
import { BasePage } from './BasePage';

export class ChapterPage extends BasePage {
  readonly chapterTitle: Locator;
  readonly chapterContent: Locator;
  readonly prevChapterBtn: Locator;
  readonly nextChapterBtn: Locator;
  readonly catalogBtn: Locator;
  readonly settingsBtn: Locator;
  readonly backBtn: Locator;
  readonly catalogPanel: Locator;
  readonly catalogItems: Locator;
  readonly purchaseDialog: Locator;
  readonly purchaseConfirmBtn: Locator;
  readonly purchaseCancelBtn: Locator;
  readonly readerContainer: Locator;

  constructor(page: Page) {
    super(page);
    this.chapterTitle = page.locator('.chapter-title, .novel-title + .chapter-title').first();
    this.chapterContent = page.locator('.chapter-content, .reader-content, .content-body').first();
    this.prevChapterBtn = page.locator('button:has-text("上一章"), .prev-btn').first();
    this.nextChapterBtn = page.locator('button:has-text("下一章"), .next-btn').first();
    this.catalogBtn = page.locator('button:has-text("目录"), .catalog-btn, .header-btn .el-icon').nth(4);
    this.settingsBtn = page.locator('button:has-text("设置"), .settings-btn').first();
    this.backBtn = page.locator('button:has-text("返回"), .back-btn').first();
    this.catalogPanel = page.locator('.catalog-panel, .chapter-catalog').first();
    this.catalogItems = page.locator('.catalog-item, .catalog-panel li');
    this.purchaseDialog = page.locator('.purchase-dialog, .el-dialog:has-text("购买")').first();
    this.purchaseConfirmBtn = page.locator('.el-dialog button:has-text("确认"), .el-dialog button:has-text("购买")').first();
    this.purchaseCancelBtn = page.locator('.el-dialog button:has-text("取消")').first();
    this.readerContainer = page.locator('.reader-container, .reader-content').first();
  }

  async navigate(novelId: number, chapterId: number): Promise<void> {
    await this.goto(`/novel/${novelId}/chapter/${chapterId}`);
    await this.waitForPageLoad();
  }

  async goToNextChapter(): Promise<void> {
    await this.nextChapterBtn.click();
    await this.page.waitForTimeout(1000);
  }

  async goToPrevChapter(): Promise<void> {
    await this.prevChapterBtn.click();
    await this.page.waitForTimeout(1000);
  }

  async openCatalog(): Promise<void> {
    await this.catalogBtn.click();
    await this.page.waitForTimeout(500);
  }

  async selectChapterFromCatalog(index: number): Promise<void> {
    await this.openCatalog();
    await this.catalogItems.nth(index).click();
    await this.page.waitForTimeout(1000);
  }

  async confirmPurchase(): Promise<void> {
    if (await this.purchaseDialog.isVisible()) {
      await this.purchaseConfirmBtn.click();
      await this.page.waitForTimeout(1000);
    }
  }

  async cancelPurchase(): Promise<void> {
    if (await this.purchaseDialog.isVisible()) {
      await this.purchaseCancelBtn.click();
      await this.page.waitForTimeout(500);
    }
  }

  async getChapterContent(): Promise<string | null> {
    if (await this.chapterContent.isVisible()) {
      return this.chapterContent.textContent();
    }
    return null;
  }

  async isPurchaseDialogVisible(): Promise<boolean> {
    return this.purchaseDialog.isVisible();
  }

  async assertChapterPageVisible(): Promise<void> {
    await expect(this.readerContainer).toBeVisible({ timeout: 15000 });
  }

  async assertContentVisible(): Promise<void> {
    await expect(this.chapterContent).toBeVisible({ timeout: 10000 });
  }

  async assertPurchaseDialogVisible(): Promise<void> {
    await expect(this.purchaseDialog).toBeVisible({ timeout: 5000 });
  }
}
