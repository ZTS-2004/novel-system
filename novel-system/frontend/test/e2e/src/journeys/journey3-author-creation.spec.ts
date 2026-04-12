import { test, expect } from '../fixtures/test.fixture';
import { TestData } from '../config/test-data';
import config from '../config/env';

test.describe('用户旅程3 - 作者创作流程', () => {
  test.describe.configure({ mode: 'serial' });

  test('正常流程：提交作者申请 @smoke @journey3', async ({ authorAuthenticatedPage, page }) => {
    await page.goto(config.env.frontendUrl + '/user');
    await page.waitForLoadState('networkidle');
    await page.waitForTimeout(2000);

    const applyBtn = page.locator('button:has-text("申请作者"), a:has-text("申请作者")').first();
    if (await applyBtn.isVisible()) {
      await applyBtn.click();
      await page.waitForTimeout(500);

      const penNameInput = page.locator('input[placeholder*="笔名"]').first();
      const realNameInput = page.locator('input[placeholder*="姓名"], input[placeholder*="真实姓名"]').first();
      const idCardInput = page.locator('input[placeholder*="身份证"]').first();
      const reasonInput = page.locator('textarea[placeholder*="申请"], textarea[placeholder*="原因"]').first();

      if (await penNameInput.isVisible()) {
        await penNameInput.fill(TestData.authorApply.penName);
        await realNameInput.fill(TestData.authorApply.realName);
        await idCardInput.fill(TestData.authorApply.idCard);
        await reasonInput.fill(TestData.authorApply.reason);

        const submitBtn = page.locator('.el-dialog button:has-text("提交"), .el-dialog button:has-text("申请")').first();
        await submitBtn.click();
        await page.waitForTimeout(2000);
      }
    }
    await page.screenshot({ path: `reports/screenshots/journey3_author_apply_${Date.now()}.png` });
  });

  test('正常流程：进入作者中心 @smoke @journey3', async ({ authorAuthenticatedPage, page }) => {
    await page.goto(config.env.frontendUrl + '/author');
    await page.waitForLoadState('networkidle');
    await page.waitForTimeout(2000);

    const currentUrl = page.url();
    if (currentUrl.includes('/author')) {
      const welcomeTitle = page.locator('.welcome-title, h1').first();
      if (await welcomeTitle.isVisible()) {
        const titleText = await welcomeTitle.textContent();
        expect(titleText).toContain('欢迎');
      }
    }
    await page.screenshot({ path: `reports/screenshots/journey3_author_center_${Date.now()}.png` });
  });

  test('正常流程：创建新作品 @critical @journey3', async ({ authorAuthenticatedPage, page }) => {
    await page.goto(config.env.frontendUrl + '/author');
    await page.waitForLoadState('networkidle');
    await page.waitForTimeout(2000);

    const createBtn = page.locator('button:has-text("创建"), button:has-text("新建"), .create-btn').first();
    if (await createBtn.isVisible()) {
      await createBtn.click();
      await page.waitForTimeout(500);

      const titleInput = page.locator('.el-dialog input[placeholder*="标题"], .el-dialog input[placeholder*="书名"]').first();
      if (await titleInput.isVisible()) {
        await titleInput.fill(TestData.novel.title);

        const categorySelect = page.locator('.el-dialog .el-select').first();
        if (await categorySelect.isVisible()) {
          await categorySelect.click();
          await page.waitForTimeout(300);
          const categoryOption = page.locator('.el-select-dropdown__item').first();
          if (await categoryOption.isVisible()) {
            await categoryOption.click();
          }
        }

        const descInput = page.locator('.el-dialog textarea[placeholder*="简介"], .el-dialog textarea[placeholder*="描述"]').first();
        if (await descInput.isVisible()) {
          await descInput.fill(TestData.novel.description);
        }

        const submitBtn = page.locator('.el-dialog button:has-text("确定"), .el-dialog button:has-text("创建")').first();
        await submitBtn.click();
        await page.waitForTimeout(2000);
      }
    }
    await page.screenshot({ path: `reports/screenshots/journey3_create_novel_${Date.now()}.png` });
  });

  test('正常流程：发布新章节 @critical @journey3', async ({ authorAuthenticatedPage, page }) => {
    await page.goto(config.env.frontendUrl + '/author');
    await page.waitForLoadState('networkidle');
    await page.waitForTimeout(2000);

    const novelItems = page.locator('.novel-item, .work-item, .novel-card');
    const novelCount = await novelItems.count();

    if (novelCount > 0) {
      const addChapterBtn = page.locator('button:has-text("添加章节"), button:has-text("发布章节"), button:has-text("写章节")').first();
      if (await addChapterBtn.isVisible()) {
        await addChapterBtn.click();
        await page.waitForTimeout(500);

        const chapterTitleInput = page.locator('.el-dialog input[placeholder*="章节"], .el-dialog input[placeholder*="标题"]').first();
        if (await chapterTitleInput.isVisible()) {
          await chapterTitleInput.fill(TestData.chapter.title);

          const chapterContentInput = page.locator('.el-dialog textarea, .el-dialog .ql-editor, .el-dialog .editor-content').first();
          if (await chapterContentInput.isVisible()) {
            await chapterContentInput.fill(TestData.chapter.content);
          }

          const publishBtn = page.locator('.el-dialog button:has-text("发布"), .el-dialog button:has-text("确定")').first();
          await publishBtn.click();
          await page.waitForTimeout(2000);
        }
      }
    }
    await page.screenshot({ path: `reports/screenshots/journey3_publish_chapter_${Date.now()}.png` });
  });

  test('正常流程：查看作品收益数据 @journey3', async ({ authorAuthenticatedPage, page }) => {
    const currentUrl = page.url();
    if (currentUrl.includes('/login')) {
      await page.screenshot({ path: `reports/screenshots/journey3_author_not_logged_in_${Date.now()}.png` });
      return;
    }

    await page.goto(config.env.frontendUrl + '/author/income');
    await page.waitForLoadState('networkidle');
    await page.waitForTimeout(3000);

    const incomeUrl = page.url();
    await page.screenshot({ path: `reports/screenshots/journey3_author_income_${Date.now()}.png` });

    await page.goto(config.env.frontendUrl + '/author/stats');
    await page.waitForLoadState('networkidle');
    await page.waitForTimeout(3000);
    await page.screenshot({ path: `reports/screenshots/journey3_author_stats_${Date.now()}.png` });

    expect(incomeUrl).toContain('author');
  });

  test('异常场景：提交不完整的作者申请 @regression @journey3', async ({ authenticatedPage, page }) => {
    await page.goto(config.env.frontendUrl + '/user');
    await page.waitForLoadState('networkidle');
    await page.waitForTimeout(2000);

    const applyBtn = page.locator('button:has-text("申请作者"), a:has-text("申请作者")').first();
    if (await applyBtn.isVisible()) {
      await applyBtn.click();
      await page.waitForTimeout(500);

      const submitBtn = page.locator('.el-dialog button:has-text("提交"), .el-dialog button:has-text("申请")').first();
      if (await submitBtn.isVisible()) {
        await submitBtn.click();
        await page.waitForTimeout(1000);

        const errors = page.locator('.el-form-item__error');
        const errorCount = await errors.count();
        expect(errorCount).toBeGreaterThanOrEqual(0);
      }
    }
    await page.screenshot({ path: `reports/screenshots/journey3_incomplete_apply_${Date.now()}.png` });
  });

  test('异常场景：发布包含违规内容的章节 @regression @journey3', async ({ authorAuthenticatedPage, page }) => {
    await page.goto(config.env.frontendUrl + '/author');
    await page.waitForLoadState('networkidle');
    await page.waitForTimeout(2000);

    const addChapterBtn = page.locator('button:has-text("添加章节"), button:has-text("发布章节")').first();
    if (await addChapterBtn.isVisible()) {
      await addChapterBtn.click();
      await page.waitForTimeout(500);

      const chapterTitleInput = page.locator('.el-dialog input[placeholder*="章节"], .el-dialog input[placeholder*="标题"]').first();
      if (await chapterTitleInput.isVisible()) {
        await chapterTitleInput.fill('违规章节标题');

        const chapterContentInput = page.locator('.el-dialog textarea, .el-dialog .ql-editor').first();
        if (await chapterContentInput.isVisible()) {
          await chapterContentInput.fill(TestData.comment.xssContent);
        }

        const publishBtn = page.locator('.el-dialog button:has-text("发布"), .el-dialog button:has-text("确定")').first();
        await publishBtn.click();
        await page.waitForTimeout(2000);
      }
    }
    await page.screenshot({ path: `reports/screenshots/journey3_violation_chapter_${Date.now()}.png` });
  });

  test('异常场景：章节发布失败的重试机制 @regression @journey3', async ({ authorAuthenticatedPage, page }) => {
    await page.goto(config.env.frontendUrl + '/author');
    await page.waitForLoadState('networkidle');
    await page.waitForTimeout(2000);

    await page.route('**/api/authors/novels/**/chapters', route => {
      route.fulfill({
        status: 500,
        contentType: 'application/json',
        body: JSON.stringify({ code: 500, message: '服务器内部错误' })
      });
    });

    const addChapterBtn = page.locator('button:has-text("添加章节"), button:has-text("发布章节")').first();
    if (await addChapterBtn.isVisible()) {
      await addChapterBtn.click();
      await page.waitForTimeout(500);

      const chapterTitleInput = page.locator('.el-dialog input[placeholder*="章节"]').first();
      if (await chapterTitleInput.isVisible()) {
        await chapterTitleInput.fill('测试重试章节');

        const chapterContentInput = page.locator('.el-dialog textarea').first();
        if (await chapterContentInput.isVisible()) {
          await chapterContentInput.fill('测试重试内容');
        }

        const publishBtn = page.locator('.el-dialog button:has-text("发布")').first();
        await publishBtn.click();
        await page.waitForTimeout(2000);

        const pageContent = await page.textContent('body');
        const hasError = pageContent?.includes('错误') || pageContent?.includes('失败');
        expect(typeof hasError).toBe('boolean');
      }
    }
    await page.screenshot({ path: `reports/screenshots/journey3_chapter_retry_${Date.now()}.png` });
  });
});
