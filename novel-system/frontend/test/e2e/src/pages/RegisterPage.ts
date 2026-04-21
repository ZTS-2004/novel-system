import { Page, Locator, expect } from '@playwright/test';
import { BasePage } from './BasePage';

export class RegisterPage extends BasePage {
  readonly usernameInput: Locator;
  readonly passwordInput: Locator;
  readonly confirmPasswordInput: Locator;
  readonly emailInput: Locator;
  readonly submitBtn: Locator;
  readonly loginLink: Locator;
  readonly formError: Locator;

  constructor(page: Page) {
    super(page);
    this.usernameInput = page.locator('input[placeholder="请输入用户名"]').first();
    this.passwordInput = page.locator('input[placeholder="请输入密码"]').first();
    this.confirmPasswordInput = page.locator('input[placeholder="请确认密码"]').first();
    this.emailInput = page.locator('input[placeholder*="邮箱"]').first();
    this.submitBtn = page.locator('button:has-text("立即注册")').first();
    this.loginLink = page.locator('button:has-text("立即登录"), a:has-text("立即登录")');
    this.formError = page.locator('.el-form-item__error, .el-message--error');
  }

  async navigate(): Promise<void> {
    await this.goto('/register');
    await this.waitForPageLoad();
  }

  async fillForm(username: string, password: string, confirmPassword: string, email?: string): Promise<void> {
    const usernameInput = this.page.locator('input[placeholder="请输入用户名"]').first();
    await usernameInput.click();
    await usernameInput.clear();
    await usernameInput.pressSequentially(username, { delay: 50 });
    await usernameInput.blur();

    const passwordInput = this.page.locator('input[placeholder="请输入密码"]').first();
    await passwordInput.click();
    await passwordInput.clear();
    await passwordInput.pressSequentially(password, { delay: 50 });
    await passwordInput.blur();

    const confirmPasswordInput = this.page.locator('input[placeholder="请确认密码"]').first();
    await confirmPasswordInput.click();
    await confirmPasswordInput.clear();
    await confirmPasswordInput.pressSequentially(confirmPassword, { delay: 50 });
    await confirmPasswordInput.blur();

    if (email) {
      const emailInput = this.page.locator('input[placeholder*="邮箱"]').first();
      await emailInput.click();
      await emailInput.clear();
      await emailInput.pressSequentially(email, { delay: 50 });
      await emailInput.blur();
    }
  }

  async submit(): Promise<void> {
    await this.submitBtn.click();
    await this.page.waitForTimeout(3000);
  }

  async register(username: string, password: string, email?: string): Promise<void> {
    await this.navigate();
    await this.fillForm(username, password, password, email);
    await this.submit();
  }

  async getValidationErrors(): Promise<string[]> {
    const errors = this.page.locator('.el-form-item__error');
    const count = await errors.count();
    const texts: string[] = [];
    for (let i = 0; i < count; i++) {
      const text = await errors.nth(i).textContent();
      if (text) texts.push(text);
    }
    return texts;
  }

  async assertRegisterPageVisible(): Promise<void> {
    await this.assertUrlContains('register');
    await expect(this.submitBtn).toBeVisible({ timeout: 10000 });
  }
}
