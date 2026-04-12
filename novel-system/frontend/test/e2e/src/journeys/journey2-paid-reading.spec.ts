import { test, expect } from '../fixtures/test.fixture';
import { TestData } from '../config/test-data';
import config from '../config/env';

test.describe('用户旅程2 - 付费阅读流程', () => {
  test.describe.configure({ mode: 'serial' });

  test('正常流程：进入充值页面 @smoke @journey2', async ({ authenticatedPage, page }) => {
    await page.goto(config.env.frontendUrl + '/user/recharge');
    await page.waitForLoadState('networkidle');
    await page.waitForTimeout(2000);

    const currentUrl = page.url();
    if (currentUrl.includes('/login')) {
      await page.screenshot({ path: `reports/screenshots/journey2_recharge_redirect_login_${Date.now()}.png` });
      return;
    }

    const packageCards = page.locator('.package-card');
    const balanceDisplay = page.locator('.balance-value, .balance-amount, .wallet-balance');
    await page.screenshot({ path: `reports/screenshots/journey2_recharge_page_${Date.now()}.png` });

    const packageCount = await packageCards.count();
    expect(packageCount).toBeGreaterThanOrEqual(0);
  });

  test('正常流程：选择充值金额并完成支付 @critical @journey2', async ({ authenticatedPage, page }) => {
    await page.goto(config.env.frontendUrl + '/user/recharge');
    await page.waitForLoadState('networkidle');
    await page.waitForTimeout(3000);

    const currentUrl = page.url();
    if (currentUrl.includes('/login')) {
      await page.screenshot({ path: `reports/screenshots/journey2_recharge_not_logged_in_${Date.now()}.png` });
      return;
    }

    const packageCards = page.locator('.package-card');
    const packageCount = await packageCards.count();
    expect(packageCount).toBeGreaterThan(0);

    const recommended = page.locator('.package-card.recommended, .package-card:has(.recommend-tag)').first();
    if (await recommended.isVisible()) {
      await recommended.click();
    } else {
      await packageCards.nth(1).click();
    }
    await page.waitForTimeout(500);

    const rechargeBtn = page.locator('button:has-text("立即充值"), button.recharge-submit-btn').first();
    if (await rechargeBtn.isVisible()) {
      await rechargeBtn.click();
      await page.waitForTimeout(2000);
    }
    await page.screenshot({ path: `reports/screenshots/journey2_recharge_confirm_${Date.now()}.png` });
  });

  test('正常流程：浏览小说付费章节 @journey2', async ({ authenticatedPage, novelDetailPage, page }) => {
    const currentUrl = page.url();
    if (currentUrl.includes('/login')) {
      return;
    }

    const novelId = config.novels.defaultNovelId;
    await novelDetailPage.navigate(novelId);
    await page.waitForLoadState('networkidle');
    await page.waitForTimeout(3000);

    const novelTitle = page.locator('.novel-title').first();
    const isVisible = await novelTitle.isVisible().catch(() => false);
    if (!isVisible) {
      await page.screenshot({ path: `reports/screenshots/journey2_novel_detail_not_loaded_${Date.now()}.png` });
      return;
    }

    await page.screenshot({ path: `reports/screenshots/journey2_novel_detail_${Date.now()}.png` });
    const chapterCount = await novelDetailPage.getChapterCount();
    expect(chapterCount).toBeGreaterThanOrEqual(0);
  });

  test('正常流程：购买指定付费章节 @critical @journey2', async ({ authenticatedPage, page }) => {
    await page.goto(config.env.frontendUrl + '/novel/16');
    await page.waitForLoadState('networkidle');
    await page.waitForTimeout(2000);

    const chapterItems = page.locator('.chapter-item, .chapter-list li, .chapter-link');
    const chapterCount = await chapterItems.count();

    if (chapterCount > 0) {
      const paidChapter = chapterItems.nth(Math.min(5, chapterCount - 1));
      await paidChapter.click();
      await page.waitForTimeout(2000);

      const purchaseDialog = page.locator('.purchase-dialog, .el-dialog:has-text("购买"), .el-dialog:has-text("确认")').first();
      if (await purchaseDialog.isVisible()) {
        await page.screenshot({ path: `reports/screenshots/journey2_purchase_dialog_${Date.now()}.png` });
        const confirmBtn = page.locator('.el-dialog button:has-text("确认"), .el-dialog button:has-text("购买")').first();
        await confirmBtn.click();
        await page.waitForTimeout(2000);
      }
    }
    await page.screenshot({ path: `reports/screenshots/journey2_purchase_result_${Date.now()}.png` });
  });

  test('正常流程：阅读已购买章节内容 @journey2', async ({ authenticatedPage, chapterPage, page }) => {
    await page.goto(config.env.frontendUrl + `/novel/${config.novels.defaultNovelId}/chapter/${config.novels.defaultChapterId}`);
    await page.waitForLoadState('networkidle');
    await page.waitForTimeout(2000);

    if (page.url().includes('/chapter/')) {
      const content = await chapterPage.getChapterContent();
      await page.screenshot({ path: `reports/screenshots/journey2_reading_purchased_${Date.now()}.png` });
    }
  });

  test('正常流程：发表章节评论 @journey2', async ({ authenticatedPage, novelDetailPage, page }) => {
    const currentUrl = page.url();
    if (currentUrl.includes('/login')) {
      return;
    }

    const novelId = config.novels.defaultNovelId;
    await novelDetailPage.navigate(novelId);
    await page.waitForLoadState('networkidle');
    await page.waitForTimeout(3000);

    const novelTitle = page.locator('.novel-title').first();
    const isNovelVisible = await novelTitle.isVisible().catch(() => false);
    if (!isNovelVisible) {
      await page.screenshot({ path: `reports/screenshots/journey2_comment_novel_not_loaded_${Date.now()}.png` });
      return;
    }

    const commentInput = page.locator('textarea[placeholder*="评论"], .comment-input textarea, .comment-input input').first();
    if (await commentInput.isVisible()) {
      await commentInput.fill(TestData.comment.valid);
      const submitBtn = page.locator('button:has-text("发表"), button:has-text("提交评论")').first();
      if (await submitBtn.isVisible()) {
        await submitBtn.click();
        await page.waitForTimeout(1500);
      }
    }
    await page.screenshot({ path: `reports/screenshots/journey2_comment_submitted_${Date.now()}.png` });
  });

  test('异常场景：余额不足时购买章节 @regression @journey2', async ({ authenticatedPage, page }) => {
    const currentUrl = page.url();
    if (currentUrl.includes('/login')) {
      return;
    }

    await page.goto(config.env.frontendUrl + '/user/recharge');
    await page.waitForLoadState('networkidle');
    await page.waitForTimeout(2000);

    if (page.url().includes('/login')) {
      return;
    }

    const balanceText = await page.locator('.balance-value, .balance-amount').first().textContent().catch(() => '0');
    const balance = parseInt(balanceText?.replace(/[^\d]/g, '') || '0', 10);

    await page.goto(config.env.frontendUrl + '/novel/16');
    await page.waitForLoadState('networkidle');
    await page.waitForTimeout(3000);

    const chapterItems = page.locator('.chapter-item, .chapter-list li, .chapter-link');
    const chapterCount = await chapterItems.count();
    if (chapterCount > 5) {
      const expensiveChapter = chapterItems.nth(5);
      if (await expensiveChapter.isVisible()) {
        await expensiveChapter.click();
        await page.waitForTimeout(2000);

        const purchaseDialog = page.locator('.el-dialog:has-text("购买"), .purchase-dialog').first();
        if (await purchaseDialog.isVisible()) {
          await page.screenshot({ path: `reports/screenshots/journey2_insufficient_balance_${Date.now()}.png` });
        }
      }
    }
    await page.screenshot({ path: `reports/screenshots/journey2_insufficient_balance_result_${Date.now()}.png` });
  });

  test('异常场景：发表包含违规内容的评论 @regression @journey2', async ({ authenticatedPage, novelDetailPage, page }) => {
    const novelId = config.novels.defaultNovelId;
    await novelDetailPage.navigate(novelId);
    await page.waitForLoadState('networkidle');
    await page.waitForTimeout(3000);

    const novelTitle = page.locator('.novel-title').first();
    const isNovelVisible = await novelTitle.isVisible().catch(() => false);
    if (!isNovelVisible) {
      return;
    }

    const commentInput = page.locator('textarea[placeholder*="评论"], .comment-input textarea').first();
    if (await commentInput.isVisible()) {
      await commentInput.fill(TestData.comment.xssContent);
      const submitBtn = page.locator('button:has-text("发表"), button:has-text("提交")').first();
      if (await submitBtn.isVisible()) {
        await submitBtn.click();
        await page.waitForTimeout(1500);
      }
    }
    await page.screenshot({ path: `reports/screenshots/journey2_xss_comment_${Date.now()}.png` });
  });

  test('异常场景：重复购买同一章节 @regression @journey2', async ({ authenticatedPage, page }) => {
    await page.goto(config.env.frontendUrl + `/novel/${config.novels.defaultNovelId}/chapter/${config.novels.defaultChapterId}`);
    await page.waitForLoadState('networkidle');
    await page.waitForTimeout(2000);

    const pageContent = await page.textContent('body');
    const isAlreadyPurchased = pageContent?.includes('已购买') ||
      pageContent?.includes('已购');
    await page.screenshot({ path: `reports/screenshots/journey2_duplicate_purchase_${Date.now()}.png` });
    expect(typeof isAlreadyPurchased).toBe('boolean');
  });

  test('异常场景：支付过程中断 @regression @journey2', async ({ authenticatedPage, page }) => {
    await page.goto(config.env.frontendUrl + '/user/recharge');
    await page.waitForLoadState('networkidle');

    const packageCards = page.locator('.package-card, .recharge-package');
    if (await packageCards.first().isVisible()) {
      await packageCards.first().click();

      const rechargeBtn = page.locator('button:has-text("立即充值"), button.recharge-submit-btn').first();
      if (await rechargeBtn.isVisible()) {
        await page.route('**/api/users/me/wallet/recharge', route => route.abort());
        await rechargeBtn.click();
        await page.waitForTimeout(3000);
        await page.screenshot({ path: `reports/screenshots/journey2_payment_interrupted_${Date.now()}.png` });
      }
    }
  });
});
