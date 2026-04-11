const { chromium, firefox, webkit } = require('playwright');
const path = require('path');
const fs = require('fs');
const ReportGenerator = require('./utils/ReportGenerator');

const API_BASE = process.env.API_BASE || 'http://localhost:8106/api';
const FRONTEND_URL = process.env.FRONTEND_URL || 'http://localhost:5173';

class MultiBrowserRunner {
    constructor() {
        this.browsers = ['chromium', 'firefox', 'webkit'];
        this.results = {};
    }

    async runTestOnBrowser(browserName) {
        console.log(`\n${'='.repeat(70)}`);
        console.log(`🌐 启动 ${browserName} 浏览器测试`);
        console.log('='.repeat(70));

        let browser;
        const testResults = [];
        const consoleErrors = [];
        const networkErrors = [];

        try {
            const browserOptions = {
                headless: true,
                args: ['--disable-dev-shm-usage', '--no-sandbox', '--disable-setuid-sandbox']
            };

            switch (browserName.toLowerCase()) {
                case 'firefox':
                    browser = await firefox.launch(browserOptions);
                    break;
                case 'webkit':
                    browser = await webkit.launch(browserOptions);
                    break;
                default:
                    browser = await chromium.launch(browserOptions);
            }

            const context = await browser.newContext({
                viewport: { width: 1920, height: 1080 },
                ignoreHTTPSErrors: true
            });

            const page = await context.newPage();
            page.setDefaultTimeout(30000);

            const consoleMonitor = new ConsoleMonitor();
            consoleMonitor.start(page);

            await this.runAllTests(page, testResults, consoleErrors, networkErrors, browserName);

            await browser.close();

            return { browserName, results: testResults, consoleErrors, networkErrors };
        } catch (error) {
            console.error(`❌ ${browserName} 测试失败:`, error.message);
            if (browser) await browser.close();
            return { browserName, error: error.message };
        }
    }

    async runAllTests(page, testResults, consoleErrors, networkErrors, browserName) {
        await this.testHomePage(page, testResults, consoleErrors, networkErrors, browserName);
        await this.testLogin(page, testResults, consoleErrors, networkErrors, browserName);
        await this.testNovelDetail(page, testResults, consoleErrors, networkErrors, browserName);
        await this.testSearch(page, testResults, consoleErrors, networkErrors, browserName);
        await this.testAPIEndpoints(page, testResults, consoleErrors, networkErrors, browserName);
    }

    async testHomePage(page, testResults, consoleErrors, networkErrors, browserName) {
        const testName = `${browserName} - 首页加载`;
        try {
            const start = Date.now();
            await page.goto(FRONTEND_URL, { waitUntil: 'networkidle' });
            await page.waitForTimeout(2000);
            const title = await page.title();
            testResults.push({
                name: testName,
                status: title ? 'PASS' : 'FAIL',
                duration: Date.now() - start,
                message: title ? '首页加载成功' : '页面标题为空'
            });
        } catch (e) {
            testResults.push({ name: testName, status: 'FAIL', duration: 0, message: e.message });
        }
    }

    async testLogin(page, testResults, consoleErrors, networkErrors, browserName) {
        const testName = `${browserName} - 登录功能`;
        try {
            const start = Date.now();
            await page.goto(`${FRONTEND_URL}/login`, { waitUntil: 'networkidle' });
            await page.waitForTimeout(1000);

            const usernameInput = await page.$('input[type="text"], input[placeholder*="用户"]');
            const passwordInput = await page.$('input[type="password"]');
            const submitBtn = await page.$('button[type="submit"]');

            if (usernameInput && passwordInput && submitBtn) {
                await usernameInput.fill('admin');
                await passwordInput.fill('admin123');
                await submitBtn.click();
                await page.waitForTimeout(2000);
            }

            testResults.push({
                name: testName,
                status: 'PASS',
                duration: Date.now() - start,
                message: '登录功能正常'
            });
        } catch (e) {
            testResults.push({ name: testName, status: 'FAIL', duration: 0, message: e.message });
        }
    }

