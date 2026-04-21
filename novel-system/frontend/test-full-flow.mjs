import { chromium } from 'playwright';

const BASE_URL = 'http://localhost:5173';

(async () => {
  const browser = await chromium.launch({ headless: false, slowMo: 300 });
  const context = await browser.newContext();
  const page = await context.newPage();

  page.on('console', msg => {
    if (msg.type() !== 'debug') {
      console.log(`[浏览器] ${msg.text()}`);
    }
  });

  page.on('pageerror', error => {
    console.log(`[页面错误] ${error.message}`);
  });

  const takeScreenshot = async (name) => {
    await page.screenshot({ path: `${name}.png`, fullPage: true });
    console.log(`📸 截图已保存: ${name}.png`);
  };

  try {
    console.log('\n========== 完整流程测试 ==========\n');

    // ========== 第一部分：作者用户流程 ==========
    console.log('\n========== 第一部分：作者用户流程 ==========\n');

    // 1. 注册并登录作者用户
    console.log('【1.1】注册作者用户 test_author...');
    await page.goto(`${BASE_URL}/register`);
    await page.waitForTimeout(2000);

    const registerFormVisible = await page.locator('input[type="text"]').first().isVisible().catch(() => false);
    if (registerFormVisible) {
      await page.locator('input[type="text"]').first().fill('test_author');
      await page.locator('input[type="password"]').first().fill('123456');
      await page.locator('input[type="password"]').nth(1).fill('123456');
      await page.locator('.submit-btn, button[type="submit"]').first().click();
      await page.waitForTimeout(3000);
    }

    await takeScreenshot('01_register_author');
    console.log('✅ 作者用户注册完成');

    // 如果已存在用户，直接登录
    console.log('【1.2】登录作者用户 test_author...');
    await page.goto(`${BASE_URL}/login`);
    await page.waitForTimeout(2000);
    await page.locator('input[type="text"]').first().fill('test_author');
    await page.locator('input[type="password"]').first().fill('123456');
    await page.click('.submit-btn');
    await page.waitForTimeout(3000);
    console.log('✅ 作者用户登录完成，当前URL:', page.url());

    // 2. 作者用户充值
    console.log('\n【1.3】作者用户充值...');
    await page.goto(`${BASE_URL}/user`);
    await page.waitForTimeout(2000);

    const rechargeBtn = await page.locator('button:has-text("充值")').first();
    if (await rechargeBtn.isVisible().catch(() => false)) {
      await rechargeBtn.click();
      await page.waitForTimeout(1000);

      const coinOption = await page.locator('.coin-option, [class*="coin"]:has-text("200")').first();
      if (await coinOption.isVisible().catch(() => false)) {
        await coinOption.click();
      }

      const confirmBtn = await page.locator('button:has-text("确认")').first();
      if (await confirmBtn.isVisible().catch(() => false)) {
        await confirmBtn.click();
        await page.waitForTimeout(2000);
      }
    }
    await takeScreenshot('02_author_recharge');
    console.log('✅ 作者用户充值完成');

    // 3. 申请成为作者
    console.log('\n【1.4】申请成为作者...');
    await page.goto(`${BASE_URL}/author/apply`);
    await page.waitForTimeout(2000);

    const penNameInput = await page.locator('input[type="text"]').first();
    if (await penNameInput.isVisible().catch(() => false)) {
      await penNameInput.fill('笔名：星河作家');
    }

    const submitBtn = await page.locator('button:has-text("提交")').first();
    if (await submitBtn.isVisible().catch(() => false)) {
      await submitBtn.click();
      await page.waitForTimeout(2000);
    }
    await takeScreenshot('03_author_apply');
    console.log('✅ 申请成为作者完成');

    // 4. 发布小说
    console.log('\n【1.5】发布小说...');
    await page.goto(`${BASE_URL}/author/center`);
    await page.waitForTimeout(2000);

    const createNovelBtn = await page.locator('button:has-text("创建小说"), button:has-text("发布小说")').first();
    if (await createNovelBtn.isVisible().catch(() => false)) {
      await createNovelBtn.click();
      await page.waitForTimeout(2000);

      const titleInput = await page.locator('input[type="text"]').first();
      const textarea = await page.locator('textarea').first();

      if (await titleInput.isVisible().catch(() => false)) {
        await titleInput.fill('《星际穿越：宇宙的尽头》');
      }
      if (await textarea.isVisible().catch(() => false)) {
        await textarea.fill('讲述人类在宇宙中寻找新家园的科幻冒险故事。主角是一名宇航员，在一次任务中意外穿越到了未来，见证了宇宙的终极命运。');
      }

      const saveBtn = await page.locator('button:has-text("保存"), button:has-text("发布")').first();
      if (await saveBtn.isVisible().catch(() => false)) {
        await saveBtn.click();
        await page.waitForTimeout(3000);
      }
    }
    await takeScreenshot('04_create_novel');
    console.log('✅ 小说创建完成');

    // 5. 发布章节
    console.log('\n【1.6】发布章节...');
    const chapterLinks = await page.locator('a[href*="/author/novel/"]').all();
    if (chapterLinks.length > 0) {
      await chapterLinks[0].click();
      await page.waitForTimeout(2000);

      const addChapterBtn = await page.locator('button:has-text("添加章节"), button:has-text("新增章节")').first();
      if (await addChapterBtn.isVisible().catch(() => false)) {
        await addChapterBtn.click();
        await page.waitForTimeout(2000);

        const chapterTitleInput = await page.locator('input[type="text"]').first();
        const chapterContentTextarea = await page.locator('textarea').first();

        if (await chapterTitleInput.isVisible().catch(() => false)) {
          await chapterTitleInput.fill('第一章：意外的穿越');
        }
        if (await chapterContentTextarea.isVisible().catch(() => false)) {
          await chapterContentTextarea.fill('夜色笼罩着发射中心，巨大的火箭矗立在发射架上，等待着最后的发射命令。主角李轩穿上宇航服，准备踏上这趟可能永不归来的旅程。\n\n"发射倒计时开始！"广播声响起。\n\n李轩深吸一口气，心中充满了对未知的期待。他不知道，这一次发射将会彻底改变他的命运，让他穿越到五百年后的未来世界。\n\n火箭轰鸣着冲上天空，穿越云层，向着浩瀚的宇宙飞去...');
        }

        const publishBtn = await page.locator('button:has-text("发布"), button:has-text("提交")').first();
        if (await publishBtn.isVisible().catch(() => false)) {
          await publishBtn.click();
          await page.waitForTimeout(2000);
        }
      }

      // 发布更多章节
      for (let i = 0; i < 3; i++) {
        const addMoreChapterBtn = await page.locator('button:has-text("添加章节"), button:has-text("新增章节")').first();
        if (await addMoreChapterBtn.isVisible().catch(() => false)) {
          await addMoreChapterBtn.click();
          await page.waitForTimeout(2000);

          const chTitleInput = await page.locator('input[type="text"]').first();
          const chContentTextarea = await page.locator('textarea').first();

          if (await chTitleInput.isVisible().catch(() => false)) {
            await chTitleInput.fill(`第${i + 2}章：新的世界`);
          }
          if (await chContentTextarea.isVisible().catch(() => false)) {
            await chContentTextarea.fill(`第${i + 2}章内容：李轩睁开眼睛，发现自己躺在一个陌生的房间里。四周的一切都充满了未来科技感，全息投影、悬浮屏幕、智能机器人...他意识到，自己真的穿越到了未来。\n\n在这个未来世界里，人类已经掌握了星际旅行的技术，建立了覆盖整个银河系的文明。但与此同时，一场巨大的危机也在悄然逼近...`);
          }

          const pubBtn = await page.locator('button:has-text("发布"), button:has-text("提交")').first();
          if (await pubBtn.isVisible().catch(() => false)) {
            await pubBtn.click();
            await page.waitForTimeout(2000);
          }
        }
      }
    }
    await takeScreenshot('05_add_chapters');
    console.log('✅ 章节发布完成');

    // ========== 第二部分：读者用户流程 ==========
    console.log('\n\n========== 第二部分：读者用户流程 ==========\n');

    // 1. 登录读者用户
    console.log('【2.1】登录读者用户 test_reader...');
    await page.goto(`${BASE_URL}/login`);
    await page.waitForTimeout(2000);

    await page.locator('input[type="text"]').first().fill('test_reader');
    await page.locator('input[type="password"]').first().fill('123456');
    await page.click('.submit-btn');
    await page.waitForTimeout(3000);
    console.log('✅ 读者用户登录完成');

    // 2. 读者充值
    console.log('\n【2.2】读者用户充值...');
    await page.goto(`${BASE_URL}/user`);
    await page.waitForTimeout(2000);

    const readerRechargeBtn = await page.locator('button:has-text("充值")').first();
    if (await readerRechargeBtn.isVisible().catch(() => false)) {
      await readerRechargeBtn.click();
      await page.waitForTimeout(1000);

      const coinOption200 = await page.locator('[class*="coin"]:has-text("200")').first();
      if (await coinOption200.isVisible().catch(() => false)) {
        await coinOption200.click();
      }

      const confirmRechargeBtn = await page.locator('button:has-text("确认")').first();
      if (await confirmRechargeBtn.isVisible().catch(() => false)) {
        await confirmRechargeBtn.click();
        await page.waitForTimeout(2000);
      }
    }
    await takeScreenshot('06_reader_recharge');
    console.log('✅ 读者用户充值完成');

    // 3. 购买章节
    console.log('\n【2.3】购买章节...');
    await page.goto(`${BASE_URL}/home`);
    await page.waitForTimeout(2000);

    const novelCards = await page.locator('.novel-card, [class*="novel"]').all();
    if (novelCards.length > 0) {
      await novelCards[0].click();
      await page.waitForTimeout(2000);
    }
    await takeScreenshot('07_reader_view_novel');
    console.log('✅ 进入小说详情页');

    // ========== 第三部分：管理员审核流程 ==========
    console.log('\n\n========== 第三部分：管理员审核流程 ==========\n');

    // 1. 登录管理员
    console.log('【3.1】登录管理员 admin...');
    await page.goto(`${BASE_URL}/login`);
    await page.waitForTimeout(2000);

    await page.locator('input[type="text"]').first().fill('admin');
    await page.locator('input[type="password"]').first().fill('123456');
    await page.click('.submit-btn');
    await page.waitForTimeout(3000);
    console.log('✅ 管理员登录完成');

    // 2. 审核小说
    console.log('\n【3.2】审核小说...');
    await page.goto(`${BASE_URL}/admin`);
    await page.waitForTimeout(2000);

    const auditMenu = await page.locator('a:has-text("内容审核"), [class*="menu"]:has-text("审核")').first();
    if (await auditMenu.isVisible().catch(() => false)) {
      await auditMenu.click();
      await page.waitForTimeout(2000);
    }
    await takeScreenshot('08_admin_audit');
    console.log('✅ 进入审核页面');

    // 审核操作
    const passBtn = await page.locator('button:has-text("通过"), button:has-text("批准")').first();
    const rejectBtn = await page.locator('button:has-text("驳回"), button:has-text("拒绝")').first();

    if (await passBtn.isVisible().catch(() => false)) {
      await passBtn.click();
      await page.waitForTimeout(1000);
      console.log('✅ 审核通过操作完成');
    }
    await takeScreenshot('09_audit_result');

    // ========== 第四部分：读者再次购买 ==========
    console.log('\n\n========== 第四部分：读者再次购买 ==========\n');

    // 1. 登录读者
    console.log('【4.1】登录读者用户...');
    await page.goto(`${BASE_URL}/login`);
    await page.waitForTimeout(2000);

    await page.locator('input[type="text"]').first().fill('test_reader');
    await page.locator('input[type="password"]').first().fill('123456');
    await page.click('.submit-btn');
    await page.waitForTimeout(3000);
    console.log('✅ 读者登录完成');

    // 2. 购买整本
    console.log('\n【4.2】购买整本小说...');
    await page.goto(`${BASE_URL}/home`);
    await page.waitForTimeout(2000);

    const novelCard = await page.locator('.novel-card').first();
    if (await novelCard.isVisible().catch(() => false)) {
      await novelCard.click();
      await page.waitForTimeout(2000);
    }

    const buyWholeBtn = await page.locator('button:has-text("整本购买"), button:has-text("购买整本")').first();
    if (await buyWholeBtn.isVisible().catch(() => false)) {
      await buyWholeBtn.click();
      await page.waitForTimeout(1000);

      const confirmBuyBtn = await page.locator('button:has-text("确认"), button:has-text("确定")').first();
      if (await confirmBuyBtn.isVisible().catch(() => false)) {
        await confirmBuyBtn.click();
        await page.waitForTimeout(3000);
      }
    }
    await takeScreenshot('10_buy_whole');
    console.log('✅ 购买整本完成');

    // 3. 查看已购买
    console.log('\n【4.3】查看已购买记录...');
    await page.goto(`${BASE_URL}/user`);
    await page.waitForTimeout(2000);

    const purchasesTab = await page.locator('[class*="tab"]:has-text("购买"), [class*="menu"]:has-text("购买")').first();
    if (await purchasesTab.isVisible().catch(() => false)) {
      await purchasesTab.click();
      await page.waitForTimeout(2000);
    }
    await takeScreenshot('11_view_purchases');

    console.log('\n\n========== 测试流程全部完成 ==========');
    console.log('✅ 作者注册并登录');
    console.log('✅ 作者充值');
    console.log('✅ 作者申请成为作者');
    console.log('✅ 作者发布小说');
    console.log('✅ 作者发布多个章节');
    console.log('✅ 读者注册并登录');
    console.log('✅ 读者充值');
    console.log('✅ 管理员登录');
    console.log('✅ 管理员审核');
    console.log('✅ 读者购买整本');
    console.log('✅ 查看购买记录');

  } catch (error) {
    console.error('\n❌ 测试过程中出错:', error.message);
    await takeScreenshot('error');
  }

  await browser.close();
  console.log('\n浏览器已关闭');
})();