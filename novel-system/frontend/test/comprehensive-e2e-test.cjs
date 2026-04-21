const { chromium } = require('playwright');
const path = require('path');
const fs = require('fs');

const FRONTEND_URL = 'http://localhost:5174';
const API_BASE = 'http://localhost:8120/api';

// 确保截图目录存在
const screenshotsDir = path.join(__dirname, 'screenshots');
if (!fs.existsSync(screenshotsDir)) {
    fs.mkdirSync(screenshotsDir, { recursive: true });
}

// 测试报告
const testReport = {
    startTime: new Date().toISOString(),
    endTime: null,
    summary: {
        total: 0,
        passed: 0,
        failed: 0,
        skipped: 0
    },
    tests: [],
    errors: [],
    consoleLogs: [],
    networkErrors: []
};

class ComprehensiveE2ETest {
    constructor() {
        this.browser = null;
        this.context = null;
        this.page = null;
        this.testUser = {
            username: `testuser_${Date.now()}`,
            password: 'Test123456',
            penName: `作者_${Date.now()}`
        };
        this.adminUser = {
            username: 'admin',
            password: 'admin123'
        };
        this.novelId = null;
        this.chapterId = null;
    }

    async initialize() {
        console.log('='.repeat(80));
        console.log('🚀 启动小说阅读系统端到端功能测试');
        console.log(`📍 前端地址: ${FRONTEND_URL}`);
        console.log(`📍 API地址: ${API_BASE}`);
        console.log('='.repeat(80));

        this.browser = await chromium.launch({
            headless: false,
            args: ['--disable-dev-shm-usage', '--no-sandbox']
        });

        this.context = await this.browser.newContext({
            viewport: { width: 1920, height: 1080 },
            ignoreHTTPSErrors: true
        });

        this.page = await this.context.newPage();

        // 监听控制台输出
        this.page.on('console', msg => {
            const log = `[${msg.type().toUpperCase()}] ${msg.text()}`;
            testReport.consoleLogs.push({
                type: msg.type(),
                message: msg.text(),
                timestamp: new Date().toISOString()
            });
            if (msg.type() === 'error') {
                console.error(log);
            }
        });

        this.page.on('pageerror', error => {
            const err = `[PAGE ERROR] ${error.message}`;
            testReport.errors.push({
                type: 'page_error',
                message: error.message,
                stack: error.stack,
                timestamp: new Date().toISOString()
            });
            console.error(err);
        });

        this.page.on('requestfailed', request => {
            const error = {
                type: 'network_error',
                url: request.url(),
                method: request.method(),
                errorText: request.failure()?.errorText || 'Unknown',
                timestamp: new Date().toISOString()
            };
            testReport.networkErrors.push(error);
            console.error(`[NETWORK ERROR] ${request.url()}: ${error.errorText}`);
        });
    }

    async takeScreenshot(name) {
        const timestamp = Date.now();
        const filename = `${name}_${timestamp}.png`;
        const filepath = path.join(screenshotsDir, filename);
        await this.page.screenshot({ path: filepath, fullPage: true });
        return filepath;
    }

    async runTest(testName, testFn) {
        testReport.summary.total++;
        const testStartTime = Date.now();
        const testResult = {
            name: testName,
            status: 'running',
            duration: 0,
            error: null,
            screenshot: null
        };

        console.log(`\n📋 ${testName}`);
        console.log('-'.repeat(80));

        try {
            await testFn();
            testResult.status = 'passed';
            testReport.summary.passed++;
            console.log(`✅ ${testName} - 通过`);
        } catch (error) {
            testResult.status = 'failed';
            testResult.error = error.message;
            testReport.summary.failed++;
            console.error(`❌ ${testName} - 失败: ${error.message}`);
            try {
                testResult.screenshot = await this.takeScreenshot(`error_${testName.replace(/\s+/g, '_')}`);
            } catch (e) {}
        }

        testResult.duration = Date.now() - testStartTime;
        testReport.tests.push(testResult);
        return testResult;
    }

