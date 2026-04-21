const { chromium } = require('playwright');

const FRONTEND_URL = 'http://localhost:5174';

async function runPurchaseTest() {
    console.log('='.repeat(70));
    console.log('🚀 启动小说购买流程自动化测试');
    console.log(`📍 前端地址: ${FRONTEND_URL}`);
    console.log('='.repeat(70));

    const browser = await chromium.launch({
        headless: true,
        args: ['--disable-dev-shm-usage', '--no-sandbox']
    });

    const context = await browser.newContext({
        viewport: { width: 1920, height: 1080 }
    });

    const page = await context.newPage();
    const logs = [];

    page.on('console', msg => {
        const text = `[${msg.type()}] ${msg.text()}`;
        logs.push(text);
        console.log(text);
    });

    page.on('pageerror', error => {
        console.error(`[PAGE ERROR] ${error.message}`);
    });

    try {
        // 1. 访问首页
        console.log('\n📸 步骤1: 访问首页');
        await page.goto(`${FRONTEND_URL}/home`, { waitUntil: 'networkidle', timeout: 30000 });
        await page.waitForTimeout(2000);
        await page.screenshot({ path: 'd:/code/novel-system/frontend/test/screenshots/01-home.png' });
        console.log('✅ 首页加载完成');

        // 2. 登录
        console.log('\n📸 步骤2: 用户登录');
        await page.goto(`${FRONTEND_URL}/login`, { waitUntil: 'networkidle' });
        await page.waitForTimeout(1000);

        // 填写用户名和密码
        await page.fill('input[type="text"]', 'testuser');
        await page.fill('input[type="password"]', '123456');

        // 点击登录按钮 (class="submit-btn")
        await page.click('.submit-btn');
        console.log('点击登录按钮');

        await page.waitForTimeout(3000);
        await page.screenshot({ path: 'd:/code/novel-system/frontend/test/screenshots/02-after-login.png' });
        console.log('✅ 登录完成');

        // 3. 直接访问小说详情页（凡人修仙传，ID=15）
        console.log('\n📸 步骤3: 访问小说详情页');
        await page.goto(`${FRONTEND_URL}/novel/15`, { waitUntil: 'networkidle' });
        await page.waitForTimeout(2000);
        await page.screenshot({ path: 'd:/code/novel-system/frontend/test/screenshots/03-novel-detail.png', fullPage: true });

        // 获取小说标题
        const title = await page.locator('.novel-title').textContent().catch(() => '未知');
        console.log(`✅ 进入小说详情页: ${title}`);

        // 4. 查找付费章节
        console.log('\n📸 步骤4: 查找付费章节');

        // 查找带锁图标的章节
        const lockedChapters = await page.locator('.chapter-item.locked').all();
        console.log(`找到 ${lockedChapters.length} 个锁定章节`);

        if (lockedChapters.length > 0) {
            // 点击第一个锁定章节
            await lockedChapters[0].click();
            console.log('✅ 点击锁定章节');
        } else {
            // 如果没有锁定章节，查找"立即购买"按钮
            const buyButton = await page.locator('button:has-text("立即购买")').first();
            if (buyButton) {
                await buyButton.click();
                console.log('✅ 点击立即购买按钮');
            } else {
                console.log('未找到购买按钮');
            }
        }

        await page.waitForTimeout(1500);
        await page.screenshot({ path: 'd:/code/novel-system/frontend/test/screenshots/04-before-purchase.png' });

        // 5. 处理购买弹窗
        console.log('\n📸 步骤5: 处理购买弹窗');

        // 等待弹窗出现
        const dialog = await page.locator('.el-dialog').first();
        const hasDialog = await dialog.isVisible().catch(() => false);

        if (hasDialog) {
            console.log('找到购买弹窗');

            // 选择购买选项
            const options = await page.locator('.purchase-option').all();
            if (options.length > 0) {
                await options[0].click();
                console.log('选择整本购买选项');
                await page.waitForTimeout(500);
            }

            await page.screenshot({ path: 'd:/code/novel-system/frontend/test/screenshots/05-purchase-dialog.png' });

            // 点击确认购买
            const confirmBtn = await page.locator('.el-dialog__footer button:has-text("确认")').first();
            if (confirmBtn) {
                await confirmBtn.click();
                console.log('点击确认购买');
            }
        } else {
            console.log('未找到购买弹窗，检查是否在章节页');
        }

        await page.waitForTimeout(2000);
        await page.screenshot({ path: 'd:/code/novel-system/frontend/test/screenshots/06-purchase-result.png' });

        // 6. 检查购买结果
        console.log('\n📸 步骤6: 检查购买结果');

        const currentUrl = page.url();
        console.log(`当前URL: ${currentUrl}`);

        // 检查是否有成功或错误消息
        const successMsg = await page.locator('.el-message--success').textContent().catch(() => null);
        const errorMsg = await page.locator('.el-message--error').textContent().catch(() => null);
        const warningMsg = await page.locator('.el-message--warning').textContent().catch(() => null);

        if (successMsg) {
            console.log(`✅ 购买成功: ${successMsg}`);
        } else if (errorMsg) {
            console.log(`❌ 购买失败: ${errorMsg}`);
        } else if (warningMsg) {
            console.log(`⚠️ 警告: ${warningMsg}`);
        } else {
            console.log('ℹ️ 未检测到明确的成功/失败消息');
        }

        // 输出控制台日志
        console.log('\n' + '='.repeat(70));
        console.log('📋 控制台日志 (最近20条):');
        console.log('='.repeat(70));
        logs.slice(-20).forEach((log, i) => console.log(`${i + 1}. ${log}`));

        console.log('\n' + '='.repeat(70));
        console.log('✅ 测试完成');
        console.log('='.repeat(70));

    } catch (error) {
        console.error('❌ 测试失败:', error.message);
        await page.screenshot({ path: 'd:/code/novel-system/frontend/test/screenshots/error.png' });
    } finally {
        await browser.close();
    }
}

runPurchaseTest().catch(console.error);
