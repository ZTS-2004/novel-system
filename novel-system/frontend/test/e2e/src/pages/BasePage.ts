import { Page, Locator, expect } from '@playwright/test';

export abstract class BasePage {
  readonly page: Page;
  readonly baseUrl: string;

  constructor(page: Page) {
    this.page = page;
    this.baseUrl = process.env.FRONTEND_URL || 'http://localhost:5173';
  }

  async goto(path: string): Promise<void> {
    const url = path.startsWith('http') ? path : `${this.baseUrl}${path}`;
    await this.page.goto(url, { waitUntil: 'networkidle' });
  }

  async waitForSelector(selector: string, timeout = 15000): Promise<Locator> {
    const locator = this.page.locator(selector).first();
    await locator.waitFor({ state: 'visible', timeout });
    return locator;
  }

  async clickElement(selector: string, options?: { timeout?: number }): Promise<void> {
    const locator = this.page.locator(selector).first();
    await locator.waitFor({ state: 'visible', timeout: options?.timeout || 10000 });
    await locator.click({ timeout: options?.timeout || 10000 });
  }

  async fillInput(selector: string, value: string): Promise<void> {
    const locator = this.page.locator(selector).first();
    await locator.waitFor({ state: 'visible', timeout: 10000 });
    await locator.fill(value);
  }

  async getText(selector: string): Promise<string | null> {
    const locator = this.page.locator(selector).first();
    if (await locator.isVisible()) {
      return locator.textContent();
    }
    return null;
  }

  async isElementVisible(selector: string, timeout = 5000): Promise<boolean> {
    try {
      const locator = this.page.locator(selector).first();
      await locator.waitFor({ state: 'visible', timeout });
      return true;
    } catch {
      return false;
    }
  }

  async waitForNavigation(callback: () => Promise<void>, timeout = 30000): Promise<void> {
    await Promise.all([
      this.page.waitForURL(/.*/, { timeout, waitUntil: 'networkidle' }),
      callback()
    ]);
  }

  async takeScreenshot(name: string): Promise<Buffer> {
    return this.page.screenshot({ path: `reports/screenshots/${name}_${Date.now()}.png`, fullPage: true });
  }

  async getCurrentUrl(): Promise<string> {
    return this.page.url();
  }

  async getCurrentPath(): Promise<string> {
    const url = this.page.url();
    return url.replace(this.baseUrl, '');
  }

  async waitForApiResponse(urlPattern: string | RegExp, timeout = 15000): Promise<void> {
    await this.page.waitForResponse(
      resp => typeof urlPattern === 'string'
        ? resp.url().includes(urlPattern)
        : urlPattern.test(resp.url()),
      { timeout }
    );
  }

  async dismissDialogIfExists(): Promise<void> {
    this.page.on('dialog', async dialog => {
      await dialog.accept();
    });
  }

  async scrollToElement(selector: string): Promise<void> {
    const locator = this.page.locator(selector).first();
    await locator.scrollIntoViewIfNeeded();
  }

  async pressKey(key: string): Promise<void> {
    await this.page.keyboard.press(key);
  }

  async waitForPageLoad(): Promise<void> {
    await this.page.waitForLoadState('networkidle');
  }

  async reload(): Promise<void> {
    await this.page.reload({ waitUntil: 'networkidle' });
  }

  async assertElementVisible(selector: string, message?: string): Promise<void> {
    await expect(this.page.locator(selector).first()).toBeVisible({ timeout: 10000 });
  }

  async assertElementText(selector: string, expectedText: string): Promise<void> {
    await expect(this.page.locator(selector).first()).toContainText(expectedText);
  }

  async assertUrlContains(pathFragment: string): Promise<void> {
    await expect(this.page).toHaveURL(new RegExp(pathFragment));
  }

  async clearStorage(): Promise<void> {
    await this.page.evaluate(() => {
      localStorage.clear();
      sessionStorage.clear();
    });
  }

  async setToken(token: string): Promise<void> {
    await this.page.evaluate((t) => {
      localStorage.setItem('token', t);
    }, token);
  }

  async setUser(user: Record<string, unknown>): Promise<void> {
    await this.page.evaluate((u) => {
      localStorage.setItem('user', JSON.stringify(u));
    }, user);
  }

  async getToken(): Promise<string | null> {
    return this.page.evaluate(() => localStorage.getItem('token'));
  }

  async getUser(): Promise<Record<string, unknown> | null> {
    const userStr = await this.page.evaluate(() => localStorage.getItem('user'));
    return userStr ? JSON.parse(userStr) : null;
  }

  async logout(): Promise<void> {
    await this.clearStorage();
  }

  async getConsoleErrors(): Promise<string[]> {
    const errors: string[] = [];
    this.page.on('console', msg => {
      if (msg.type() === 'error') {
        errors.push(msg.text());
      }
    });
    return errors;
  }
}
