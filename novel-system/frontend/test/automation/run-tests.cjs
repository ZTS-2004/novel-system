const BrowserManager = require('./core/BrowserManager.cjs');
const ConsoleMonitor = require('./core/ConsoleMonitor.cjs');
const { TestRunner } = require('./core/TestRunner.cjs');
const ReportGenerator = require('./utils/ReportGenerator.cjs');
const config = require('./utils/config.cjs');
const {
    runHomeTests,
    runLoginTests,
    runNovelDetailTests,
    runChapterTests,
    runSearchTests,
    runUserCenterTests,
    runAPITests
} = require('./tests/index.cjs');

class AutomationTestSuite {
    constructor() {
        this.browserManager = null;
        this.consoleMonitor = null;
        this.reportGenerator = null;
        this.allResults = [];
        this.allConsoleErrors = [];
        this.allNetworkErrors = [];
    }

    async initialize() {
        console.log('\n' + '='.repeat(70));
        console.log('🎯 小说系统自动化测试套件初始化');
        console.log('='.repeat(70));
        console.log(`📍 前端地址: ${config.test.frontendUrl}`);
        console.log(`📍 后端地址: ${config.test.backendUrl}`);
        console.log(`🌐 浏览器: ${config.test.browser}`);
        console.log(`📐 视口: ${config.test.viewport.width}x${config.test.viewport.height}`);
        console.log(`⏱ 超时: ${config.test.timeout}ms`);
        console.log('='.repeat(70) + '\n');

        this.browserManager = new BrowserManager();
        await this.browserManager.initialize(config.test.browser, {
            headless: config.test.headless,
            viewport: config.test.viewport
        });

        this.consoleMonitor = new ConsoleMonitor();
        this.consoleMonitor.start(this.browserManager.getPage());

        this.reportGenerator = new ReportGenerator();
    }

    async runTests() {
        const page = this.browserManager.getPage();
        const context = {
            browserManager: this.browserManager,
            consoleMonitor: this.consoleMonitor
        };

        if (config.modules.home) {
            console.log('\n📂 执行首页模块测试...');
            TestRunner.reset();
            const homeRunner = await runHomeTests(page, this.browserManager, this.consoleMonitor);
            const homeResults = await homeRunner.run(context);
            this.collectResults(homeResults);
        }

        if (config.modules.login) {
            console.log('\n📂 执行登录模块测试...');
            TestRunner.reset();
            const loginRunner = await runLoginTests(page, this.browserManager, this.consoleMonitor);
            const loginResults = await loginRunner.run(context);
            this.collectResults(loginResults);
        }

        if (config.modules.novelDetail) {
            console.log('\n📂 执行小说详情模块测试...');
            TestRunner.reset();
            const novelRunner = await runNovelDetailTests(page, this.browserManager, this.consoleMonitor);
            const novelResults = await novelRunner.run(context);
            this.collectResults(novelResults);
        }

        if (config.modules.chapter) {
            console.log('\n📂 执行章节阅读模块测试...');
            TestRunner.reset();
            const chapterRunner = await runChapterTests(page, this.browserManager, this.consoleMonitor);
            const chapterResults = await chapterRunner.run(context);
            this.collectResults(chapterResults);
        }

        if (config.modules.search) {
            console.log('\n📂 执行搜索模块测试...');
            TestRunner.reset();
            const searchRunner = await runSearchTests(page, this.browserManager, this.consoleMonitor);
            const searchResults = await searchRunner.run(context);
            this.collectResults(searchResults);
        }

        if (config.modules.userCenter) {
            console.log('\n📂 执行用户中心模块测试...');
            TestRunner.reset();
            const userRunner = await runUserCenterTests(page, this.browserManager, this.consoleMonitor);
            const userResults = await userRunner.run(context);
            this.collectResults(userResults);
        }

        if (config.modules.api) {
            console.log('\n📂 执行API接口测试...');
            TestRunner.reset();
            const apiRunner = await runAPITests(page, this.browserManager, this.consoleMonitor);
            const apiResults = await apiRunner.run(context);
            this.collectResults(apiResults);
        }
    }

    collectResults(results) {
        if (results && results.results) {
            this.allResults.push(...results.results);
            const errors = this.consoleMonitor.getErrors();
            this.allConsoleErrors.push(...errors.consoleErrors);
            this.allNetworkErrors.push(...errors.networkErrors);
        }
    }

    async finalize() {
        console.log('\n' + '='.repeat(70));
        console.log('📊 生成测试报告...');
        console.log('='.repeat(70));

        const htmlReport = this.reportGenerator.generateReport(
            this.allResults,
            this.allConsoleErrors,
            this.allNetworkErrors,
            {
                frontendUrl: config.test.frontendUrl,
                backendUrl: config.test.backendUrl,
                browser: config.test.browser
            }
        );

        if (config.reporting.json) {
            this.reportGenerator.generateJsonReport(
                this.allResults,
                this.allConsoleErrors,
                this.allNetworkErrors,
                config.test
            );
        }

        if (this.browserManager) {
            await this.browserManager.close();
        }

        console.log('\n' + '='.repeat(70));
        console.log('✅ 测试完成！');
        console.log('='.repeat(70));
        const passed = this.allResults.filter(r => r.status === 'PASS').length;
        const failed = this.allResults.filter(r => r.status === 'FAIL').length;
        console.log(`📊 总测试数: ${this.allResults.length}`);
        console.log(`✅ 通过: ${passed}`);
        console.log(`❌ 失败: ${failed}`);
        console.log(`🐛 控制台错误: ${this.allConsoleErrors.length}`);
        console.log(`🌐 网络错误: ${this.allNetworkErrors.length}`);
        console.log(`📄 报告位置: ${htmlReport}`);
        console.log('='.repeat(70) + '\n');

        return {
            passed: passed,
            failed: failed,
            total: this.allResults.length,
            passRate: this.allResults.length > 0
                ? ((passed / this.allResults.length) * 100).toFixed(2)
                : 0
        };
    }

    async run() {
        try {
            await this.initialize();
            await this.runTests();
            return await this.finalize();
        } catch (error) {
            console.error('\n❌ 测试执行失败:', error.message);
            console.error(error.stack);
            throw error;
        }
    }
}

async function main() {
    const suite = new AutomationTestSuite();
    const result = await suite.run();
    process.exit(result.failed > 0 ? 1 : 0);
}

if (require.main === module) {
    main().catch(console.error);
}

module.exports = AutomationTestSuite;