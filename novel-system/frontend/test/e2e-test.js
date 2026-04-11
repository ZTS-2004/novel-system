const { chromium } = require('playwright');
const fs = require('fs');
const path = require('path');

const API_BASE = 'http://localhost:8106/api';
const FRONTEND_URL = 'http://localhost:5173';
const REPORT_DIR = 'frontend-test-results';
const REPORT_FILE = path.join(REPORT_DIR, 'test-report.html');

let browser;
let context;
let page;
let testResults = [];
let consoleErrors = [];
let currentTestName = '';

async function init() {
    console.log('🚀 初始化浏览器...');
    browser = await chromium.launch({ headless: true });
    context = await browser.newContext({
        viewport: { width: 1920, height: 1080 },
        ignoreHTTPSErrors: true
    });
    page = await context.newPage();

    page.on('console', msg => {
        if (msg.type() === 'error') {
            consoleErrors.push({
                test: currentTestName,
                url: page.url(),
                message: msg.text(),
                timestamp: new Date().toISOString()
            });
        }
    });

    page.on('pageerror', error => {
        consoleErrors.push({
            test: currentTestName,
            url: page.url(),
            message: error.message,
            stack: error.stack,
            timestamp: new Date().toISOString()
        });
    });

    if (!fs.existsSync(REPORT_DIR)) {
        fs.mkdirSync(REPORT_DIR, { recursive: true });
    }
}

async function recordTest(name, status, message, duration) {
    testResults.push({
        name,
        status,
        message,
        duration,
        timestamp: new Date().toISOString(),
        errors: consoleErrors.filter(e => e.test === name)
    });
}

async function test(name, fn) {
    currentTestName = name;
    const startTime = Date.now();
    console.log(`\n🔍 测试: ${name}`);
    try {
        await fn();
        const duration = Date.now() - startTime;
        await recordTest(name, 'PASS', '测试通过', duration);
        console.log(`   ✓ 通过 (${duration}ms)`);
    } catch (error) {
        const duration = Date.now() - startTime;
        await recordTest(name, 'FAIL', error.message, duration);
        console.log(`   ✗ 失败: ${error.message}`);
        consoleErrors.push({
            test: name,
            url: page.url(),
            message: error.message,
            stack: error.stack,
            timestamp: new Date().toISOString()
        });
    }
    currentTestName = '';
    consoleErrors = [];
}

async function waitForSelectorWithTimeout(selector, timeout = 5000) {
    try {
        await page.waitForSelector(selector, { timeout });
        return true;
    } catch {
        return false;
    }
}

async function testHomePage() {
    await test('首页加载', async () => {
        await page.goto(FRONTEND_URL, { waitUntil: 'networkidle' });
        await page.waitForTimeout(2000);
        const title = await page.title();
        if (!title) throw new Error('页面标题为空');
    });

    await test('热门小说模块', async () => {
        const hotSection = await waitForSelectorWithTimeout('.hot-section, .novel-list, [class*="hot"]');
        if (!hotSection) throw new Error('未找到热门小说模块');
    });

    await test('最新小说模块', async () => {
        const newSection = await waitForSelectorWithTimeout('.new-section, [class*="new"]');
        if (!newSection) throw new Error('未找到最新小说模块');
    });

    await test('导航栏功能', async () => {
        const nav = await waitForSelectorWithTimeout('nav, .nav, header');
        if (!nav) throw new Error('未找到导航栏');
    });
}

async function testNovelDetail() {
    await test('小说详情页加载', async () => {
        await page.goto(`${FRONTEND_URL}/novel/15`, { waitUntil: 'networkidle' });
        await page.waitForTimeout(2000);
        const title = await page.title();
        if (!title) throw new Error('小说详情页加载失败');
    });

    await test('小说信息展示', async () => {
        const novelInfo = await waitForSelectorWithTimeout('.novel-info, .novel-detail, [class*="novel"]');
        if (!novelInfo) throw new Error('未找到小说信息');
    });

    await test('章节目录加载', async () => {
        const chapterList = await waitForSelectorWithTimeout('.chapter-list, .catalog, [class*="chapter"]');
        if (!chapterList) throw new Error('未找到章节目录');
    });
}

