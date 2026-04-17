const BrowserManager = require('./core/BrowserManager.cjs');
const ConsoleMonitor = require('./core/ConsoleMonitor.cjs');
const { TestRunner } = require('./core/TestRunner.cjs');
const ReportGenerator = require('./utils/ReportGenerator.cjs');
const config = require('./utils/config.cjs');
const runResponsiveTests = require('./tests/ResponsiveTests.cjs');

class ResponsiveTestRunner {
    constructor() {
        this.browserManager = null;
        this.consoleMonitor = null;
        this.reportGenerator = null;
        this.allResults = [];
    }

    async initialize() {
        console.log('\n' + '='.repeat(70));
        console.log('📱 响应式布局测试套件初始化');
        console.log('='.repeat(70));
        console.log(`📍 前端地址: ${config.test.frontendUrl}`);
        console.log(`🌐 浏览器: ${config.test.browser}`);
        console.log('='.repeat(70) + '\n');

        this.browserManager = new BrowserManager();
        await this.browserManager.initialize(config.test.browser, {
            headless: config.test.headless,
            viewport: { width: 1920, height: 1080 }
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

        console.log('\n📂 执行响应式布局测试...');
        TestRunner.reset();
        const runner = await runResponsiveTests(page, this.browserManager, this.consoleMonitor);
        const results = await runner.run(context);
        this.collectResults(results);

        return results;
    }

    collectResults(results) {
        if (results && results.results) {
            this.allResults.push(...results.results);
        }
    }

    async finalize() {
        console.log('\n' + '='.repeat(70));
        console.log('📊 生成测试报告...');
        console.log('='.repeat(70));

        const htmlReport = this.reportGenerator.generateReport(
            this.allResults,
            [],
            [],
            {
                frontendUrl: config.test.frontendUrl,
                browser: config.test.browser,
                testType: 'responsive'
            }
        );

        if (config.reporting.json) {
            this.reportGenerator.generateJsonReport(
                this.allResults,
                [],
                [],
                { ...config.test, testType: 'responsive' }
            );
        }

        if (this.browserManager) {
            await this.browserManager.close();
        }

        this.printSummary();
    }

    printSummary() {
        const total = this.allResults.length;
        const passed = this.allResults.filter(r => r.status === 'PASS').length;
        const failed = this.allResults.filter(r => r.status === 'FAIL').length;
        const passRate = total > 0 ? ((passed / total) * 100).toFixed(2) : 0;

        console.log('\n' + '='.repeat(70));
        console.log('📱 响应式测试完成!');
        console.log('='.repeat(70));
        console.log(`📋 总测试数: ${total}`);
        console.log(`✅ 通过: ${passed}`);
        console.log(`❌ 失败: ${failed}`);
        console.log(`📊 通过率: ${passRate}%`);
        console.log('='.repeat(70));
    }

    async run() {
        try {
            await this.initialize();
            await this.runTests();
            await this.finalize();
        } catch (error) {
            console.error('❌ 测试执行失败:', error.message);
            if (this.browserManager) {
                await this.browserManager.close();
            }
            process.exit(1);
        }
    }
}

if (require.main === module) {
    const runner = new ResponsiveTestRunner();
    runner.run();
}

module.exports = ResponsiveTestRunner;