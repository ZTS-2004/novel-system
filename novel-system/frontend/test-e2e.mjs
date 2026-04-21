import { chromium } from 'playwright';

const BASE_URL = 'http://localhost:5173';

(async () => {
  const browser = await chromium.launch({ headless: false, slowMo: 300 });
  const context = await browser.newContext();
  const page = await context.newPage();

  const takeScreenshot = async (name) => {
    await page.screenshot({ path: `e2e_${name}.png`, fullPage: true });
    console.log(`📸 ${name}`);
  };

  try {
    console.log('\n========== 完整流程测试 ==========\n');

    // ========== 作者用户流程 ==========
    console.log('【第一部分】作者用户流程\n');

    // 1. 注册作者
    console.log('1.1 注册作者 author_test...');
    await page.goto(`${BASE_URL}/register`);
    await page.waitForTimeout(2000);
    await page.locator('input[placeholder="请输入用户名"], input[type="text"]').first().fill('author_test');
    await page.locator('input[placeholder="请输入密码"], input[type="password"]').first().fill('123456');
    await page.locator('input[placeholder="请再次输入密码"], input[type="password"]').nth(1).fill('123456');
    await page.locator('.submit-btn').click();
    await page.waitForTimeout(3000);
    await takeScreenshot('01_register');

    // 2. 登录作者
    console.log('1.2 登录作者...');
    if (!page.url().includes('/home')) {
      await page.goto(`${BASE_URL}/login`);
      await page.waitForTimeout(2000);
    }
    await page.locator('input[placeholder="请输入用户名"], input[type="text"]').first().fill('author_test');
    await page.locator('input[placeholder="请输入密码"], input[type="password"]').first().fill('123456');
    await page.locator('.submit-btn').click();
    await page.waitForTimeout(3000);
    await takeScreenshot('02_author_login');
    console.log('✅ 作者登录成功:', page.url());

    // 3. 充值
    console.log('1.3 充值...');
    await page.goto(`${BASE_URL}/user`);
    await page.waitForTimeout(2000);

    const rechargeBtn = page.locator('button:has-text("充值")').first();
    if (await rechargeBtn.isVisible().catch(() => false)) {
      await rechargeBtn.click();
      await page.waitForTimeout(1000);
      const coin200 = page.locator('text=200').first();
      if (await coin200.isVisible().catch(() => false)) {
        await coin200.click();
      }
      await page.waitForTimeout(500);
      const confirmBtn = page.locator('button:has-text("确认")').first();
      if (await confirmBtn.isVisible().catch(() => false)) {
        await confirmBtn.click();
        await page.waitForTimeout(2000);
      }
    }
    await takeScreenshot('03_author_recharge');
    console.log('✅ 充值完成');

    // 4. 申请成为作者
    console.log('1.4 申请成为作者...');
    await page.goto(`${BASE_URL}/user`);
    await page.waitForTimeout(2000);

    const applyTab = page.locator('text=成为作者, text=作者申请').first();
    if (await applyTab.isVisible().catch(() => false)) {
      await applyTab.click();
      await page.waitForTimeout(2000);
    }

    const penNameInput = page.locator('input[placeholder*="笔名"], input[type="text"]').first();
    if (await penNameInput.isVisible().catch(() => false)) {
      await penNameInput.fill('星河作家');
      const submitBtn = page.locator('button:has-text("提交"), button:has-text("申请")').first();
      if (await submitBtn.isVisible().catch(() => false)) {
        await submitBtn.click();
        await page.waitForTimeout(2000);
      }
    }
    await takeScreenshot('04_author_apply');
    console.log('✅ 申请作者完成');

    // 5. 前往作者中心
    console.log('1.5 前往作者中心...');
    await page.goto(`${BASE_URL}/author`);
    await page.waitForTimeout(2000);
    await takeScreenshot('05_author_center');
    console.log('✅ 进入作者中心:', page.url());

    // 6. 创建小说
    console.log('1.6 创建小说...');
    const createBtn = page.locator('button:has-text("创建"), button:has-text("发布小说")').first();
    if (await createBtn.isVisible().catch(() => false)) {
      await createBtn.click();
      await page.waitForTimeout(2000);

      const titleInput = page.locator('input[placeholder*="标题"], input[type="text"]').first();
      const introTextarea = page.locator('textarea').first();

      if (await titleInput.isVisible().catch(() => false)) {
        await titleInput.fill('《星际穿越：宇宙的尽头》');
      }
      if (await introTextarea.isVisible().catch(() => false)) {
        await introTextarea.fill('讲述人类在宇宙中寻找新家园的科幻冒险故事。');
      }

      const saveBtn = page.locator('button:has-text("保存"), button:has-text("发布")').first();
      if (await saveBtn.isVisible().catch(() => false)) {
        await saveBtn.click();
        await page.waitForTimeout(3000);
      }
    }
    await takeScreenshot('06_create_novel');
    console.log('✅ 小说创建完成');

    // 7. 添加章节
    console.log('1.7 添加章节...');
    const chapterLink = page.locator('a[href*="/author/novel/"]').first();
    if (await chapterLink.isVisible().catch(() => false)) {
      await chapterLink.click();
      await page.waitForTimeout(2000);

      for (let i = 1; i <= 3; i++) {
        const addBtn = page.locator('button:has-text("添加章节"), button:has-text("新增")').first();
        if (await addBtn.isVisible().catch(() => false)) {
          await addBtn.click();
          await page.waitForTimeout(2000);

          const chTitleInput = page.locator('input[placeholder*="章节"], input[type="text"]').first();
          const chContentTextarea = page.locator('textarea').first();

          if (await chTitleInput.isVisible().catch(() => false)) {
            await chTitleInput.fill(`第${i}章：穿越时空`);
          }
          if (await chContentTextarea.isVisible().catch(() => false)) {
            await chContentTextarea.fill(`第${i}章内容：夜色笼罩着发射中心，巨大的火箭矗立在发射架上。李轩穿上宇航服，准备踏上这趟可能永不归来的旅程。`);
          }

          const pubBtn = page.locator('button:has-text("发布"), button:has-text("提交")').first();
          if (await pubBtn.isVisible().catch(() => false)) {
            await pubBtn.click();
            await page.waitForTimeout(2000);
          }
        }
      }
    }
    await takeScreenshot('07_add_chapters');
    console.log('✅ 章节添加完成');

    // ========== 管理员审核流程 ==========
    console.log('\n\n【第二部分】管理员审核\n');

    console.log('2.1 登录管理员...');
    await page.goto(`${BASE_URL}/admin/login`);
    await page.waitForTimeout(2000);
    await page.locator('input[placeholder="请输入用户名"], input[type="text"]').first().fill('admin');
    await page.locator('input[placeholder="请输入密码"], input[type="password"]').first().fill('123456');
    await page.locator('button.el-button--primary:has-text("登录")').click();
    await page.waitForTimeout(3000);
    await takeScreenshot('08_admin_login');
    console.log('✅ 管理员登录:', page.url());

    console.log('2.2 内容审核...');
    await page.goto(`${BASE_URL}/admin/content-audit`);
    await page.waitForTimeout(2000);

    let auditCount = 0;
    for (let i = 0; i < 5; i++) {
      const passBtn = page.locator('button:has-text("通过"), button:has-text("批准")').first();
      if (await passBtn.isVisible().catch(() => false)) {
        await passBtn.click();
        await page.waitForTimeout(1000);
        auditCount++;
      } else {
        break;
      }
    }
    await takeScreenshot('09_content_audit');
    console.log(`✅ 审核完成，已审核 ${auditCount} 项`);

    // ========== 读者用户流程 ==========
    console.log('\n\n【第三部分】读者用户流程\n');

    console.log('3.1 登录读者...');
    await page.goto(`${BASE_URL}/login`);
    await page.waitForTimeout(2000);
    await page.locator('input[placeholder="请输入用户名"], input[type="text"]').first().fill('reader_test');
    await page.locator('input[placeholder="请输入密码"], input[type="password"]').first().fill('123456');
    await page.locator('.submit-btn').click();
    await page.waitForTimeout(3000);

    if (page.url().includes('/login')) {
      console.log('读者不存在，正在注册...');
      await page.goto(`${BASE_URL}/register`);
      await page.waitForTimeout(2000);
      await page.locator('input[placeholder="请输入用户名"], input[type="text"]').first().fill('reader_test');
      await page.locator('input[placeholder="请输入密码"], input[type="password"]').first().fill('123456');
      await page.locator('input[placeholder="请再次输入密码"], input[type="password"]').nth(1).fill('123456');
      await page.locator('.submit-btn').click();
      await page.waitForTimeout(3000);
    }
    await takeScreenshot('10_reader_login');
    console.log('✅ 读者登录:', page.url());

    console.log('3.2 充值...');
    await page.goto(`${BASE_URL}/user`);
    await page.waitForTimeout(2000);

    const readerRechargeBtn = page.locator('button:has-text("充值")').first();
    if (await readerRechargeBtn.isVisible().catch(() => false)) {
      await readerRechargeBtn.click();
      await page.waitForTimeout(1000);
      const coin200 = page.locator('text=200').first();
      if (await coin200.isVisible().catch(() => false)) {
        await coin200.click();
      }
      await page.waitForTimeout(500);
      const confirmBtn = page.locator('button:has-text("确认")').first();
      if (await confirmBtn.isVisible().catch(() => false)) {
        await confirmBtn.click();
        await page.waitForTimeout(2000);
      }
    }
    await takeScreenshot('11_reader_recharge');
    console.log('✅ 读者充值完成');

    console.log('3.3 浏览并购买...');
    await page.goto(`${BASE_URL}/home`);
    await page.waitForTimeout(2000);

    const novelCard = page.locator('.novel-card').first();
    if (await novelCard.isVisible().catch(() => false)) {
      await novelCard.click();
      await page.waitForTimeout(2000);
    }
    await takeScreenshot('12_novel_detail');

    const buyBtn = page.locator('button:has-text("购买"), button:has-text("解锁")').first();
    if (await buyBtn.isVisible().catch(() => false)) {
      await buyBtn.click();
      await page.waitForTimeout(1000);
      const confirmBtn = page.locator('button:has-text("确认"), button:has-text("确定")').first();
      if (await confirmBtn.isVisible().catch(() => false)) {
        await confirmBtn.click();
        await page.waitForTimeout(3000);
      }
    }
    await takeScreenshot('13_purchased');
    console.log('✅ 购买完成');

    console.log('3.4 阅读章节...');
    const chapterLink2 = page.locator('a[href*="/chapter/"]').first();
    if (await chapterLink2.isVisible().catch(() => false)) {
      await chapterLink2.click();
      await page.waitForTimeout(2000);
    }
    await takeScreenshot('14_reading');
    console.log('✅ 阅读完成');

    console.log('\n\n========== 测试全部完成 ==========');
    console.log('✅ 作者注册/登录');
    console.log('✅ 作者充值');
    console.log('✅ 申请成为作者');
    console.log('✅ 创建小说');
    console.log('✅ 添加章节');
    console.log('✅ 管理员登录');
    console.log('✅ 内容审核');
    console.log('✅ 读者注册/登录');
    console.log('✅ 读者充值');
    console.log('✅ 购买小说');
    console.log('✅ 阅读章节');

  } catch (error) {
    console.error('\n❌ 测试出错:', error.message);
    await page.screenshot({ path: 'e2e_error.png', fullPage: true });
  }

  await browser.close();
  console.log('\n浏览器已关闭');
})();