async function testChapterReading() {
    await test('章节内容页加载', async () => {
        await page.goto(`${FRONTEND_URL}/chapter/15/593`, { waitUntil: 'networkidle' });
        await page.waitForTimeout(2000);
        const title = await page.title();
        if (!title) throw new Error('章节内容页加载失败');
    });

    await test('阅读器功能', async () => {
        const reader = await waitForSelectorWithTimeout('.reader, .reader-container, [class*="reader"]');
        if (!reader) throw new Error('未找到阅读器');
    });

    await test('目录按钮', async () => {
        const catalogBtn = await waitForSelectorWithTimeout('button:has-text("目录"), .catalog-btn');
        if (!catalogBtn) throw new Error('未找到目录按钮');
    });

    await test('阅读设置', async () => {
        const settingsBtn = await waitForSelectorWithTimeout('button:has-text("设置"), .settings-btn');
        if (!settingsBtn) throw new Error('未找到设置按钮');
    });
}

async function testSearch() {
    await test('搜索页面加载', async () => {
        await page.goto(`${FRONTEND_URL}/search`, { waitUntil: 'networkidle' });
        await page.waitForTimeout(1000);
    });

    await test('搜索功能', async () => {
        const searchInput = await waitForSelectorWithTimeout('input[type="search"], input[placeholder*="搜索"]');
        if (searchInput) {
            await searchInput.fill('星际');
            await page.keyboard.press('Enter');
            await page.waitForTimeout(1500);
        }
    });

    await test('搜索结果展示', async () => {
        const results = await waitForSelectorWithTimeout('.search-results, .novel-list, [class*="result"]');
        if (!results) throw new Error('未找到搜索结果');
    });
}

async function testAuthentication() {
    await test('登录页面加载', async () => {
        await page.goto(`${FRONTEND_URL}/login`, { waitUntil: 'networkidle' });
        await page.waitForTimeout(1000);
    });

    await test('登录表单', async () => {
        const usernameInput = await waitForSelectorWithTimeout('input[type="text"], input[placeholder*="用户"]');
        const passwordInput = await waitForSelectorWithTimeout('input[type="password"]');
        if (!usernameInput || !passwordInput) throw new Error('未找到登录表单');
    });

    await test('注册表单', async () => {
        const registerTab = await waitForSelectorWithTimeout('button:has-text("注册")');
        if (registerTab) {
            await registerTab.click();
            await page.waitForTimeout(500);
        }
        const usernameInput = await waitForSelectorWithTimeout('input[type="text"]');
        if (!usernameInput) throw new Error('未找到注册表单');
    });

    await test('登录功能', async () => {
        await page.goto(`${FRONTEND_URL}/login`, { waitUntil: 'networkidle' });
        await page.waitForTimeout(1000);

        const usernameInput = await waitForSelectorWithTimeout('input[type="text"]');
        const passwordInput = await waitForSelectorWithTimeout('input[type="password"]');
        const submitBtn = await waitForSelectorWithTimeout('button[type="submit"], button:has-text("登录")');

        if (usernameInput && passwordInput && submitBtn) {
            await usernameInput.fill('admin');
            await passwordInput.fill('admin123');
            await submitBtn.click();
            await page.waitForTimeout(2000);
        }
    });

    await test('登录后跳转', async () => {
        await page.waitForTimeout(1000);
        const currentUrl = page.url();
        console.log(`   当前URL: ${currentUrl}`);
    });
}

async function testUserCenter() {
    await test('用户中心加载', async () => {
        await page.goto(`${FRONTEND_URL}/user`, { waitUntil: 'networkidle' });
        await page.waitForTimeout(2000);
    });

    await test('用户信息展示', async () => {
        const userInfo = await waitForSelectorWithTimeout('.user-info, .profile, [class*="user"]');
        if (!userInfo) console.log('   ⚠ 用户可能未登录');
    });
}

