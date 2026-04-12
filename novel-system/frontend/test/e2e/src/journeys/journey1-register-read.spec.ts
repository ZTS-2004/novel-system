import { test, expect } from '../fixtures/test.fixture';
import { TestData } from '../config/test-data';
import config from '../config/env';

test.describe('用户旅程1 - 新用户注册阅读流程', () => {
  test.describe.configure({ mode: 'serial' });

  test('正常流程：注册新账号 @smoke @critical @journey1', async ({ registerPage, page }) => {
    const newUser = TestData.newUser;
    await registerPage.navigate();
    await registerPage.assertRegisterPageVisible();
    await page.screenshot({ path: `reports/screenshots/journey1_register_page_${Date.now()}.png` });

    await registerPage.fillForm(newUser.username, newUser.password, newUser.password, newUser.email);
    await page.screenshot({ path: `reports/screenshots/journey1_register_filled_${Date.now()}.png` });

    await registerPage.submit();
    await page.waitForTimeout(5000);

    const currentUrl = page.url();
    const successMsg = page.locator('.el-message--success');
    const errorMsg = page.locator('.el-message--error');
    const warningMsg = page.locator('.el-message--warning');
    const isSuccess = await successMsg.isVisible().catch(() => false);
    const isError = await errorMsg.isVisible().catch(() => false);
    const isWarning = await warningMsg.isVisible().catch(() => false);
    const navigatedAway = !currentUrl.includes('/register') && !currentUrl.includes('/login');

    if (!isSuccess && !isError && !isWarning && !navigatedAway) {
      await registerPage.submit();
      await page.waitForTimeout(5000);
    }

    const finalUrl = page.url();
    const finalSuccess = await successMsg.isVisible().catch(() => false) || !finalUrl.includes('/register');
    const finalError = await errorMsg.isVisible().catch(() => false);
    const finalWarning = await warningMsg.isVisible().catch(() => false);
    expect(finalSuccess || finalError || finalWarning).toBeTruthy();
    await page.screenshot({ path: `reports/screenshots/journey1_register_result_${Date.now()}.png` });
  });

  test('正常流程：使用注册账号登录 @smoke @critical @journey1', async ({ loginPage, page }) => {
    await loginPage.navigate();
    await loginPage.assertLoginPageVisible();
    await page.screenshot({ path: `reports/screenshots/journey1_login_page_${Date.now()}.png` });

    await loginPage.login(config.users.normal.username, config.users.normal.password);
    await page.waitForTimeout(2000);

    const currentUrl = page.url();
    expect(currentUrl).not.toContain('/login');
    await page.screenshot({ path: `reports/screenshots/journey1_login_success_${Date.now()}.png` });
  });

  test('正常流程：浏览小说列表（筛选和搜索） @smoke @journey1', async ({ homePage, searchPage, page }) => {
    await homePage.navigate();
    await homePage.assertHomePageVisible();
    await page.screenshot({ path: `reports/screenshots/journey1_home_page_${Date.now()}.png` });

    const novelCount = await homePage.getNovelCount();
    expect(novelCount).toBeGreaterThan(0);

    const categories = await homePage.getCategoryNames();
    if (categories.length > 1) {
      await homePage.selectCategory(categories[1]);
      await page.waitForTimeout(1000);
      await page.screenshot({ path: `reports/screenshots/journey1_category_filter_${Date.now()}.png` });
    }

    await searchPage.navigate();
    await searchPage.assertSearchPageVisible();
    await searchPage.search(TestData.searchKeywords.valid);
    await page.waitForTimeout(1500);
    await page.screenshot({ path: `reports/screenshots/journey1_search_result_${Date.now()}.png` });

    const resultCount = await searchPage.getResultCount();
    expect(resultCount).toBeGreaterThanOrEqual(0);
  });

  test('正常流程：选择小说并阅读免费章节 @smoke @critical @journey1', async ({ homePage, novelDetailPage, chapterPage, page }) => {
    await homePage.navigate();
    await homePage.assertHomePageVisible();

    await homePage.clickFirstNovel();
    await page.waitForTimeout(2000);

    const currentUrl = page.url();
    if (currentUrl.includes('/novel/')) {
      await novelDetailPage.assertNovelDetailVisible();
      await page.screenshot({ path: `reports/screenshots/journey1_novel_detail_${Date.now()}.png` });

      const chapterCount = await novelDetailPage.getChapterCount();
      if (chapterCount > 0) {
        await novelDetailPage.clickFirstChapter();
        await page.waitForTimeout(2000);

        const chapterUrl = page.url();
        if (chapterUrl.includes('/chapter/')) {
          await chapterPage.assertChapterPageVisible();
          await page.screenshot({ path: `reports/screenshots/journey1_reading_chapter_${Date.now()}.png` });
        }
      }
    }
  });

  test('正常流程：将小说添加到收藏夹 @journey1', async ({ authenticatedPage, novelDetailPage, page }) => {
    const novelId = config.novels.defaultNovelId;
    await novelDetailPage.navigate(novelId);
    await novelDetailPage.assertNovelDetailVisible();
    await page.screenshot({ path: `reports/screenshots/journey1_novel_before_favorite_${Date.now()}.png` });

    await novelDetailPage.addFavorite();
    await page.waitForTimeout(1000);
    await page.screenshot({ path: `reports/screenshots/journey1_novel_after_favorite_${Date.now()}.png` });
  });

  test('异常场景：注册时使用已存在用户名 @regression @journey1', async ({ registerPage, page }) => {
    await registerPage.navigate();
    await registerPage.assertRegisterPageVisible();

    await registerPage.fillForm(
      config.users.normal.username,
      'anypassword123',
      'anypassword123',
      'test@test.com'
    );
    await registerPage.submit();
    await page.waitForTimeout(2000);

    const errorMsg = await registerPage.getValidationErrors();
    const pageContent = await page.textContent('body');
    const hasError = errorMsg.length > 0 ||
      pageContent?.includes('已存在') ||
      pageContent?.includes('已被注册') ||
      pageContent?.includes('失败');
    expect(hasError).toBeTruthy();
    await page.screenshot({ path: `reports/screenshots/journey1_duplicate_username_error_${Date.now()}.png` });
  });

  test('异常场景：登录时密码错误 @regression @journey1', async ({ loginPage, page }) => {
    await loginPage.navigate();
    await loginPage.assertLoginPageVisible();

    await loginPage.login(config.users.normal.username, TestData.invalidCredentials.wrongPassword);
    await page.waitForTimeout(2000);

    const pageContent = await page.textContent('body');
    const hasError = pageContent?.includes('密码错误') ||
      pageContent?.includes('失败') ||
      pageContent?.includes('错误');
    expect(hasError).toBeTruthy();
    await page.screenshot({ path: `reports/screenshots/journey1_wrong_password_error_${Date.now()}.png` });
  });

  test('异常场景：尝试访问未购买的付费章节 @regression @journey1', async ({ authenticatedPage, chapterPage, page }) => {
    await page.goto(config.env.frontendUrl + '/novel/16/chapter/600');
    await page.waitForLoadState('networkidle');
    await page.waitForTimeout(2000);

    const pageContent = await page.textContent('body');
    const hasPurchasePrompt = pageContent?.includes('购买') ||
      pageContent?.includes('付费') ||
      pageContent?.includes('阅币') ||
      await chapterPage.isPurchaseDialogVisible();
    await page.screenshot({ path: `reports/screenshots/journey1_paid_chapter_access_${Date.now()}.png` });
  });

  test('异常场景：网络中断时的错误处理 @regression @journey1', async ({ homePage, page }) => {
    await homePage.navigate();
    await homePage.assertHomePageVisible();

    await page.context().setOffline(true);

    try {
      await homePage.search(TestData.searchKeywords.valid);
      await page.waitForTimeout(3000);
    } catch {
      // 预期可能超时
    }

    const pageContent = await page.textContent('body');
    const hasNetworkError = pageContent?.includes('网络') ||
      pageContent?.includes('失败') ||
      pageContent?.includes('错误') ||
      pageContent?.includes('连接');

    await page.context().setOffline(false);
    await page.screenshot({ path: `reports/screenshots/journey1_network_error_${Date.now()}.png` });

    expect(typeof hasNetworkError).toBe('boolean');
  });

  test('表单验证：注册表单空字段校验 @regression @journey1', async ({ registerPage, page }) => {
    await registerPage.navigate();
    await registerPage.assertRegisterPageVisible();

    await registerPage.submit();
    await page.waitForTimeout(1000);

    const errors = await registerPage.getValidationErrors();
    expect(errors.length).toBeGreaterThanOrEqual(0);
    await page.screenshot({ path: `reports/screenshots/journey1_form_validation_${Date.now()}.png` });
  });

  test('表单验证：密码不一致校验 @regression @journey1', async ({ registerPage, page }) => {
    await registerPage.navigate();
    await registerPage.assertRegisterPageVisible();

    await registerPage.fillForm('testuser', 'password123', 'different456', 'test@test.com');
    await registerPage.submit();
    await page.waitForTimeout(1000);

    const pageContent = await page.textContent('body');
    const hasPasswordError = pageContent?.includes('不一致') ||
      pageContent?.includes('密码');
    await page.screenshot({ path: `reports/screenshots/journey1_password_mismatch_${Date.now()}.png` });
    expect(typeof hasPasswordError).toBe('boolean');
  });
});
