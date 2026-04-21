import { Page, Locator, expect } from '@playwright/test';
import { BasePage } from './BasePage';

export class LoginPage extends BasePage {
  readonly usernameInput: Locator;
  readonly passwordInput: Locator;
  readonly confirmPasswordInput: Locator;
  readonly emailInput: Locator;
  readonly submitBtn: Locator;
  readonly loginTab: Locator;
  readonly registerTab: Locator;
  readonly passwordToggle: Locator;
  readonly footerLink: Locator;
  readonly brandLogo: Locator;

  constructor(page: Page) {
    super(page);
    this.usernameInput = page.locator('input[placeholder="请输入用户名"]').first();
    this.passwordInput = page.locator('input[placeholder="请输入密码"]').first();
    this.confirmPasswordInput = page.locator('input[placeholder="请再次输入密码"], input[placeholder="请确认密码"]').first();
    this.emailInput = page.locator('input[placeholder="请输入邮箱地址"], input[placeholder="请输入邮箱（选填）"]').first();
    this.submitBtn = page.locator('button:has-text("登录"):not(.tab-btn), button.submit-btn').first();
    this.loginTab = page.locator('.tab-btn:has-text("登录"), button:has-text("登录")').first();
    this.registerTab = page.locator('.tab-btn:has-text("注册"), button:has-text("注册")').first();
    this.passwordToggle = page.locator('.input-toggle').first();
    this.footerLink = page.locator('.footer-link').first();
    this.brandLogo = page.locator('.brand-logo, .logo').first();
  }

  async navigate(): Promise<void> {
    await this.goto('/login');
    await this.waitForPageLoad();
  }

  async switchToLogin(): Promise<void> {
    if (await this.loginTab.isVisible()) {
      await this.loginTab.click();
    }
  }

  async switchToRegister(): Promise<void> {
    if (await this.registerTab.isVisible()) {
      await this.registerTab.click();
    } else {
      await this.goto('/register');
      await this.waitForPageLoad();
    }
  }

  async login(username: string, password: string): Promise<void> {
    await this.navigate();
    await this.page.waitForTimeout(500);

    const usernameField = this.page.locator('input[placeholder="请输入用户名"]').first();
    const passwordField = this.page.locator('input[placeholder="请输入密码"]').first();

    await usernameField.click();
    await usernameField.clear();
    await usernameField.pressSequentially(username, { delay: 30 });
    await usernameField.blur();

    await passwordField.click();
    await passwordField.clear();
    await passwordField.pressSequentially(password, { delay: 30 });
    await passwordField.blur();

    await this.page.waitForTimeout(300);
    const submitBtn = this.page.locator('button:has-text("登录"):not(.tab-btn)').first();
    await submitBtn.click();
    await this.page.waitForTimeout(3000);
  }

  async register(username: string, password: string, email?: string): Promise<void> {
    await this.goto('/register');
    await this.waitForPageLoad();
    await this.page.waitForTimeout(500);
    const usernameField = this.page.locator('input[placeholder="请输入用户名"]').first();
    const passwordField = this.page.locator('input[placeholder="请输入密码"]').first();
    const confirmField = this.page.locator('input[placeholder="请确认密码"]').first();
    await usernameField.fill(username);
    await passwordField.fill(password);
    await confirmField.fill(password);
    if (email) {
      const emailField = this.page.locator('input[placeholder*="邮箱"]').first();
      await emailField.fill(email);
    }
    const registerBtn = this.page.locator('button:has-text("立即注册")').first();
    await registerBtn.click();
    await this.page.waitForTimeout(2000);
  }

  async getErrorMessage(): Promise<string | null> {
    const elMessage = this.page.locator('.el-message--error, .el-message');
    if (await elMessage.isVisible()) {
      return elMessage.textContent();
    }
    return null;
  }

  async getSuccessMessage(): Promise<string | null> {
    const elMessage = this.page.locator('.el-message--success');
    if (await elMessage.isVisible()) {
      return elMessage.textContent();
    }
    return null;
  }

  async assertLoginPageVisible(): Promise<void> {
    await this.assertUrlContains('login');
    await expect(this.usernameInput).toBeVisible({ timeout: 10000 });
  }

  async assertRegisterPageVisible(): Promise<void> {
    await this.assertUrlContains('register');
  }
}
