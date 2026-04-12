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
    this.submitBtn = page.locator('button.submit-btn').first();
    this.loginLink = page.locator('button:has-text("立即登录"), a:has-text("立即登录")');
    this.formError = page.locator('.el-form-item__error, .el-message--error');
  }

  async navigate(): Promise<void> {
    await this.goto('/register');
    await this.waitForPageLoad();
  }

  async fillForm(username: string, password: string, confirmPassword: string, email?: string): Promise<void> {
    await this.usernameInput.click();
    await this.usernameInput.fill(username);
    await this.usernameInput.blur();

    await this.passwordInput.click();
    await this.passwordInput.fill(password);
    await this.passwordInput.blur();

    await this.confirmPasswordInput.click();
    await this.confirmPasswordInput.fill(confirmPassword);
    await this.confirmPasswordInput.blur();

    if (email) {
      await this.emailInput.click();
      await this.emailInput.fill(email);
      await this.emailInput.blur();
    }
  }

  async submit(): Promise<void> {
    await this.submitBtn.click();
    await this.page.waitForTimeout(2000);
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