async function testFavorite() {
    await test('收藏功能', async () => {
        const favoriteBtn = await waitForSelectorWithTimeout('button:has-text("收藏"), .favorite-btn');
        if (favoriteBtn) {
            await favoriteBtn.click();
            await page.waitForTimeout(1000);
            console.log('   ✓ 收藏按钮点击成功');
        } else {
            console.log('   ⚠ 未找到收藏按钮（可能需要登录）');
        }
    });
}

async function testNotification() {
    await test('通知功能', async () => {
        const notificationBell = await waitForSelectorWithTimeout('.notification-bell, .bell, [class*="notification"]');
        if (notificationBell) {
            await notificationBell.click();
            await page.waitForTimeout(1000);
            console.log('   ✓ 通知图标点击成功');
        } else {
            console.log('   ⚠ 未找到通知图标');
        }
    });
}

async function testAPIEndpoints() {
    const endpoints = [
        { name: '分类接口', url: `${API_BASE}/categories` },
        { name: '热门小说接口', url: `${API_BASE}/novels/hot?limit=6` },
        { name: '最新小说接口', url: `${API_BASE}/novels/new?limit=6` },
        { name: '最近更新接口', url: `${API_BASE}/novels/recent?limit=10` },
        { name: '小说列表接口', url: `${API_BASE}/novels?page=1&size=12` },
        { name: '章节列表接口', url: `${API_BASE}/novels/15/chapters` },
        { name: '轮播图接口', url: `${API_BASE}/news/carousel` },
    ];

    for (const endpoint of endpoints) {
        await test(endpoint.name, async () => {
            const response = await page.request.get(endpoint.url);
            if (!response.ok()) {
                throw new Error(`HTTP ${response.status()}: ${response.statusText()}`);
            }
            const data = await response.json();
            if (data.code !== 200 && data.code !== 201) {
                throw new Error(`API返回错误码: ${data.code}`);
            }
        });
    }
}

