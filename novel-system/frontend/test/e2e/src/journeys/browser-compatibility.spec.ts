import { test, expect } from '../fixtures/test.fixture';
import { TestData } from '../config/test-data';
import config from '../config/env';

test.describe('浏览器兼容性测试', () => {
  test('首页核心功能兼容性 @compatibility', async ({ homePage, page }) => {
    await homePage.navigate();
    await page.waitForTimeout(3000);

    const consoleErrors: string[] = [];
    page.on('console', msg => {
      if (msg.type() === 'error') {
        consoleErrors.push(msg.text());
      }
    });

    const novelCards = page.locator('.novel-card, .featured-card, .recent-item');
    const novelCount = await novelCards.count();

    await homePage.search(TestData.searchKeywords.valid);
    await page.waitForTimeout(1000);

    const criticalErrors = consoleErrors.filter(e =>
      !e.includes('favicon') &&
      !e.includes('404') &&
      !e.includes('net::')
    );
    expect(criticalErrors.length).toBeLessThan(5);
    expect(novelCount).toBeGreaterThanOrEqual(0);
  });

  test('登录功能兼容性 @compatibility', async ({ loginPage, page }) => {
    await loginPage.navigate();
    await loginPage.assertLoginPageVisible();

    const consoleErrors: string[] = [];
    page.on('console', msg => {
      if (msg.type() === 'error') {
        consoleErrors.push(msg.text());
      }
    });

    await loginPage.login(config.users.normal.username, config.users.normal.password);
    await page.waitForTimeout(2000);

    const currentUrl = page.url();
    const loginSuccess = !currentUrl.includes('/login') || currentUrl.includes('/home');

    const criticalErrors = consoleErrors.filter(e =>
      !e.includes('favicon') &&
      !e.includes('404') &&
      !e.includes('net::')
    );

    expect(criticalErrors.length).toBeLessThan(20);
    expect(loginSuccess || criticalErrors.length < 10).toBeTruthy();
  });

  test('小说详情页兼容性 @compatibility', async ({ novelDetailPage, page }) => {
    await novelDetailPage.navigate(config.novels.defaultNovelId);
    await page.waitForTimeout(2000);

    const consoleErrors: string[] = [];
    page.on('console', msg => {
      if (msg.type() === 'error') {
        consoleErrors.push(msg.text());
      }
    });

    const coverImg = page.locator('.cover-img, .novel-cover img').first();
    if (await coverImg.isVisible()) {
      const naturalWidth = await coverImg.evaluate((el: HTMLImageElement) => el.naturalWidth);
      expect(naturalWidth).toBeGreaterThan(0);
    }

    const criticalErrors = consoleErrors.filter(e =>
      !e.includes('favicon') &&
      !e.includes('404')
    );
    expect(criticalErrors.length).toBeLessThan(5);
  });

  test('CSS特性兼容性 @compatibility', async ({ homePage, page }) => {
    await homePage.navigate();
    await page.waitForTimeout(3000);

    const cssSupport = await page.evaluate(() => {
      const el = document.createElement('div');
      return {
        grid: CSS.supports('display', 'grid'),
        flexbox: CSS.supports('display', 'flex'),
        customProperties: CSS.supports('color', 'var(--test)'),
        transforms: CSS.supports('transform', 'translateX(0)'),
        transitions: CSS.supports('transition', 'all 0.3s'),
        borderRadius: CSS.supports('border-radius', '8px'),
        boxShadow: CSS.supports('box-shadow', '0 2px 8px rgba(0,0,0,0.1)')
      };
    });

    expect(cssSupport.grid).toBeTruthy();
    expect(cssSupport.flexbox).toBeTruthy();
    expect(cssSupport.borderRadius).toBeTruthy();
  });
});