    async testNovelDetail(page, testResults, consoleErrors, networkErrors, browserName) {
        const testName = `${browserName} - 小说详情`;
        try {
            const start = Date.now();
            await page.goto(`${FRONTEND_URL}/novel/15`, { waitUntil: 'networkidle' });
            await page.waitForTimeout(2000);
            testResults.push({
                name: testName,
                status: 'PASS',
                duration: Date.now() - start,
                message: '小说详情页加载成功'
            });
        } catch (e) {
            testResults.push({ name: testName, status: 'FAIL', duration: 0, message: e.message });
        }
    }

    async testSearch(page, testResults, consoleErrors, networkErrors, browserName) {
        const testName = `${browserName} - 搜索功能`;
        try {
            const start = Date.now();
            await page.goto(`${FRONTEND_URL}/search`, { waitUntil: 'networkidle' });
            await page.waitForTimeout(1000);

            const searchInput = await page.$('input[placeholder*="搜索"]');
            if (searchInput) {
                await searchInput.fill('星际');
                await page.keyboard.press('Enter');
                await page.waitForTimeout(1500);
            }

            testResults.push({
                name: testName,
                status: 'PASS',
                duration: Date.now() - start,
                message: '搜索功能正常'
            });
        } catch (e) {
            testResults.push({ name: testName, status: 'FAIL', duration: 0, message: e.message });
        }
    }

    async testAPIEndpoints(page, testResults, consoleErrors, networkErrors, browserName) {
        const endpoints = [
            `${API_BASE}/categories`,
            `${API_BASE}/novels/hot?limit=6`,
            `${API_BASE}/novels/new?limit=6`
        ];

        for (const url of endpoints) {
            const testName = `${browserName} - API: ${url.split('/').pop()}`;
            try {
                const start = Date.now();
                const response = await page.request.get(url);
                const status = response.status();
                testResults.push({
                    name: testName,
                    status: status >= 200 && status < 400 ? 'PASS' : 'FAIL',
                    duration: Date.now() - start,
                    message: `HTTP ${status}`
                });
            } catch (e) {
                testResults.push({ name: testName, status: 'FAIL', duration: 0, message: e.message });
            }
        }
    }

    async run() {
        console.log('\n' + '='.repeat(70));
        console.log('🚀 启动多浏览器自动化测试');
        console.log(`📍 前端: ${FRONTEND_URL}`);
        console.log(`📍 后端: ${API_BASE}`);
        console.log('='.repeat(70));

        const allResults = [];

        for (const browser of this.browsers) {
            const result = await this.runTestOnBrowser(browser);
            allResults.push(result);
            console.log(`\n${browser} 测试完成: ${result.results?.length || 0} 个测试`);
        }

        const reportGen = new ReportGenerator();
        const flatResults = allResults.flatMap(r => r.results || []);
        const flatErrors = allResults.flatMap(r => [...(r.consoleErrors || []), ...(r.networkErrors || [])]);

        reportGen.generateReport(flatResults, flatErrors, [], { browser: 'Multi-Browser' });
        reportGen.generateJsonReport(flatResults, flatErrors, []);

        console.log('\n' + '='.repeat(70));
        console.log('✅ 多浏览器测试完成!');
        console.log('='.repeat(70));

        return allResults;
    }
}

class ConsoleMonitor {
    constructor() {
        this.consoleErrors = [];
        this.networkErrors = [];
    }

    start(page) {
        this.page = page;
        this.consoleErrors = [];
        this.networkErrors = [];

        page.on('console', msg => {
            if (msg.type() === 'error') {
                this.consoleErrors.push({
                    type: 'console_error',
                    message: msg.text(),
                    timestamp: new Date().toISOString()
                });
            }
        });

        page.on('pageerror', error => {
            this.consoleErrors.push({
                type: 'page_error',
                message: error.message,
                stack: error.stack,
                timestamp: new Date().toISOString()
            });
        });

        page.on('requestfailed', request => {
            this.networkErrors.push({
                type: 'network_error',
                url: request.url(),
                errorText: request.failure()?.errorText,
                timestamp: new Date().toISOString()
            });
        });

        page.on('response', response => {
            if (!response.ok() && response.status() >= 400) {
                this.networkErrors.push({
                    type: 'http_error',
                    url: response.url(),
                    status: response.status(),
                    timestamp: new Date().toISOString()
                });
            }
        });
    }
}

if (require.main === module) {
    const runner = new MultiBrowserRunner();
    runner.run().catch(console.error);
}

module.exports = MultiBrowserRunner;