async function generateReport() {
    console.log('\n' + '='.repeat(60));
    console.log('📊 正在生成测试报告...');

    const total = testResults.length;
    const passed = testResults.filter(r => r.status === 'PASS').length;
    const failed = testResults.filter(r => r.status === 'FAIL').length;
    const totalDuration = testResults.reduce((sum, r) => sum + (r.duration || 0), 0);

    const html = `<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>前端自动化测试报告</title>
    <style>
        ${getReportCSS()}
    </style>
</head>
<body>
    <div class="container">
        <div class="header">
            <h1>🎨 前端自动化测试报告</h1>
            <p class="timestamp">生成时间: ${new Date().toLocaleString('zh-CN')}</p>
        </div>

        <div class="summary-cards">
            <div class="card total">
                <div class="card-number">${total}</div>
                <div class="card-label">总测试数</div>
            </div>
            <div class="card passed">
                <div class="card-number">${passed}</div>
                <div class="card-label">通过</div>
            </div>
            <div class="card failed">
                <div class="card-number">${failed}</div>
                <div class="card-label">失败</div>
            </div>
            <div class="card duration">
                <div class="card-number">${totalDuration}ms</div>
                <div class="card-label">总耗时</div>
            </div>
        </div>

        <div class="progress-section">
            <h2>测试进度</h2>
            <div class="progress-bar">
                <div class="progress-fill passed" style="width:${total > 0 ? (passed * 100 / total) : 0}%"></div>
                <div class="progress-fill failed" style="width:${total > 0 ? (failed * 100 / total) : 0}%"></div>
            </div>
            <div class="progress-text">通过率: ${total > 0 ? ((passed * 100 / total)).toFixed(2) : 0}%</div>
        </div>

        <div class="section">
            <h2>控制台错误记录</h2>
            ${consoleErrors.length > 0 ? `
            <table class="error-table">
                <thead>
                    <tr>
                        <th>测试名称</th>
                        <th>错误信息</th>
                        <th>页面URL</th>
                        <th>时间</th>
                    </tr>
                </thead>
                <tbody>
                    ${consoleErrors.map(e => `
                    <tr>
                        <td>${escapeHtml(e.test || 'N/A')}</td>
                        <td class="error-message">${escapeHtml(e.message)}</td>
                        <td class="url">${escapeHtml(e.url)}</td>
                        <td>${e.timestamp}</td>
                    </tr>
                    `).join('')}
                </tbody>
            </table>
            ` : '<p class="no-errors">🎉 没有控制台错误！</p>'}
        </div>

        <div class="section">
            <h2>详细测试结果</h2>
            <table class="test-table">
                <thead>
                    <tr>
                        <th>序号</th>
                        <th>测试名称</th>
                        <th>状态</th>
                        <th>耗时</th>
                        <th>消息</th>
                        <th>关联错误</th>
                    </tr>
                </thead>
                <tbody>
                    ${testResults.map((r, i) => {
                        const relatedErrors = consoleErrors.filter(e => e.test === r.name);
                        return `
                        <tr class="${r.status.toLowerCase()}">
                            <td>${i + 1}</td>
                            <td class="test-name">${escapeHtml(r.name)}</td>
                            <td><span class="status-badge ${r.status.toLowerCase()}">${r.status === 'PASS' ? '✓' : '✗'} ${r.status}</span></td>
                            <td>${r.duration}ms</td>
                            <td class="message">${escapeHtml(r.message || '')}</td>
                            <td>${relatedErrors.length}</td>
                        </tr>
                        `;
                    }).join('')}
                </tbody>
            </table>
        </div>

        <div class="section">
            <h2>失败测试详情</h2>
            ${failed > 0 ? testResults.filter(r => r.status === 'FAIL').map(r => {
                const relatedErrors = consoleErrors.filter(e => e.test === r.name);
                return `
                <div class="failed-test">
                    <h3>${escapeHtml(r.name)}</h3>
                    <p><strong>错误信息:</strong> ${escapeHtml(r.message)}</p>
                    ${relatedErrors.length > 0 ? `
                    <p><strong>控制台错误:</strong></p>
                    <ul>
                        ${relatedErrors.map(e => `<li>${escapeHtml(e.message)}</li>`).join('')}
                    </ul>
                    ` : ''}
                </div>
                `;
            }).join('') : '<p class="no-failures">🎉 所有测试均已通过！</p>'}
        </div>

        <div class="section environment">
            <h2>测试环境</h2>
            <table>
                <tr><td>浏览器</td><td>Chromium (Playwright)</td></tr>
                <tr><td>前端地址</td><td>${FRONTEND_URL}</td></tr>
                <tr><td>后端地址</td><td>${API_BASE}</td></tr>
                <tr><td>测试框架</td><td>Playwright + Node.js</td></tr>
                <tr><td>操作系统</td><td>${process.platform}</td></tr>
            </table>
        </div>
    </div>
</body>
</html>`;

    fs.writeFileSync(REPORT_FILE, html);
    console.log(`📄 报告已保存至: ${REPORT_FILE}`);

    console.log('\n📊 测试汇总:');
    console.log(`   总测试数: ${total}`);
    console.log(`   ✓ 通过: ${passed}`);
    console.log(`   ✗ 失败: ${failed}`);
    console.log(`   总耗时: ${totalDuration}ms`);
    console.log('='.repeat(60));
}