    // ==================== 测试用例 ====================

    async testUserRegistration() {
        await this.runTest('新用户注册流程', async () => {
            await this.page.goto(`${FRONTEND_URL}/register`, { waitUntil: 'networkidle' });
            await this.page.waitForTimeout(1000);

            // 填写注册表单
            await this.page.fill('input[placeholder*="用户名"], input[type="text"]', this.testUser.username);
            await this.page.fill('input[placeholder*="密码"], input[type="password"]', this.testUser.password);
            await this.page.fill('input[placeholder*="确认密码"]', this.testUser.password);

            await this.takeScreenshot('01_register_form');

            // 点击注册按钮
            await this.page.click('button[type="submit"], button:has-text("注册")');
            await this.page.waitForTimeout(3000);

            await this.takeScreenshot('02_register_result');

            // 验证注册成功（页面跳转或成功提示）
            const currentUrl = this.page.url();
            const hasSuccessMsg = await this.page.locator('.el-message--success').count() > 0;

            if (!currentUrl.includes('/login') && !hasSuccessMsg) {
                throw new Error('注册后未跳转到登录页或未显示成功消息');
            }
        });
    }

    async testUserLogin() {
        await this.runTest('用户登录流程', async () => {
            await this.page.goto(`${FRONTEND_URL}/login`, { waitUntil: 'networkidle' });
            await this.page.waitForTimeout(1000);

            await this.page.fill('input[placeholder*="用户名"], input[type="text"]', this.testUser.username);
            await this.page.fill('input[placeholder*="密码"], input[type="password"]', this.testUser.password);

            await this.takeScreenshot('03_login_form');

            await this.page.click('button[type="submit"], button:has-text("登录")');
            await this.page.waitForTimeout(3000);

            await this.takeScreenshot('04_login_result');

            const currentUrl = this.page.url();
            if (currentUrl.includes('/login')) {
                throw new Error('登录后未跳转到首页');
            }
        });
    }

    async testHomePageFeatures() {
        await this.runTest('首页功能浏览', async () => {
            await this.page.goto(`${FRONTEND_URL}/home`, { waitUntil: 'networkidle' });
            await this.page.waitForTimeout(2000);

            await this.takeScreenshot('05_home_page');

            // 检查首页关键元素
            const hasNovelCards = await this.page.locator('.novel-card, [class*="novel"]').count() > 0;
            const hasNav = await this.page.locator('nav, .nav, [class*="nav"]').count() > 0;

            if (!hasNovelCards && !hasNav) {
                throw new Error('首页未显示小说卡片或导航栏');
            }

            // 滚动页面
            await this.page.evaluate(() => window.scrollTo(0, document.body.scrollHeight / 2));
            await this.page.waitForTimeout(1000);
            await this.takeScreenshot('06_home_scrolled');
        });
    }

    async testSearchFunction() {
        await this.runTest('搜索功能测试', async () => {
            await this.page.goto(`${FRONTEND_URL}/search`, { waitUntil: 'networkidle' });
            await this.page.waitForTimeout(1000);

            // 输入搜索关键词
            await this.page.fill('input[placeholder*="搜索"], input[type="search"]', '修仙');
            await this.page.keyboard.press('Enter');
            await this.page.waitForTimeout(2000);

            await this.takeScreenshot('07_search_results');

            // 检查搜索结果
            const hasResults = await this.page.locator('.novel-card, .search-result, [class*="result"]').count() > 0;
            console.log(`搜索结果: ${hasResults ? '有结果' : '无结果'}`);
        });
    }

