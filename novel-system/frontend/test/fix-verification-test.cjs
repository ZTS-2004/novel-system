const { chromium } = require('playwright');
const path = require('path');
const fs = require('fs');

const FRONTEND_URL = 'http://localhost:5174';
const screenshotsDir = path.join(__dirname, 'screenshots');
if (!fs.existsSync(screenshotsDir)) {
    fs.mkdirSync(screenshotsDir, { recursive: true });
}

async function runFixVerification() {
    console.log('='.repeat(80));
    console.log('🔧 修复验证测试');
    console.log('='.repeat(80));

    const browser = await chromium.launch({
        headless: false,
        args: ['--disable-dev-shm-usage', '--no-sandbox']
    });

    const context = await browser.newContext({
        viewport: { width: 1920, height: 1080 },
        ignoreHTTPSErrors: true
    });

    const page = await context.newPage();

    // 监听控制台输出
    page.on('console', msg => {
        console.log(`[${msg.type().toUpperCase()}] ${msg.text()}`);
    });

    page.on('pageerror', error => {
        console.error(`[PAGE ERROR] ${error.message}`);
    });

    page.on('requestfailed', request => {
        console.error(`[NETWORK ERROR] ${request.url()}: ${request.failure()?.errorText}`);
    });

    try {
        // 测试1: 检查注册接口
        console.log('\n📋 测试1: 检查注册接口路径');
        await page.goto(`${FRONTEND_URL}/register`, { waitUntil: 'networkidle' });
        await page.waitForTimeout(1000);

        // 填写正确的注册信息（符合验证规则）
        const username = `test${Date.now().toString().slice(-6)}`;
        await page.fill('input[placeholder*="用户名"]', username);
        await page.fill('input[placeholder*="密码"]', 'Test123456');
        await page.fill('input[placeholder*="确认密码"]', 'Test123456');

        await page.screenshot({ path: path.join(screenshotsDir, 'fix_test_register_form.png') });

        // 拦截注册请求
        const [registerResponse] = await Promise.all([
            page.waitForResponse(response => 
                response.url().includes('/users/register') && response.request().method() === 'POST'
            ),
            page.click('button:has-text("立即注册")')
        ]);

        console.log(`注册请求状态: ${registerResponse.status()}`);
        console.log(`注册请求URL: ${registerResponse.url()}`);

        const registerBody = await registerResponse.json().catch(() => null);
        console.log(`注册响应: ${JSON.stringify(registerBody, null, 2)}`);

        await page.waitForTimeout(2000);
        await page.screenshot({ path: path.join(screenshotsDir, 'fix_test_register_result.png') });

        // 测试2: 检查首页API
        console.log('\n📋 测试2: 检查首页API');
        await page.goto(`${FRONTEND_URL}/home`, { waitUntil: 'networkidle' });
        await page.waitForTimeout(2000);

        // 检查是否有500错误
        const responses = await page.evaluate(() => {
            return performance.getEntriesByType('resource')
                .filter(r => r.name.includes('/api/'))
                .map(r => ({
                    url: r.name,
                    status: r.responseStatus
                }));
        });

        console.log('API请求列表:');
        responses.forEach(r => {
            console.log(`  ${r.status} ${r.url}`);
        });

        const errorResponses = responses.filter(r => r.status >= 400);
        if (errorResponses.length > 0) {
            console.log('❌ 发现错误响应:');
            errorResponses.forEach(r => {
                console.log(`  ${r.status} ${r.url}`);
            });
        } else {
            console.log('✅ 所有API请求正常');
        }

        await page.screenshot({ path: path.join(screenshotsDir, 'fix_test_home.png'), fullPage: true });

        // 测试3: 检查小说详情页（使用有效ID）
        console.log('\n📋 测试3: 检查小说详情页');
        // 先获取热门小说列表
        const hotNovelsResponse = await page.evaluate(async () => {
            const res = await fetch('/api/novels/hot?limit=1');
            return res.json();
        });

        if (hotNovelsResponse.code === 200 && hotNovelsResponse.data?.length > 0) {
            const novelId = hotNovelsResponse.data[0].id;
            console.log(`使用小说ID: ${novelId}`);

            await page.goto(`${FRONTEND_URL}/novel/${novelId}`, { waitUntil: 'networkidle' });
            await page.waitForTimeout(2000);

            const title = await page.locator('.novel-title, h1').textContent().catch(() => '未找到标题');
            console.log(`小说标题: ${title}`);

            await page.screenshot({ path: path.join(screenshotsDir, 'fix_test_novel_detail.png'), fullPage: true });
        } else {
            console.log('未获取到热门小说列表');
        }

        // 测试4: 检查路由
        console.log('\n📋 测试4: 检查缺失路由');
        const routesToCheck = ['/recharge', '/admin/novels', '/admin/reviews'];
        for (const route of routesToCheck) {
            await page.goto(`${FRONTEND_URL}${route}`, { waitUntil: 'networkidle' });
            await page.waitForTimeout(1000);

            const currentUrl = page.url();
            const hasRouterWarning = await page.evaluate(() => {
                return window.console.warn && window.console.warn.toString().includes('No match found');
            });

            console.log(`路由 ${route}: ${currentUrl.includes(route) ? '✅ 存在' : '❌ 可能缺失'}`);
        }

        console.log('\n' + '='.repeat(80));
        console.log('✅ 修复验证测试完成');
        console.log('='.repeat(80));

    } catch (error) {
        console.error('❌ 测试失败:', error);
        await page.screenshot({ path: path.join(screenshotsDir, 'fix_test_error.png') });
    } finally {
        await browser.close();
    }
}

runFixVerification().catch(console.error);
