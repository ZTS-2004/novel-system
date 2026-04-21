import { chromium } from 'playwright';

(async () => {
  const browser = await chromium.launch({ headless: false, slowMo: 300 });
  const context = await browser.newContext();
  const page = await context.newPage();

  page.on('console', msg => {
    console.log(`[浏览器控制台] ${msg.type()}: ${msg.text()}`);
  });

  page.on('pageerror', error => {
    console.log(`[页面错误] ${error.message}`);
  });

  page.on('response', async response => {
    if (response.url().includes('/api/')) {
      const status = response.status();
      if (status >= 400) {
        try {
          const text = await response.text();
          console.log(`[网络错误] ${status} ${response.url()}: ${text.substring(0, 200)}`);
        } catch (e) {}
      }
    }
  });

  try {
    // 1. 登录
    console.log('\n========== 开始测试购买流程 ==========\n');
    console.log('=== 1. 登录用户 ===');
    await page.goto('http://localhost:5173/login');
    await page.waitForTimeout(3000);
    await page.locator('input[type="text"]').first().fill('testuser');
    await page.locator('input[type="password"]').first().fill('123456');
    await page.click('.submit-btn');
    await page.waitForTimeout(3000);
    console.log('登录完成，当前URL:', page.url());

    // 2. 确保余额充足
    console.log('\n=== 2. 检查并充值余额 ===');
    await page.goto('http://localhost:5173/user');
    await page.waitForTimeout(2000);

    const balanceText = await page.locator('.balance-amount, .balance-value, [class*="balance"]').first().textContent().catch(() => '0');
    console.log('当前余额:', balanceText);

    // 3. 测试整本购买
    console.log('\n========== 测试整本购买 ==========');
    console.log('=== 3. 进入小说详情页 (ID: 3) ===');
    await page.goto('http://localhost:5173/novel/3');
    await page.waitForTimeout(3000);

    const novelTitle = await page.locator('.novel-title, h1, [class*="title"]').first().textContent().catch(() => '');
    console.log('小说标题:', novelTitle);

    // 点击整本购买按钮
    console.log('\n=== 4. 点击整本购买 ===');
    const buyWholeBtn = await page.locator('button:has-text("整本购买"), button:has-text("购买整本"), .buy-whole-btn').first();
    if (await buyWholeBtn.isVisible().catch(() => false)) {
      await buyWholeBtn.click();
      console.log('✅ 点击整本购买按钮');
    } else {
      // 尝试找到购买按钮
      const allBtns = await page.locator('button').all();
      for (const btn of allBtns) {
        const text = await btn.textContent().catch(() => '');
        if (text.includes('购买') && text.includes('整本')) {
          await btn.click();
          console.log('✅ 点击购买按钮:', text);
          break;
        }
      }
    }

    await page.waitForTimeout(2000);

    // 查找确认购买对话框
    const dialogVisible = await page.locator('.el-dialog, .el-message-box').isVisible().catch(() => false);
    if (dialogVisible) {
      console.log('购买对话框已显示');
      const dialogText = await page.locator('.el-dialog, .el-message-box').textContent().catch(() => '');
      console.log('对话框内容:', dialogText.substring(0, 300));

      // 点击确认购买
      const confirmBtn = await page.locator('.el-dialog__footer button:has-text("确认"), .el-message-box__btns button:has-text("确认")').first();
      if (await confirmBtn.isVisible().catch(() => false)) {
        await confirmBtn.click();
        console.log('✅ 点击确认购买');
        await page.waitForTimeout(3000);
      }
    } else {
      console.log('⚠️ 未找到购买对话框');
    }

    // 5. 检查整本购买结果
    console.log('\n=== 5. 检查整本购买结果 ===');
    await page.waitForTimeout(2000);
    const pageText = await page.evaluate(() => document.body.innerText);
    if (pageText.includes('购买成功') || pageText.includes('已购买')) {
      console.log('✅ 整本购买成功');
    } else {
      console.log('⚠️ 整本购买状态未知');
    }

    // 6. 测试章节购买
    console.log('\n========== 测试章节购买 ==========');
    console.log('=== 6. 进入另一本小说或章节 ===');

    // 先退出登录，用另一个账号测试
    await page.goto('http://localhost:5173/home');
    await page.waitForTimeout(2000);

    // 尝试找一个免费试读的章节
    console.log('访问小说ID 1的章节列表');
    await page.goto('http://localhost:5173/novel/1');
    await page.waitForTimeout(3000);

    // 尝试点击第一个付费章节
    console.log('\n=== 7. 查找并点击付费章节 ===');
    const chapterLinks = await page.locator('a[href*="/chapter/"]').all();
    if (chapterLinks.length > 0) {
      // 点击最后一个章节（通常是付费章节）
      const lastChapter = chapterLinks[chapterLinks.length - 1];
      const chapterText = await lastChapter.textContent().catch(() => '');
      console.log('找到章节:', chapterText);
      await lastChapter.click();
      await page.waitForTimeout(3000);
    } else {
      // 直接访问一个付费章节
      console.log('未找到章节链接，直接访问付费章节页面');
      await page.goto('http://localhost:5173/novel/3/chapter/68');
      await page.waitForTimeout(3000);
    }

    // 检查章节状态
    console.log('\n=== 8. 检查章节状态 ===');
    const chapterPageText = await page.evaluate(() => document.body.innerText);
    if (chapterPageText.includes('购买') || chapterPageText.includes('解锁')) {
      console.log('章节需要购买，尝试购买');

      // 点击购买按钮
      const purchaseBtn = await page.locator('button:has-text("购买"), button:has-text("立即购买"), .buy-btn').first();
      if (await purchaseBtn.isVisible().catch(() => false)) {
        await purchaseBtn.click();
        console.log('✅ 点击购买按钮');
        await page.waitForTimeout(2000);
      }

      // 选择单章购买
      const singleChapterOption = await page.locator('.purchase-option, [class*="option"]:has-text("单章")').first();
      if (await singleChapterOption.isVisible().catch(() => false)) {
        await singleChapterOption.click();
        console.log('✅ 选择单章购买');
      }

      await page.waitForTimeout(1000);

      // 点击确认购买
      const chapterConfirmBtn = await page.locator('button:has-text("确认购买")').first();
      if (await chapterConfirmBtn.isVisible().catch(() => false)) {
        await chapterConfirmBtn.click();
        console.log('✅ 点击确认购买（单章）');
        await page.waitForTimeout(3000);
      }
    } else if (chapterPageText.includes('登录') && chapterPageText.includes('付费')) {
      console.log('需要登录才能购买');
    } else {
      console.log('章节可以直接阅读或状态未知');
    }

    // 9. 最终检查
    console.log('\n=== 9. 最终检查 ===');
    await page.waitForTimeout(2000);
    const finalPageText = await page.evaluate(() => document.body.innerText);

    if (finalPageText.includes('购买成功')) {
      console.log('✅ 购买成功');
    } else if (finalPageText.includes('锁定') || finalPageText.includes('付费')) {
      console.log('❌ 章节仍显示锁定/付费状态');
    } else if (finalPageText.length > 500) {
      console.log('✅ 章节内容已显示（可能已购买或免费）');
    }

    console.log('\n========== 测试完成 ==========');
    await page.screenshot({ path: 'purchase-test-result.png', fullPage: true });

  } catch (error) {
    console.error('测试过程中出错:', error.message);
    await page.screenshot({ path: 'purchase-test-error.png', fullPage: true });
  }

  await browser.close();
  console.log('浏览器已关闭');
})();