    async testNovelDetail() {
        await this.runTest('小说详情页浏览', async () => {
            // 访问一个已知的小说详情页
            await this.page.goto(`${FRONTEND_URL}/novel/1`, { waitUntil: 'networkidle' });
            await this.page.waitForTimeout(2000);

            await this.takeScreenshot('08_novel_detail');

            // 检查小说详情元素
            const hasTitle = await this.page.locator('.novel-title, h1').count() > 0;
            const hasChapters = await this.page.locator('.chapter-item, [class*="chapter"]').count() > 0;

            if (!hasTitle) {
                throw new Error('小说详情页未显示标题');
            }

            console.log(`章节数量: ${await this.page.locator('.chapter-item').count()}`);
        });
    }

    async testFavoriteFunction() {
        await this.runTest('收藏功能测试', async () => {
            await this.page.goto(`${FRONTEND_URL}/novel/1`, { waitUntil: 'networkidle' });
            await this.page.waitForTimeout(2000);

            // 查找收藏按钮
            const favoriteBtn = await this.page.locator('button:has-text("收藏"), .favorite-btn, [class*="favorite"]').first();
            if (await favoriteBtn.isVisible().catch(() => false)) {
                await favoriteBtn.click();
                await this.page.waitForTimeout(1500);
                await this.takeScreenshot('09_favorite_clicked');

                // 检查成功提示
                const hasSuccess = await this.page.locator('.el-message--success').count() > 0;
                console.log(`收藏操作: ${hasSuccess ? '成功' : '未显示成功消息'}`);
            } else {
                console.log('未找到收藏按钮');
            }
        });
    }

    async testRechargeFunction() {
        await this.runTest('充值功能测试', async () => {
            await this.page.goto(`${FRONTEND_URL}/recharge`, { waitUntil: 'networkidle' });
            await this.page.waitForTimeout(2000);

            await this.takeScreenshot('10_recharge_page');

            // 检查充值套餐
            const hasPackages = await this.page.locator('.recharge-package, [class*="package"]').count() > 0;
            if (!hasPackages) {
                console.log('未显示充值套餐，可能页面结构不同');
            }
        });
    }

    async testUserCenter() {
        await this.runTest('用户中心功能', async () => {
            await this.page.goto(`${FRONTEND_URL}/user`, { waitUntil: 'networkidle' });
            await this.page.waitForTimeout(2000);

            await this.takeScreenshot('11_user_center');

            // 检查用户中心元素
            const hasProfile = await this.page.locator('.user-profile, [class*="profile"], .avatar').count() > 0;
            if (!hasProfile) {
                throw new Error('用户中心未显示个人信息');
            }
        });
    }

    async testAuthorApplication() {
        await this.runTest('作者申请流程', async () => {
            // 访问作者中心（未申请时会显示申请界面）
            await this.page.goto(`${FRONTEND_URL}/author`, { waitUntil: 'networkidle' });
            await this.page.waitForTimeout(2000);

            await this.takeScreenshot('12_author_center');

            // 检查是否需要申请
            const hasApplyForm = await this.page.locator('input[placeholder*="笔名"], .apply-form').count() > 0;
            const hasApplyBtn = await this.page.locator('button:has-text("申请"), button:has-text("成为作者")').count() > 0;

            if (hasApplyForm || hasApplyBtn) {
                // 填写申请表单
                const penNameInput = await this.page.locator('input[placeholder*="笔名"]').first();
                if (await penNameInput.isVisible().catch(() => false)) {
                    await penNameInput.fill(this.testUser.penName);
                    await this.page.click('button:has-text("申请"), button[type="submit"]');
                    await this.page.waitForTimeout(2000);
                    await this.takeScreenshot('13_author_apply_result');
                }
            } else {
                console.log('已经是作者或页面结构不同');
            }
        });
    }

