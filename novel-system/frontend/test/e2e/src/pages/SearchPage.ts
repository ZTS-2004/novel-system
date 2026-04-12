import { Page, Locator, expect } from '@playwright/test';
import { BasePage } from './BasePage';

export class SearchPage extends BasePage {
  readonly searchInput: Locator;
  readonly searchBtn: Locator;
  readonly searchResults: Locator;
  readonly resultItems: Locator;
  readonly filterCategory: Locator;
  readonly filterStatus: Locator;
  readonly noResultMsg: Locator;
  readonly searchKeyword: Locator;

  constructor(page: Page) {
    super(page);
    this.searchInput = page.locator('input.search-input, input[placeholder*="寻书"], input[placeholder*="搜索"], .search-input input').first();
    this.searchBtn = page.locator('button:has-text("搜索"), .search-btn').first();
    this.searchResults = page.locator('.search-results, .result-list').first();
    this.resultItems = page.locator('.result-item, .novel-card, .search-result-item');
    this.filterCategory = page.locator('.filter-category, .category-filter').first();
    this.filterStatus = page.locator('.filter-status, .status-filter').first();
    this.noResultMsg = page.locator('.no-result, .empty-result, :has-text("没有找到")').first();
    this.searchKeyword = page.locator('.search-keyword, .keyword').first();
  }

  async navigate(): Promise<void> {
    await this.goto('/search');
    await this.waitForPageLoad();
  }

  async search(keyword: string): Promise<void> {
    await this.searchInput.fill(keyword);
    await this.searchInput.press('Enter');
    await this.page.waitForTimeout(1500);
  }

  async clickResult(index: number): Promise<void> {
    await this.resultItems.nth(index).click();
    await this.page.waitForTimeout(1000);
  }

  async getResultCount(): Promise<number> {
    return this.resultItems.count();
  }

  async hasNoResults(): Promise<boolean> {
    return this.noResultMsg.isVisible();
  }

  async assertSearchPageVisible(): Promise<void> {
    await this.assertUrlContains('search');
    await expect(this.searchInput).toBeVisible({ timeout: 10000 });
  }
}
