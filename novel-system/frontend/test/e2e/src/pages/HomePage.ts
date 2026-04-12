import { Page, Locator, expect } from '@playwright/test';
import { BasePage } from './BasePage';

export class HomePage extends BasePage {
  readonly header: Locator;
  readonly searchInput: Locator;
  readonly searchBtn: Locator;
  readonly categoryTabs: Locator;
  readonly novelCards: Locator;
  readonly hotRankBtn: Locator;
  readonly newRankBtn: Locator;
  readonly newsCarousel: Locator;
  readonly customerServiceBtn: Locator;
  readonly loginBtn: Locator;
  readonly userAvatar: Locator;
  readonly logoLink: Locator;

  constructor(page: Page) {
    super(page);
    this.header = page.locator('.app-header, header');
    this.searchInput = page.locator('input.search-input, input[placeholder*="寻书"], input[placeholder*="搜索"], input[placeholder*="小说"]').first();
    this.searchBtn = page.locator('button:has-text("搜索"), .search-btn').first();
    this.categoryTabs = page.locator('.category-tab, .category-nav button');
    this.novelCards = page.locator('.novel-card, .book-card, .novel-item');
    this.hotRankBtn = page.locator('button:has-text("热门"), .rank-btn').first();
    this.newRankBtn = page.locator('button:has-text("新书"), a:has-text("新书")').first();
    this.newsCarousel = page.locator('.news-carousel, .carousel');
    this.customerServiceBtn = page.locator('.ai-assistant, .customer-service-btn, button:has-text("客服")').first();
    this.loginBtn = page.locator('a:has-text("登录"), button:has-text("登录"), .login-btn').first();
    this.userAvatar = page.locator('.user-avatar, .avatar').first();
    this.logoLink = page.locator('.brand-logo, .logo').first();
  }

  async navigate(): Promise<void> {
    await this.goto('/home');
    await this.waitForPageLoad();
  }

  async search(keyword: string): Promise<void> {
    await this.searchInput.fill(keyword);
    await this.searchInput.press('Enter');
    await this.page.waitForTimeout(1000);
  }

  async selectCategory(categoryName: string): Promise<void> {
    const categoryTab = this.page.locator(`.category-tab:has-text("${categoryName}")`).first();
    await categoryTab.click();
    await this.page.waitForTimeout(500);
  }

  async clickNovelCard(index: number): Promise<void> {
    const card = this.novelCards.nth(index);
    await card.click();
    await this.page.waitForTimeout(1000);
  }

  async clickFirstNovel(): Promise<void> {
    await this.clickNovelCard(0);
  }

  async goToHotRank(): Promise<void> {
    await this.goto('/hot');
    await this.waitForPageLoad();
  }

  async goToNewRank(): Promise<void> {
    await this.goto('/new');
    await this.waitForPageLoad();
  }

  async getNovelCount(): Promise<number> {
    return this.novelCards.count();
  }

  async getCategoryNames(): Promise<string[]> {
    const count = await this.categoryTabs.count();
    const names: string[] = [];
    for (let i = 0; i < count; i++) {
      const text = await this.categoryTabs.nth(i).textContent();
      if (text) names.push(text.trim());
    }
    return names;
  }

  async assertHomePageVisible(): Promise<void> {
    await this.assertUrlContains('home');
    const heroOrContent = this.page.locator('.hero-section, .category-nav, .content-wrapper, .novel-card, .featured-card').first();
    await expect(heroOrContent).toBeVisible({ timeout: 30000 });
  }

  async isUserLoggedIn(): Promise<boolean> {
    return this.userAvatar.isVisible();
  }
}