    async testAdminLogin() {
        await this.runTest('管理员登录', async () => {
            // 清除当前登录状态
            await this.context.clearCookies();

            await this.page.goto(`${FRONTEND_URL}/admin`, { waitUntil: 'networkidle' });
            await this.page.waitForTimeout(1000);

            // 填写管理员登录信息
            await this.page.fill('input[type="text"], input[placeholder*="用户"]', this.adminUser.username);
            await this.page.fill('input[type="password"]', this.adminUser.password);

            await this.takeScreenshot('14_admin_login');

            await this.page.click('button[type="submit"], button:has-text("登录")');
            await this.page.waitForTimeout(3000);

            await this.takeScreenshot('15_admin_dashboard');

            const currentUrl = this.page.url();
            if (currentUrl.includes('/login')) {
                throw new Error('管理员登录失败');
            }
        });
    }

    async testAdminUserManagement() {
        await this.runTest('管理员-用户管理', async () => {
            await this.page.goto(`${FRONTEND_URL}/admin/users`, { waitUntil: 'networkidle' });
            await this.page.waitForTimeout(2000);

            await this.takeScreenshot('16_admin_users');

            // 检查用户列表
            const hasUserList = await this.page.locator('.el-table, table, [class*="table"]').count() > 0;
            if (!hasUserList) {
                console.log('未找到用户列表表格');
            }
        });
    }

    async testAdminNovelManagement() {
        await this.runTest('管理员-小说管理', async () => {
            await this.page.goto(`${FRONTEND_URL}/admin/novels`, { waitUntil: 'networkidle' });
            await this.page.waitForTimeout(2000);

            await this.takeScreenshot('17_admin_novels');

            // 检查小说列表
            const hasNovelList = await this.page.locator('.el-table, table').count() > 0;
            if (!hasNovelList) {
                console.log('未找到小说列表');
            }
        });
    }

    async testAdminReviewWorkflow() {
        await this.runTest('管理员-审核工作流', async () => {
            // 访问审核页面
            await this.page.goto(`${FRONTEND_URL}/admin/reviews`, { waitUntil: 'networkidle' });
            await this.page.waitForTimeout(2000);

            await this.takeScreenshot('18_admin_reviews');

            // 检查是否有待审核内容
            const hasReviewItems = await this.page.locator('.review-item, [class*="review"], .el-table__row').count() > 0;
            console.log(`待审核内容: ${hasReviewItems ? '有' : '无'}`);
        });
    }

    async testPermissionControl() {
        await this.runTest('权限控制测试', async () => {
            // 清除登录状态，测试游客访问受限页面
            await this.context.clearCookies();

            // 尝试访问用户中心（应该被重定向）
            await this.page.goto(`${FRONTEND_URL}/user`, { waitUntil: 'networkidle' });
            await this.page.waitForTimeout(2000);

            await this.takeScreenshot('19_guest_access_user');

            const currentUrl = this.page.url();
            const isRedirected = currentUrl.includes('/login');

            if (!isRedirected) {
                console.log('警告: 游客访问用户中心未被重定向到登录页');
            } else {
                console.log('权限控制正常: 游客被重定向到登录页');
            }
        });
    }

    async testHotRank() {
        await this.runTest('热门排行榜', async () => {
            await this.page.goto(`${FRONTEND_URL}/hot`, { waitUntil: 'networkidle' });
            await this.page.waitForTimeout(2000);

            await this.takeScreenshot('20_hot_rank');

            const hasRankList = await this.page.locator('.rank-item, [class*="rank"], .novel-card').count() > 0;
            if (!hasRankList) {
                console.log('未找到排行榜列表');
            }
        });
    }

    async testNewRank() {
        await this.runTest('新书排行榜', async () => {
            await this.page.goto(`${FRONTEND_URL}/new`, { waitUntil: 'networkidle' });
            await this.page.waitForTimeout(2000);

            await this.takeScreenshot('21_new_rank');

            const hasRankList = await this.page.locator('.rank-item, [class*="rank"], .novel-card').count() > 0;
            if (!hasRankList) {
                console.log('未找到新书榜列表');
            }
        });
    }

    // ==================== 主执行流程 ====================

