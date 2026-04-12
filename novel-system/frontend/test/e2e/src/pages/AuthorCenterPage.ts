import { Page, Locator, expect } from '@playwright/test';
import { BasePage } from './BasePage';

export class AuthorCenterPage extends BasePage {
  readonly welcomeTitle: Locator;
  readonly createNovelBtn: Locator;
  readonly novelList: Locator;
  readonly novelItems: Locator;
  readonly statsBtn: Locator;
  readonly incomeBtn: Locator;
  readonly novelDialog: Locator;
  readonly novelTitleInput: Locator;
  readonly novelCategorySelect: Locator;
  readonly novelDescInput: Locator;
  readonly novelPriceInput: Locator;
  readonly novelSubmitBtn: Locator;
  readonly novelCancelBtn: Locator;
  readonly chapterDialog: Locator;
  readonly chapterTitleInput: Locator;
  readonly chapterContentInput: Locator;
  readonly chapterSubmitBtn: Locator;
  readonly applyBtn: Locator;
  readonly applyDialog: Locator;
  readonly penNameInput: Locator;
  readonly realNameInput: Locator;
  readonly idCardInput: Locator;
  readonly reasonInput: Locator;
  readonly applySubmitBtn: Locator;
  readonly logoutBtn: Locator;
  readonly headerNav: Locator;

  constructor(page: Page) {
    super(page);
    this.welcomeTitle = page.locator('.welcome-title, h1').first();
    this.createNovelBtn = page.locator('button:has-text("创建作品"), button:has-text("新建小说"), .create-btn').first();
    this.novelList = page.locator('.novel-list, .works-list').first();
    this.novelItems = page.locator('.novel-item, .work-item, .novel-card');
    this.statsBtn = page.locator('a:has-text("统计"), button:has-text("统计"), .nav-btn:has-text("数据")').first();
    this.incomeBtn = page.locator('a:has-text("收益"), button:has-text("收益"), .nav-btn:has-text("收益")').first();
    this.novelDialog = page.locator('.el-dialog:has-text("创建"), .el-dialog:has-text("新建")').first();
    this.novelTitleInput = page.locator('.el-dialog input[placeholder*="标题"], .el-dialog input[placeholder*="书名"]').first();
    this.novelCategorySelect = page.locator('.el-dialog .el-select, .el-dialog select').first();
    this.novelDescInput = page.locator('.el-dialog textarea[placeholder*="简介"], .el-dialog textarea[placeholder*="描述"]').first();
    this.novelPriceInput = page.locator('.el-dialog input[placeholder*="价格"], .el-dialog input[placeholder*="阅币"]').first();
    this.novelSubmitBtn = page.locator('.el-dialog button:has-text("确定"), .el-dialog button:has-text("创建")').first();
    this.novelCancelBtn = page.locator('.el-dialog button:has-text("取消")').first();
    this.chapterDialog = page.locator('.el-dialog:has-text("章节"), .el-dialog:has-text("发布")').first();
    this.chapterTitleInput = page.locator('.el-dialog input[placeholder*="章节"], .el-dialog input[placeholder*="标题"]').first();
    this.chapterContentInput = page.locator('.el-dialog textarea, .el-dialog .ql-editor, .el-dialog .editor-content').first();
    this.chapterSubmitBtn = page.locator('.el-dialog button:has-text("发布"), .el-dialog button:has-text("确定")').first();
    this.applyBtn = page.locator('button:has-text("申请"), a:has-text("申请作者")').first();
    this.applyDialog = page.locator('.el-dialog:has-text("作者申请"), .el-dialog:has-text("申请")').first();
    this.penNameInput = page.locator('.el-dialog input[placeholder*="笔名"]').first();
    this.realNameInput = page.locator('.el-dialog input[placeholder*="真实姓名"], .el-dialog input[placeholder*="姓名"]').first();
    this.idCardInput = page.locator('.el-dialog input[placeholder*="身份证"]').first();
    this.reasonInput = page.locator('.el-dialog textarea[placeholder*="申请"], .el-dialog textarea[placeholder*="原因"]').first();
    this.applySubmitBtn = page.locator('.el-dialog button:has-text("提交"), .el-dialog button:has-text("申请")').first();
    this.logoutBtn = page.locator('button:has-text("退出"), .logout-btn').first();
    this.headerNav = page.locator('.header, header').first();
  }

  async navigate(): Promise<void> {
    await this.goto('/author');
    await this.waitForPageLoad();
  }

  async goToStats(): Promise<void> {
    await this.goto('/author/stats');
    await this.waitForPageLoad();
  }

  async goToIncome(): Promise<void> {
    await this.goto('/author/income');
    await this.waitForPageLoad();
  }

  async openCreateNovelDialog(): Promise<void> {
    await this.createNovelBtn.click();
    await this.page.waitForTimeout(500);
  }

  async createNovel(title: string, category: string, description: string, price: number = 0): Promise<void> {
    await this.openCreateNovelDialog();
    await this.novelTitleInput.fill(title);
    await this.novelCategorySelect.click();
    const categoryOption = this.page.locator(`.el-select-dropdown__item:has-text("${category}")`).first();
    await categoryOption.click();
    await this.novelDescInput.fill(description);
    if (price > 0) {
      await this.novelPriceInput.fill(price.toString());
    }
    await this.novelSubmitBtn.click();
    await this.page.waitForTimeout(1500);
  }

  async openChapterDialog(novelIndex: number = 0): Promise<void> {
    const addChapterBtn = this.page.locator('.novel-item .add-chapter-btn, button:has-text("添加章节"), button:has-text("发布章节")').nth(novelIndex);
    await addChapterBtn.click();
    await this.page.waitForTimeout(500);
  }

  async createChapter(title: string, content: string, novelIndex: number = 0): Promise<void> {
    await this.openChapterDialog(novelIndex);
    await this.chapterTitleInput.fill(title);
    await this.chapterContentInput.fill(content);
    await this.chapterSubmitBtn.click();
    await this.page.waitForTimeout(1500);
  }

  async submitAuthorApply(penName: string, realName: string, idCard: string, reason: string): Promise<void> {
    await this.penNameInput.fill(penName);
    await this.realNameInput.fill(realName);
    await this.idCardInput.fill(idCard);
    await this.reasonInput.fill(reason);
    await this.applySubmitBtn.click();
    await this.page.waitForTimeout(1500);
  }

  async getNovelCount(): Promise<number> {
    return this.novelItems.count();
  }

  async assertAuthorCenterVisible(): Promise<void> {
    await this.assertUrlContains('author');
    await expect(this.welcomeTitle).toBeVisible({ timeout: 15000 });
  }
}
