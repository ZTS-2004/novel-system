import { test, expect } from '../fixtures/test.fixture';
import { TestData } from '../config/test-data';
import config from '../config/env';

test.describe('响应式布局测试 - 移动端', () => {
  test.use({ viewport: config.viewports.mobile });

  test('移动端首页布局 @responsive @mobile', async ({ homePage, page }) => {
    await homePage.navigate();
    await homePage.assertHomePageVisible();
    await page.screenshot({ path: `reports/screenshots/mobile_home_${Date.now()}.png`, fullPage: true });

    const bodyWidth = await page.evaluate(() => document.body.clientWidth);
    expect(bodyWidth).toBeLessThanOrEqual(config.viewports.mobile.width + 50);
  });

  test('移动端登录页布局 @responsive @mobile', async ({ loginPage, page }) => {
    await loginPage.navigate();
    await loginPage.assertLoginPageVisible();
    await page.screenshot({ path: `reports/screenshots/mobile_login_${Date.now()}.png`, fullPage: true });
  });

  test('移动端小说详情页布局 @responsive @mobile', async ({ novelDetailPage, page }) => {
    await novelDetailPage.navigate(config.novels.defaultNovelId);
    await page.waitForTimeout(2000);
    await page.screenshot({ path: `reports/screenshots/mobile_novel_detail_${Date.now()}.png`, fullPage: true });
  });

  test('移动端搜索页布局 @responsive @mobile', async ({ searchPage, page }) => {
    await searchPage.navigate();
    await searchPage.search(TestData.searchKeywords.valid);
    await page.screenshot({ path: `reports/screenshots/mobile_search_${Date.now()}.png`, fullPage: true });
  });
});

test.describe('响应式布局测试 - 平板', () => {
  test.use({ viewport: config.viewports.tablet });

  test('平板首页布局 @responsive @tablet', async ({ homePage, page }) => {
    await homePage.navigate();
    await homePage.assertHomePageVisible();
    await page.screenshot({ path: `reports/screenshots/tablet_home_${Date.now()}.png`, fullPage: true });
  });

  test('平板小说详情页布局 @responsive @tablet', async ({ novelDetailPage, page }) => {
    await novelDetailPage.navigate(config.novels.defaultNovelId);
    await page.waitForTimeout(2000);
    await page.screenshot({ path: `reports/screenshots/tablet_novel_detail_${Date.now()}.png`, fullPage: true });
  });
});

test.describe('响应式布局测试 - 桌面端', () => {
  test.use({ viewport: config.viewports.desktop });

  test('桌面端首页布局 @responsive @desktop', async ({ homePage, page }) => {
    await homePage.navigate();
    await homePage.assertHomePageVisible();
    await page.screenshot({ path: `reports/screenshots/desktop_home_${Date.now()}.png`, fullPage: true });
  });

  test('桌面端管理后台布局 @responsive @desktop', async ({ adminAuthenticatedPage, page }) => {
    await page.goto(config.env.frontendUrl + '/admin/dashboard');
    await page.waitForLoadState('networkidle');
    await page.waitForTimeout(2000);
    await page.screenshot({ path: `reports/screenshots/desktop_admin_${Date.now()}.png`, fullPage: true });
  });
});
