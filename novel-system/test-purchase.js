const { chromium } = require('playwright');

(async () => {
  const browser = await chromium.launch({ headless: false, slowMo: 100 });
  const context = await browser.newContext();
  const page = await context.newPage();

  try {
    console.log('=== 开始测试购买流程 ===');

    // 1. 访问首页
    console.log('1. 访问首页...');
    await page.goto('http://localhost:5173');
    await page.waitForTimeout(2000);

    // 2. 点击登录按钮
    console.log('2. 点击登录按钮...');
    const loginBtn = await page.locator('text=登录').first();
    if (await loginBtn.isVisible().catch(() => false)) {
      await loginBtn.click();
      await page.waitForTimeout(1000);
    }

    // 3. 输入登录信息
    console.log('3. 输入登录信息...');
    await page.fill('input[placeholder*="用户名"], input[type="text"]', 'zhangsan');
    await page.fill('input[placeholder*="密码"], input[type="password"]', '123456');
    await page.click('button:has-text("登")');
    await page.waitForTimeout(2000);

    // 4. 进入个人中心
    console.log('4. 进入个人中心...');
    await page.click('text=个人中心');
    await page.waitForTimeout(2000);

    // 5. 点击充值
    console.log('5. 点击充值...');
    await page.click('text=充值');
    await page.waitForTimeout(1000);

    // 6. 输入充值金额
    console.log('6. 输入充值金额 300...');
    await page.fill('input[placeholder*="金额"], input[type="number"]', '300');
    await page.click('button:has-text("确认")');
    await page.waitForTimeout(2000);

    // 7. 返回首页，进入小说详情
    console.log('7. 返回首页...');
    await page.goto('http://localhost:5173');
    await page.waitForTimeout(2000);

    // 8. 点击第一本小说
    console.log('8. 点击小说...');
    const novelCard = await page.locator('.novel-card, .book-card, [class*="novel"]').first();
    if (await novelCard.isVisible().catch(() => false)) {
      await novelCard.click();
    } else {
      // 尝试点击小说标题
      await page.click('text=剑来');
    }
    await page.waitForTimeout(2000);

    // 9. 点击付费章节（第4章或之后）
    console.log('9. 点击付费章节...');
    const chapter4 = await page.locator('text=第4章, text=第四章').first();
    if (await chapter4.isVisible().catch(() => false)) {
      await chapter4.click();
    } else {
      // 尝试点击目录中的第4个章节
      const chapters = await page.locator('.chapter-item, [class*="chapter"]').all();
      if (chapters.length >= 4) {
        await chapters[3].click();
      }
    }
    await page.waitForTimeout(2000);

    // 10. 选择购买方式
    console.log('10. 选择购买方式...');
    const buyBtn = await page.locator('text=购买, text=解锁, text=单章购买').first();
    if (await buyBtn.isVisible().catch(() => false)) {
      await buyBtn.click();
      await page.waitForTimeout(1000);
    }

    // 11. 确认购买
    console.log('11. 确认购买...');
    const confirmBtn = await page.locator('button:has-text("确认"), button:has-text("购买"), .el-button--primary').first();
    if (await confirmBtn.isVisible().catch(() => false)) {
      await confirmBtn.click();
    }
    await page.waitForTimeout(3000);

    // 12. 验证是否可以阅读
    console.log('12. 验证是否可以阅读付费章节...');
    const content = await page.locator('.chapter-content, [class*="content"], .read-content').first();
    const isReadable = await content.isVisible().catch(() => false);

    if (isReadable) {
      const text = await content.textContent();
      console.log('✅ 购买成功！可以阅读付费章节内容');
      console.log('内容预览:', text?.substring(0, 100));
    } else {
      console.log('❌ 购买可能失败，无法阅读内容');
    }

    console.log('=== 测试完成 ===');

    // 截图保存
    await page.screenshot({ path: 'purchase-test-result.png', fullPage: true });
    console.log('截图已保存: purchase-test-result.png');

  } catch (error) {
    console.error('测试过程中出错:', error);
    await page.screenshot({ path: 'purchase-test-error.png', fullPage: true });
  }

  await browser.close();
})();