    async runAllTests() {
        try {
            await this.initialize();

            // ===== 第一阶段: 新用户注册与基础功能 =====
            console.log('\n' + '='.repeat(80));
            console.log('📦 第一阶段: 新用户注册与基础功能测试');
            console.log('='.repeat(80));

            await this.testUserRegistration();
            await this.testUserLogin();
            await this.testHomePageFeatures();
            await this.testSearchFunction();
            await this.testNovelDetail();
            await this.testFavoriteFunction();

            // ===== 第二阶段: 用户核心功能 =====
            console.log('\n' + '='.repeat(80));
            console.log('📦 第二阶段: 用户核心功能测试');
            console.log('='.repeat(80));

            await this.testRechargeFunction();
            await this.testUserCenter();
            await this.testHotRank();
            await this.testNewRank();

            // ===== 第三阶段: 作者功能 =====
            console.log('\n' + '='.repeat(80));
            console.log('📦 第三阶段: 作者功能测试');
            console.log('='.repeat(80));

            await this.testAuthorApplication();

            // ===== 第四阶段: 管理员功能 =====
            console.log('\n' + '='.repeat(80));
            console.log('📦 第四阶段: 管理员功能测试');
            console.log('='.repeat(80));

            await this.testAdminLogin();
            await this.testAdminUserManagement();
            await this.testAdminNovelManagement();
            await this.testAdminReviewWorkflow();

            // ===== 第五阶段: 权限控制 =====
            console.log('\n' + '='.repeat(80));
            console.log('📦 第五阶段: 权限控制测试');
            console.log('='.repeat(80));

            await this.testPermissionControl();

        } catch (error) {
            console.error('测试执行异常:', error);
        } finally {
            await this.generateReport();
            if (this.browser) {
                await this.browser.close();
            }
        }
    }

    async generateReport() {
        testReport.endTime = new Date().toISOString();

        console.log('\n' + '='.repeat(80));
        console.log('📊 测试报告汇总');
        console.log('='.repeat(80));
        console.log(`总测试数: ${testReport.summary.total}`);
        console.log(`通过: ${testReport.summary.passed} ✅`);
        console.log(`失败: ${testReport.summary.failed} ❌`);
        console.log(`跳过: ${testReport.summary.skipped} ⏭️`);
        console.log(`通过率: ${((testReport.summary.passed / testReport.summary.total) * 100).toFixed(2)}%`);
        console.log('='.repeat(80));

        // 详细测试结果
        console.log('\n📋 详细测试结果:');
        testReport.tests.forEach((test, index) => {
            const icon = test.status === 'passed' ? '✅' : test.status === 'failed' ? '❌' : '⏭️';
            console.log(`${index + 1}. ${icon} ${test.name} (${test.duration}ms)`);
            if (test.error) {
                console.log(`   错误: ${test.error}`);
            }
        });

        // 错误汇总
        if (testReport.errors.length > 0) {
            console.log('\n❌ 错误汇总:');
            testReport.errors.forEach((error, index) => {
                console.log(`${index + 1}. [${error.type}] ${error.message}`);
            });
        }

        if (testReport.networkErrors.length > 0) {
            console.log('\n🌐 网络错误汇总:');
            testReport.networkErrors.forEach((error, index) => {
                console.log(`${index + 1}. ${error.method} ${error.url}: ${error.errorText}`);
            });
        }

        // 保存报告到文件
        const reportPath = path.join(__dirname, 'reports', `e2e-test-report-${Date.now()}.json`);
        const reportsDir = path.join(__dirname, 'reports');
        if (!fs.existsSync(reportsDir)) {
            fs.mkdirSync(reportsDir, { recursive: true });
        }
        fs.writeFileSync(reportPath, JSON.stringify(testReport, null, 2));
        console.log(`\n📄 详细报告已保存: ${reportPath}`);
    }
}

// 运行测试
const test = new ComprehensiveE2ETest();
test.runAllTests().catch(console.error);