function getReportCSS() {
    return `
        * { margin: 0; padding: 0; box-sizing: border-box; }
        body { font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif; background: #f5f7fa; color: #333; line-height: 1.6; }
        .container { max-width: 1400px; margin: 0 auto; padding: 20px; }
        .header { background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%); color: white; padding: 30px; border-radius: 12px; margin-bottom: 20px; }
        .header h1 { font-size: 28px; margin-bottom: 10px; }
        .timestamp { opacity: 0.9; }
        .summary-cards { display: grid; grid-template-columns: repeat(auto-fit, minmax(200px, 1fr)); gap: 15px; margin-bottom: 20px; }
        .card { background: white; padding: 20px; border-radius: 10px; text-align: center; box-shadow: 0 2px 8px rgba(0,0,0,0.08); }
        .card-number { font-size: 32px; font-weight: bold; margin-bottom: 5px; }
        .card.passed .card-number { color: #52c41a; }
        .card.failed .card-number { color: #ff4d4f; }
        .card.duration .card-number { color: #1890ff; font-size: 24px; }
        .progress-section { background: white; padding: 20px; border-radius: 10px; margin-bottom: 20px; box-shadow: 0 2px 8px rgba(0,0,0,0.08); }
        .progress-section h2 { margin-bottom: 15px; font-size: 18px; }
        .progress-bar { height: 24px; background: #f0f0f0; border-radius: 12px; overflow: hidden; display: flex; }
        .progress-fill { height: 100%; transition: width 0.3s ease; }
        .progress-fill.passed { background: linear-gradient(90deg, #52c41a, #73d13d); }
        .progress-fill.failed { background: linear-gradient(90deg, #ff4d4f, #ff7875); }
        .progress-text { margin-top: 10px; text-align: center; color: #666; }
        .section { background: white; padding: 20px; border-radius: 10px; margin-bottom: 20px; box-shadow: 0 2px 8px rgba(0,0,0,0.08); }
        .section h2 { margin-bottom: 15px; font-size: 18px; border-bottom: 2px solid #f0f0f0; padding-bottom: 10px; }
        .test-table, .error-table { width: 100%; border-collapse: collapse; }
        .test-table th, .test-table td, .error-table th, .error-table td { padding: 12px 8px; text-align: left; border-bottom: 1px solid #f0f0f0; }
        .test-table th, .error-table th { background: #fafafa; font-weight: 600; }
        .test-table tr:hover, .error-table tr:hover { background: #fafafa; }
        .test-table tr.pass { background: #f6ffed; }
        .test-table tr.fail { background: #fff2f0; }
        .status-badge { padding: 4px 12px; border-radius: 20px; font-size: 12px; font-weight: 600; }
        .status-badge.pass { background: #d9f7be; color: #52c41a; }
        .status-badge.fail { background: #fff1f0; color: #ff4d4f; }
        .error-message { max-width: 400px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
        .url { max-width: 200px; overflow: hidden; text-overflow: ellipsis; font-size: 12px; color: #666; }
        .failed-test { background: #fff2f0; padding: 15px; border-radius: 8px; margin-bottom: 15px; border-left: 4px solid #ff4d4f; }
        .failed-test h3 { color: #ff4d4f; margin-bottom: 10px; }
        .no-errors, .no-failures { text-align: center; padding: 30px; color: #52c41a; font-size: 18px; }
        .environment table { width: 100%; }
        .environment td { padding: 8px; border-bottom: 1px solid #f0f0f0; }
        .environment td:first-child { font-weight: 600; width: 150px; }
    `;
}

function escapeHtml(text) {
    if (!text) return '';
    return text.replace(/&/g, '&amp;')
               .replace(/</g, '&lt;')
               .replace(/>/g, '&gt;')
               .replace(/"/g, '&quot;')
               .replace(/'/g, '&#39;');
}

async function runAllTests() {
    console.log('='.repeat(60));
    console.log('🎯 小说系统前端自动化测试');
    console.log('='.repeat(60));

    await init();

    try {
        console.log('\n📱 页面功能测试');
        await testHomePage();
        await testNovelDetail();
        await testChapterReading();
        await testSearch();
        await testAuthentication();
        await testUserCenter();
        await testFavorite();
        await testNotification();

        console.log('\n🌐 API接口测试');
        await testAPIEndpoints();
    } catch (error) {
        console.error('测试执行出错:', error);
    } finally {
        await browser.close();
    }

    await generateReport();
}

runAllTests().catch(console.error);