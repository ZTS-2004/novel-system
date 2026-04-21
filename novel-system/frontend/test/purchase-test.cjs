const { chromium } = require('playwright');

const FRONTEND_URL = 'http://localhost:5174';
const API_BASE = 'http://localhost:8120/api';

class PurchaseTest {
    constructor() {
        this.consoleLogs = [];
        this.errors = [];
    }

    async run() {
        console.log('='.repeat(70));
        console.log('🚀 启动小说购买流程自动化测试');
        console.log(`📍 前端地址: ${FRONTEND_URL}`);
        console.log('='.repeat(70));

        const browser = await chromium.launch({
            headless: false,
            args: ['--disable-dev-shm-usage', '--no-sandbox']
        });

        try {
            const context = await browser.newContext({
                viewport: { width: 1920, height: 1080 },
                ignoreHTTPSErrors: true
            });

            const page = await context.newPage();

            // 监听控制台输出
            page.on('console', msg => {
                const log = `[${msg.type()}] ${msg.text()}`;
                this.consoleLogs.push(log);
                console.log(log);
            });

            page.on('pageerror', error => {
                const err = `[PAGE ERROR] ${error.message}`;
                this.errors.push(err);
                console.error(err);
            });

            // 步骤1: 访问首页
            console.log('\n📸 步骤1: 访问首页并截图');
            await page.goto(`${FRONTEND_URL}/home`, { waitUntil: 'networkidle' });
            await page.waitForTimeout(2000);
            await page.screenshot({ path: 'd:/code/novel-system/frontend/test/screenshots/01-home.png', fullPage: true });
            console.log('✅ 首页截图完成');

            // 步骤2: 登录
            console.log('\n📸 步骤2: 用户登录');
            await page.goto(`${FRONTEND_URL}/login`, { waitUntil: 'networkidle' });
            await page.waitForTimeout(1000);

            // 填写登录信息 - 使用测试账号
            await page.fill('input[type="text"], input[placeholder*="用户"]', 'testuser');
            await page.fill('input[type="password"]', '123456');
            await page.click('button[type="submit"]');

            await page.waitForTimeout(2000);
            await page.screenshot({ path: 'd:/code/novel-system/frontend/test/screenshots/02-logged-in.png', fullPage: true });
            console.log('✅ 登录完成');

            // 步骤3: 查找并点击付费小说
            console.log('\n📸 步骤3: 查找付费小说');
            await page.goto(`${FRONTEND_URL}/home`, { waitUntil: 'networkidle' });
            await page.waitForTimeout(2000);

            // 查找包含付费标识的小说卡片
            const novelCards = await page.locator('.novel-card, .book-card, [class*="novel"], [class*="book"]').all();
            console.log(`找到 ${novelCards.length} 个小说卡片`);

            let paidNovelFound = false;
            let novelTitle = '';

            for (const card of novelCards) {
                const text = await card.textContent();
                if (text && (text.includes('阅币') || text.includes('付费'))) {
                    console.log('找到付费小说:', text.substring(0, 50));
                    paidNovelFound = true;
                    novelTitle = text;
                    await card.click();
                    break;
                }
            }

            if (!paidNovelFound) {
                // 如果没有找到付费小说，直接访问一个已知的小说详情页
                console.log('未找到付费小说卡片，直接访问小说详情页');
                await page.goto(`${FRONTEND_URL}/novel/15`, { waitUntil: 'networkidle' });
            }

            await page.waitForTimeout(2000);
            await page.screenshot({ path: 'd:/code/novel-system/frontend/test/screenshots/03-novel-detail.png', fullPage: true });
            console.log('✅ 进入小说详情页');

            // 获取小说标题
            const titleElement = await page.locator('.novel-title, h1').first();
            if (titleElement) {
                novelTitle = await titleElement.textContent();
                console.log(`小说标题: ${novelTitle}`);
            }

            // 步骤4: 查找付费章节
            console.log('\n📸 步骤4: 查找付费章节');

            // 查找带锁的章节
            const lockedChapters = await page.locator('.chapter-item.locked, .locked, [class*="lock"]').all();
            console.log(`找到 ${lockedChapters.length} 个锁定章节`);

            if (lockedChapters.length > 0) {
                // 点击第一个锁定章节
                await lockedChapters[0].click();
                await page.waitForTimeout(1500);
                await page.screenshot({ path: 'd:/code/novel-system/frontend/test/screenshots/04-locked-chapter.png', fullPage: true });
                console.log('✅ 点击锁定章节');
            } else {
                console.log('未找到锁定章节，尝试点击"立即购买"按钮');
                const purchaseBtn = await page.locator('button:has-text("立即购买"), button:has-text("购买")').first();
                if (purchaseBtn) {
                    await purchaseBtn.click();
                    await page.waitForTimeout(1500);
                    await page.screenshot({ path: 'd:/code/novel-system/frontend/test/screenshots/04-purchase-dialog.png', fullPage: true });
                    console.log('✅ 点击购买按钮');
                }
            }

            // 步骤5: 处理购买弹窗
            console.log('\n📸 步骤5: 处理购买弹窗');
            await page.waitForTimeout(1000);

            // 查找购买弹窗
            const dialog = await page.locator('.el-dialog, [class*="purchase"], [class*="dialog"]').first();
            if (dialog) {
                console.log('找到购买弹窗');

                // 选择购买方式（整本购买或单章购买）
                const purchaseOptions = await page.locator('.purchase-option, [class*="option"]').all();
                if (purchaseOptions.length > 0) {
                    console.log(`找到 ${purchaseOptions.length} 个购买选项`);
                    // 选择第一个选项（通常是整本购买）
                    await purchaseOptions[0].click();
                    await page.waitForTimeout(500);
                }

                await page.screenshot({ path: 'd:/code/novel-system/frontend/test/screenshots/05-purchase-options.png', fullPage: true });

                // 点击确认购买按钮
                const confirmBtn = await page.locator('button:has-text("确认购买"), button:has-text("确定"), .el-button--primary').last();
                if (confirmBtn) {
                    await confirmBtn.click();
                    console.log('点击确认购买按钮');
                }
            } else {
                console.log('未找到购买弹窗');
            }

            await page.waitForTimeout(2000);
            await page.screenshot({ path: 'd:/code/novel-system/frontend/test/screenshots/06-purchase-result.png', fullPage: true });

            // 步骤6: 检查购买结果
            console.log('\n📸 步骤6: 检查购买结果');

            // 检查是否有成功提示
            const successMessage = await page.locator('.el-message--success, [class*="success"]').first();
            const errorMessage = await page.locator('.el-message--error, [class*="error"]').first();

            if (successMessage) {
                const msgText = await successMessage.textContent();
                console.log(`✅ 购买成功: ${msgText}`);
            } else if (errorMessage) {
                const msgText = await errorMessage.textContent();
                console.log(`❌ 购买失败: ${msgText}`);
            } else {
                console.log('ℹ️ 未找到明确的购买结果提示');
            }

            // 检查当前页面状态
            const currentUrl = page.url();
            console.log(`当前页面URL: ${currentUrl}`);

            // 如果购买成功，尝试进入章节阅读
            if (currentUrl.includes('/chapter/') || currentUrl.includes('/novel/')) {
                console.log('页面仍在小说相关页面，购买流程完成');
            }

            // 输出所有控制台日志
            console.log('\n' + '='.repeat(70));
            console.log('📋 控制台输出汇总:');
            console.log('='.repeat(70));
            this.consoleLogs.forEach((log, index) => {
                console.log(`${index + 1}. ${log}`);
            });

            if (this.errors.length > 0) {
                console.log('\n❌ 页面错误:');
                this.errors.forEach((err, index) => {
                    console.log(`${index + 1}. ${err}`);
                });
            }

            console.log('\n' + '='.repeat(70));
            console.log('✅ 购买流程测试完成');
            console.log('='.repeat(70));

        } catch (error) {
            console.error('❌ 测试执行失败:', error.message);
            console.error(error.stack);
        } finally {
            await browser.close();
        }
    }
}

// 运行测试
const test = new PurchaseTest();
test.run().catch(console.error);
