import { Page, Locator, expect } from '@playwright/test';
import { BasePage } from './BasePage';

export class AdminLoginPage extends BasePage {
  readonly usernameInput: Locator;
  readonly passwordInput: Locator;
  readonly loginBtn: Locator;
  readonly backToUserLoginBtn: Locator;
  readonly pageTitle: Locator;

  constructor(page: Page) {
    super(page);
    this.usernameInput = page.locator('input[placeholder*="管理员"], input[placeholder*="用户名"]').first();
    this.passwordInput = page.locator('input[type="password"], input[placeholder*="密码"]').first();
    this.loginBtn = page.locator('button:has-text("登录")').first();
    this.backToUserLoginBtn = page.locator('button:has-text("返回用户登录"), a:has-text("返回")').first();
    this.pageTitle = page.locator('h2:has-text("管理员登录")').first();
  }

  async navigate(): Promise<void> {
    await this.goto('/admin/login');
    await this.waitForPageLoad();
  }

  async login(username: string, password: string): Promise<void> {
    await this.navigate();
    await this.usernameInput.fill(username);
    await this.passwordInput.fill(password);
    await this.loginBtn.click();
    await this.page.waitForTimeout(1500);
  }

  async assertAdminLoginPageVisible(): Promise<void> {
    await this.assertUrlContains('admin/login');
    await expect(this.pageTitle).toBeVisible({ timeout: 10000 });
  }
}
