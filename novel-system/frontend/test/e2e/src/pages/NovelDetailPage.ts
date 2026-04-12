import { Page, Locator, expect } from '@playwright/test';
import { BasePage } from './BasePage';

export class NovelDetailPage extends BasePage {
  readonly novelTitle: Locator;
  readonly novelCover: Locator;
  readonly novelAuthor: Locator;
  readonly novelCategory: Locator;
  readonly novelDescription: Locator;
  readonly chapterList: Locator;
  readonly chapterItems: Locator;
  readonly favoriteBtn: Locator;
  readonly purchaseBtn: Locator;
  readonly commentSection: Locator;
  readonly commentInput: Locator;
  readonly commentSubmitBtn: Locator;
  readonly commentItems: Locator;
  readonly freeBadge: Locator;
  readonly paidBadge: Locator;
  readonly wordCount: Locator;
  readonly statusTag: Locator;
  readonly backBtn: Locator;

  constructor(page: Page) {
    super(page);
    this.novelTitle = page.locator('.novel-title, h1').first();
    this.novelCover = page.locator('.cover-img, .novel-cover img').first();
    this.novelAuthor = page.locator('.info-value, .author-name').first();
    this.novelCategory = page.locator('.category-tag, .tag').first();
    this.novelDescription = page.locator('.novel-desc, .description, .intro').first();
    this.chapterList = page.locator('.chapter-list, .chapters').first();
    this.chapterItems = page.locator('.chapter-item, .chapter-list li, .chapter-link');
    this.favoriteBtn = page.locator('button:has-text("收藏"), .favorite-btn, .shelve-btn').first();
    this.purchaseBtn = page.locator('button:has-text("购买"), .purchase-btn').first();
    this.commentSection = page.locator('.comment-section, .comments').first();
    this.commentInput = page.locator('textarea[placeholder*="评论"], .comment-input textarea, .comment-input input').first();
    this.commentSubmitBtn = page.locator('button:has-text("发表"), button:has-text("提交评论")').first();
    this.commentItems = page.locator('.comment-item, .comment-card');
    this.freeBadge = page.locator('.novel-badge:has-text("免费"), .badge-free').first();
    this.paidBadge = page.locator('.novel-badge:has-text("阅币"), .badge-paid').first();
    this.wordCount = page.locator('.info-value, .word-count').nth(1);
    this.statusTag = page.locator('.status-tag, .tag').first();
    this.backBtn = page.locator('button:has-text("返回"), .back-btn').first();
  }

  async navigate(novelId: number): Promise<void> {
    await this.goto(`/novel/${novelId}`);
    await this.waitForPageLoad();
  }

  async clickChapter(index: number): Promise<void> {
    const chapter = this.chapterItems.nth(index);
    await chapter.click();
    await this.page.waitForTimeout(1000);
  }

  async clickFirstChapter(): Promise<void> {
    await this.clickChapter(0);
  }

  async addFavorite(): Promise<void> {
    await this.favoriteBtn.click();
    await this.page.waitForTimeout(500);
  }

  async removeFavorite(): Promise<void> {
    await this.favoriteBtn.click();
    await this.page.waitForTimeout(500);
  }

  async purchaseNovel(): Promise<void> {
    await this.purchaseBtn.click();
    await this.page.waitForTimeout(500);
  }

  async submitComment(content: string): Promise<void> {
    await this.commentInput.fill(content);
    await this.commentSubmitBtn.click();
    await this.page.waitForTimeout(1000);
  }

  async getChapterCount(): Promise<number> {
    return this.chapterItems.count();
  }

  async getChapterTitle(index: number): Promise<string | null> {
    return this.chapterItems.nth(index).textContent();
  }

  async isFavorited(): Promise<boolean> {
    const btnText = await this.favoriteBtn.textContent();
    return btnText?.includes('已收藏') || btnText?.includes('取消收藏') || false;
  }

  async isFreeNovel(): Promise<boolean> {
    return this.freeBadge.isVisible();
  }

  async isPaidNovel(): Promise<boolean> {
    return this.paidBadge.isVisible();
  }

  async assertNovelDetailVisible(): Promise<void> {
    await expect(this.novelTitle).toBeVisible({ timeout: 15000 });
  }

  async assertChapterListVisible(): Promise<void> {
    await expect(this.chapterList).toBeVisible({ timeout: 10000 });
  }
}
