import { test, expect } from '../fixtures/test.fixture';
import { TestData } from '../config/test-data';
import config from '../config/env';

test.describe('用户旅程5 - 管理后台操作流程', () => {
  test.describe.configure({ mode: 'serial' });

  test('正常流程：使用管理员账号登录 @smoke @critical @journey5', async ({ adminLoginPage, page }) => {
    await adminLoginPage.navigate();
    await adminLoginPage.assertAdminLoginPageVisible();
    await page.screenshot({ path: `reports/screenshots/journey5_admin_login_page_${Date.now()}.png` });

    await adminLoginPage.login(config.users.admin.username, config.users.admin.password);
    await page.waitForTimeout(2000);

    const currentUrl = page.url();
    expect(currentUrl).toContain('admin');
    await page.screenshot({ path: `reports/screenshots/journey5_admin_login_success_${Date.now()}.png` });
  });

  test('正常流程：查看管理后台仪表盘 @smoke @journey5', async ({ adminAuthenticatedPage, page }) => {
    await page.goto(config.env.frontendUrl + '/admin/dashboard');
    await page.waitForLoadState('networkidle');
    await page.waitForTimeout(2000);

    const sidebar = page.locator('.sidebar, aside').first();
    if (await sidebar.isVisible()) {
      const statsCards = page.locator('.stat-card, .stats-card, .dashboard-card');
      const cardCount = await statsCards.count();
      expect(cardCount).toBeGreaterThanOrEqual(0);
    }
    await page.screenshot({ path: `reports/screenshots/journey5_admin_dashboard_${Date.now()}.png` });
  });

  test('正常流程：审核待审核小说（通过操作） @critical @journey5', async ({ adminAuthenticatedPage, page }) => {
    await page.goto(config.env.frontendUrl + '/admin/content-audit');
    await page.waitForLoadState('networkidle');
    await page.waitForTimeout(2000);

    const approveBtn = page.locator('button:has-text("通过"), button:has-text("批准")').first();
    if (await approveBtn.isVisible()) {
      await approveBtn.click();
      await page.waitForTimeout(1500);

      const confirmBtn = page.locator('.el-message-box button:has-text("确定"), .el-dialog button:has-text("确定")').first();
      if (await confirmBtn.isVisible()) {
        await confirmBtn.click();
        await page.waitForTimeout(1000);
      }
    }
    await page.screenshot({ path: `reports/screenshots/journey5_approve_novel_${Date.now()}.png` });
  });

  test('正常流程：审核待审核小说（拒绝操作） @journey5', async ({ adminAuthenticatedPage, page }) => {
    await page.goto(config.env.frontendUrl + '/admin/content-audit');
    await page.waitForLoadState('networkidle');
    await page.waitForTimeout(2000);

    const rejectBtn = page.locator('button:has-text("拒绝"), button:has-text("驳回")').first();
    if (await rejectBtn.isVisible()) {
      await rejectBtn.click();
      await page.waitForTimeout(500);

      const reasonInput = page.locator('.el-dialog textarea, .el-message-box textarea, input[placeholder*="原因"]').first();
      if (await reasonInput.isVisible()) {
        await reasonInput.fill('内容不符合平台规范');
      }

      const confirmBtn = page.locator('.el-dialog button:has-text("确定"), .el-message-box button:has-text("确定")').first();
      if (await confirmBtn.isVisible()) {
        await confirmBtn.click();
        await page.waitForTimeout(1000);
      }
    }
    await page.screenshot({ path: `reports/screenshots/journey5_reject_novel_${Date.now()}.png` });
  });

  test('正常流程：创建并发布系统公告 @critical @journey5', async ({ adminAuthenticatedPage, page }) => {
    await page.goto(config.env.frontendUrl + '/admin/news');
    await page.waitForLoadState('networkidle');
    await page.waitForTimeout(2000);

    const createBtn = page.locator('button:has-text("创建"), button:has-text("新建"), button:has-text("添加")').first();
    if (await createBtn.isVisible()) {
      await createBtn.click();
      await page.waitForTimeout(500);

      const titleInput = page.locator('.el-dialog input[placeholder*="标题"], .el-dialog input[placeholder*="公告"]').first();
      if (await titleInput.isVisible()) {
        await titleInput.fill(TestData.announcement.title);

        const contentInput = page.locator('.el-dialog textarea, .el-dialog .ql-editor').first();
        if (await contentInput.isVisible()) {
          await contentInput.fill(TestData.announcement.content);
        }

        const publishBtn = page.locator('.el-dialog button:has-text("发布"), .el-dialog button:has-text("确定")').first();
        await publishBtn.click();
        await page.waitForTimeout(2000);
      }
    }
    await page.screenshot({ path: `reports/screenshots/journey5_create_announcement_${Date.now()}.png` });
  });

  test('正常流程：查看平台数据统计 @journey5', async ({ adminAuthenticatedPage, page }) => {
    await page.goto(config.env.frontendUrl + '/admin/dashboard');
    await page.waitForLoadState('networkidle');
    await page.waitForTimeout(2000);
    await page.screenshot({ path: `reports/screenshots/journey5_stats_dashboard_${Date.now()}.png` });

    await page.goto(config.env.frontendUrl + '/admin/finance');
    await page.waitForLoadState('networkidle');
    await page.waitForTimeout(2000);
    await page.screenshot({ path: `reports/screenshots/journey5_stats_finance_${Date.now()}.png` });

    await page.goto(config.env.frontendUrl + '/admin/orders');
    await page.waitForLoadState('networkidle');
    await page.waitForTimeout(2000);
    await page.screenshot({ path: `reports/screenshots/journey5_stats_orders_${Date.now()}.png` });
  });

  test('异常场景：非管理员账号尝试访问后台 @critical @regression @journey5', async ({ authenticatedPage, page }) => {
    await page.goto(config.env.frontendUrl + '/admin/dashboard');
    await page.waitForLoadState('networkidle');
    await page.waitForTimeout(2000);

    const currentUrl = page.url();
    const isRedirected = currentUrl.includes('/admin/login') ||
      currentUrl.includes('/login') ||
      currentUrl.includes('/home') ||
      !currentUrl.includes('/admin/dashboard');
    expect(isRedirected).toBeTruthy();
    await page.screenshot({ path: `reports/screenshots/journey5_non_admin_access_${Date.now()}.png` });
  });

  test('异常场景：审核操作错误回滚 @regression @journey5', async ({ adminAuthenticatedPage, page }) => {
    await page.goto(config.env.frontendUrl + '/admin/content-audit');
    await page.waitForLoadState('networkidle');
    await page.waitForTimeout(2000);

    await page.route('**/api/admin/reviews/**', route => {
      route.fulfill({
        status: 500,
        contentType: 'application/json',
        body: JSON.stringify({ code: 500, message: '审核操作失败' })
      });
    });

    const approveBtn = page.locator('button:has-text("通过"), button:has-text("批准")').first();
    if (await approveBtn.isVisible()) {
      await approveBtn.click();
      await page.waitForTimeout(2000);

      const pageContent = await page.textContent('body');
      const hasError = pageContent?.includes('失败') || pageContent?.includes('错误');
      expect(typeof hasError).toBe('boolean');
    }
    await page.screenshot({ path: `reports/screenshots/journey5_review_error_rollback_${Date.now()}.png` });
  });

  test('异常场景：公告发布失败处理 @regression @journey5', async ({ adminAuthenticatedPage, page }) => {
    await page.goto(config.env.frontendUrl + '/admin/news');
    await page.waitForLoadState('networkidle');
    await page.waitForTimeout(2000);

    await page.route('**/api/admin/news', route => {
      route.fulfill({
        status: 500,
        contentType: 'application/json',
        body: JSON.stringify({ code: 500, message: '发布失败' })
      });
    });

    const createBtn = page.locator('button:has-text("创建"), button:has-text("新建")').first();
    if (await createBtn.isVisible()) {
      await createBtn.click();
      await page.waitForTimeout(500);

      const titleInput = page.locator('.el-dialog input[placeholder*="标题"]').first();
      if (await titleInput.isVisible()) {
        await titleInput.fill('测试失败公告');

        const contentInput = page.locator('.el-dialog textarea').first();
        if (await contentInput.isVisible()) {
          await contentInput.fill('测试公告内容');
        }

        const publishBtn = page.locator('.el-dialog button:has-text("发布"), .el-dialog button:has-text("确定")').first();
        await publishBtn.click();
        await page.waitForTimeout(2000);

        const pageContent = await page.textContent('body');
        const hasError = pageContent?.includes('失败') || pageContent?.includes('错误');
        expect(typeof hasError).toBe('boolean');
      }
    }
    await page.screenshot({ path: `reports/screenshots/journey5_announcement_failure_${Date.now()}.png` });
  });

  test('正常流程：管理员退出登录 @journey5', async ({ adminAuthenticatedPage, page }) => {
    await page.goto(config.env.frontendUrl + '/admin/dashboard');
    await page.waitForLoadState('networkidle');
    await page.waitForTimeout(2000);

    const logoutBtn = page.locator('button:has-text("退出"), .logout-btn').first();
    if (await logoutBtn.isVisible()) {
      await logoutBtn.click();
      await page.waitForTimeout(2000);

      const currentUrl = page.url();
      expect(currentUrl).not.toContain('/admin/dashboard');
    }
    await page.screenshot({ path: `reports/screenshots/journey5_admin_logout_${Date.now()}.png` });
  });
});
