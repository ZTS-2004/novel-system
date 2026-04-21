import { chromium } from 'playwright';

(async () => {
  const browser = await chromium.launch({ headless: true, slowMo: 300 });
  const context = await browser.newContext();
  const page = await context.newPage();

  // 监听控制台日志
  page.on('console', msg => {
    console.log(`[浏览器控制台] ${msg.type()}: ${msg.text()}`);
  });

  // 监听页面错误
  page.on('pageerror', error => {
    console.log(`[页面错误] ${error.message}`);
  });

  // 监听网络请求
  page.on('request', request => {
    if (request.url().includes('/api/')) {
      console.log(`[网络请求] ${request.method()} ${request.url()}`);
    }
  });

  page.on('response', async response => {
    if (response.url().includes('/api/')) {
      const status = response.status();
      console.log(`[网络响应] ${status} ${response.url()}`);
      if (status >= 400) {
        try {
          const text = await response.text();
          console.log(`[错误响应体] ${text.substring(0, 500)}`);
        } catch (e) {}
      }
    }
  });

  try {
    console.log('=== 开始测试购买流程 ===');
    console.log('测试用户: testuser (当前余额 110.00 阅币)');
    console.log('目标小说: ID 3 - 都市最强仙尊 (整本价格: 200阅币)');
    console.log('付费章节: 第4章 - 冒险之旅·奇遇不断');

    // 1. 访问登录页面
    console.log('\n1. 访问登录页面...');
    await page.goto('http://localhost:5173/login');
    await page.waitForTimeout(3000);
    await page.screenshot({ path: 'step1-login.png' });

    // 2. 填写登录信息
    console.log('2. 填写登录信息...');
    await page.waitForSelector('.form-input', { timeout: 10000 });
    await page.locator('input[type="text"]').first().fill('testuser');
    await page.locator('input[type="password"]').first().fill('123456');
    console.log('用户名和密码已填写');
    await page.waitForTimeout(500);
    await page.screenshot({ path: 'step2-filled.png' });

    // 3. 点击登录按钮
    console.log('3. 点击登录按钮...');
    await page.click('.submit-btn');
    await page.waitForTimeout(5000);
    await page.screenshot({ path: 'step3-after-login.png' });

    const currentUrl = page.url();
    console.log('当前URL:', currentUrl);

    if (currentUrl.includes('/login')) {
      console.log('❌ 登录失败');
      return;
    }
    console.log('✅ 登录成功');

    // 4. 进入个人中心进行充值
    console.log('\n4. 进入个人中心进行充值...');
    await page.goto('http://localhost:5173/user');
    await page.waitForTimeout(3000);
    await page.screenshot({ path: 'step4-user-center.png' });

    // 点击充值按钮
    console.log('5. 点击充值按钮...');
    const rechargeBtn = await page.locator('button:has-text("充值"), a:has-text("充值"), .recharge-btn').first();
    if (await rechargeBtn.isVisible().catch(() => false)) {
      await rechargeBtn.click();
      console.log('✅ 点击充值按钮');
    } else {
      console.log('⚠️ 未找到充值按钮，直接访问充值页面');
      await page.goto('http://localhost:5173/user/recharge');
    }

    await page.waitForTimeout(2000);
    await page.screenshot({ path: 'step5-recharge-dialog.png' });

    // 6. 选择200书币选项
    console.log('6. 选择200书币选项...');
    const amountOptions = await page.locator('.el-dialog .amount-option, .el-dialog [class*="amount"], .el-dialog .el-card').all();
    let optionClicked = false;
    for (const option of amountOptions) {
      const text = await option.textContent().catch(() => '');
      if (text.includes('200')) {
        await option.click();
        console.log('✅ 选择200书币选项');
        optionClicked = true;
        break;
      }
    }

    if (!optionClicked) {
      console.log('⚠️ 未找到200选项，尝试填写自定义金额');
      const customInput = await page.locator('.el-dialog input[type="number"], .el-dialog input').first();
      if (await customInput.isVisible().catch(() => false)) {
        await customInput.fill('200');
        console.log('✅ 填写自定义金额: 200');
      }
    }

    await page.waitForTimeout(1000);
    await page.screenshot({ path: 'step6-amount-selected.png' });

    // 7. 点击确认充值
    console.log('7. 点击确认充值...');
    const confirmBtn = await page.locator('.el-dialog__footer button:has-text("确认充值"), .el-dialog__footer button:has-text("确认"), .el-dialog__footer button.el-button--primary').first();
    if (await confirmBtn.isVisible().catch(() => false)) {
      await confirmBtn.click();
      console.log('✅ 点击确认充值');
    } else {
      const dialogBtns = await page.locator('.el-dialog button').all();
      for (const btn of dialogBtns) {
        const text = await btn.textContent().catch(() => '');
        if (text.includes('确认') || text.includes('充值')) {
          await btn.click();
          console.log('✅ 点击确认按钮:', text);
          break;
        }
      }
    }

    await page.waitForTimeout(3000);
    await page.screenshot({ path: 'step7-recharge-done.png' });

    // 8. 进入小说详情页
    console.log('\n8. 进入小说详情页 (ID: 3)...');
    await page.goto('http://localhost:5173/novel/3');
    await page.waitForTimeout(3000);
    await page.screenshot({ path: 'step8-novel-detail.png' });

    // 9. 点击付费章节（第4章）
    console.log('9. 点击付费章节（第4章）...');
    const chapterLinks = await page.locator('a').all();
    let chapterClicked = false;
    for (const link of chapterLinks) {
      const text = await link.textContent().catch(() => '');
      if (text.includes('第4章') || text.includes('冒险之旅')) {
        console.log('找到章节链接:', text.substring(0, 40));
        await link.click();
        chapterClicked = true;
        break;
      }
    }

    if (!chapterClicked) {
      console.log('未找到章节链接，直接访问章节页面');
      await page.goto('http://localhost:5173/novel/3/chapter/68');
    }

    await page.waitForTimeout(3000);
    await page.screenshot({ path: 'step9-chapter.png' });

    // 10. 检查是否需要购买
    console.log('\n10. 检查章节状态...');
    const pageText = await page.evaluate(() => document.body.innerText);

    if (pageText.includes('购买') || pageText.includes('解锁') || pageText.includes('锁定')) {
      console.log('⚠️ 章节需要购买');

      // 11. 点击购买按钮
      console.log('11. 点击购买按钮...');
      const buyBtn = await page.locator('button:has-text("购买"), button:has-text("解锁"), .buy-btn, .unlock-btn').first();
      if (await buyBtn.isVisible().catch(() => false)) {
        await buyBtn.click();
        console.log('✅ 点击购买按钮');
      } else {
        const allBtns = await page.locator('button').all();
        for (const btn of allBtns) {
          const text = await btn.textContent().catch(() => '');
          if (text.includes('购买') || text.includes('解锁')) {
            await btn.click();
            console.log('✅ 点击购买按钮:', text);
            break;
          }
        }
      }

      await page.waitForTimeout(3000);
      await page.screenshot({ path: 'step10-buy-dialog.png' });

      // 12. 确认购买 - 使用更精确的选择器
      console.log('12. 确认购买...');

      // 等待对话框出现
      await page.waitForSelector('.el-dialog, .el-message-box', { timeout: 5000 });

      // 查找确定按钮 - 尝试多种选择器
      let confirmClicked = false;

      // 首先尝试在对话框中查找确定按钮
      const dialogConfirmBtns = await page.locator('.el-dialog__footer button, .el-message-box__btns button').all();
      for (const btn of dialogConfirmBtns) {
        const text = await btn.textContent().catch(() => '');
        const className = await btn.getAttribute('class').catch(() => '');
        console.log(`对话框按钮: "${text}", class: ${className}`);

        if (text.includes('确定') || text.includes('确认')) {
          await btn.click();
          console.log('✅ 点击确定按钮:', text);
          confirmClicked = true;
          break;
        }
      }

      // 如果没有找到，尝试查找所有主按钮
      if (!confirmClicked) {
        const primaryBtns = await page.locator('button.el-button--primary').all();
        for (const btn of primaryBtns) {
          const text = await btn.textContent().catch(() => '');
          if (text.includes('确定') || text.includes('确认') || text.includes('购买')) {
            await btn.click();
            console.log('✅ 点击主按钮:', text);
            confirmClicked = true;
            break;
          }
        }
      }

      // 最后尝试查找任何包含"确定"或"确认"的按钮
      if (!confirmClicked) {
        const allBtns = await page.locator('button').all();
        for (const btn of allBtns) {
          const text = await btn.textContent().catch(() => '');
          if (text.trim() === '确定' || text.trim() === '确认') {
            await btn.click();
            console.log('✅ 点击按钮:', text);
            confirmClicked = true;
            break;
          }
        }
      }

      if (!confirmClicked) {
        console.log('❌ 未能找到确认按钮');
      }

      await page.waitForTimeout(5000);
      await page.screenshot({ path: 'step11-purchase-done.png' });
    } else {
      console.log('✅ 章节可以直接阅读');
    }

    // 13. 验证是否可以阅读
    console.log('\n13. 验证是否可以阅读付费章节...');
    const finalText = await page.evaluate(() => document.body.innerText);

    const hasContent = finalText.length > 500 && !finalText.includes('请先登录') && !finalText.includes('需要购买');
    const hasLock = finalText.includes('锁定') || (finalText.includes('购买') && finalText.includes('阅币'));

    if (hasContent && !hasLock) {
      console.log('✅ 购买成功！可以阅读付费章节内容');
      const contentDiv = await page.locator('.chapter-content, .content, [class*="content"]').first();
      if (await contentDiv.isVisible().catch(() => false)) {
        const text = await contentDiv.textContent();
        console.log('内容预览:', text?.substring(0, 200));
      }
    } else if (hasLock) {
      console.log('❌ 章节仍显示锁定状态，购买可能失败');
    } else {
      console.log('⚠️ 无法确定购买状态');
    }

    console.log('\n=== 测试完成 ===');

    await page.screenshot({ path: 'purchase-test-final.png', fullPage: true });
    console.log('最终截图已保存: purchase-test-final.png');

  } catch (error) {
    console.error('测试过程中出错:', error.message);
    await page.screenshot({ path: 'purchase-test-error.png', fullPage: true });
  }

  await browser.close();
  console.log('浏览器已关闭');
})();
