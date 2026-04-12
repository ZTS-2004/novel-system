const BrowserManager = require('./BrowserManager.cjs');
const ConsoleMonitor = require('./ConsoleMonitor.cjs');
const path = require('path');
const fs = require('fs');

class VisualTestRunner {
    constructor() {
        this.browserManager = null;
        this.consoleMonitor = null;
        this.errors = [];
        this.screenshots = [];
        this.currentStep = 0;
        this.totalSteps = 0;
        this.config = {
            slowMo: 300,           // 每步操作延迟(ms)，降低速度减少闪烁
            stepDelay: 500,        // 步骤间延迟
            highlightDuration: 300, // 高亮显示时间
            screenshotOnError: true,
            headless: false        // 必须非无头模式才能看到效果
        };
    }

    async initialize() {
        console.log('\n' + '🎬'.repeat(35));
        console.log('🎯   可视化UI自动化测试启动中...');
        console.log('🎬'.repeat(35));
        console.log(`⚙️  配置信息:`);
        console.log(`   📌 延迟速度: ${this.config.slowMo}ms`);
        console.log(`   👀 浏览器模式: 可视化（能看到操作过程）`);
        console.log(`   📸 错误时自动截图: ${this.config.screenshotOnError ? '✅' : '❌'}`);
        console.log('⏳ 正在启动浏览器...\n');

        this.browserManager = new BrowserManager();
        await this.browserManager.initialize('chromium', {
            headless: this.config.headless,
            viewport: { width: 1920, height: 1080 }
        });

        const page = this.browserManager.getPage();

        // 设置慢速模式
        await page.setDefaultTimeout(30000);

        // 启动控制台监控
        this.consoleMonitor = new ConsoleMonitor();
        this.consoleMonitor.start(page);

        // 监听页面错误
        page.on('pageerror', (error) => {
            this.errors.push({
                type: 'PAGE_ERROR',
                message: error.message,
                stack: error.stack,
                timestamp: new Date().toLocaleString('zh-CN'),
                url: page.url()
            });
            console.log('\n❌ 页面错误:', error.message);
        });

        // 监听请求失败
        page.on('requestfailed', (request) => {
            this.errors.push({
                type: 'REQUEST_FAILED',
                url: request.url(),
                failure: request.failure()?.errorText,
                method: request.method(),
                timestamp: new Date().toLocaleString('zh-CN')
            });
            console.log(`\n❌ 请求失败: ${request.method()} ${request.url()}`);
        });

        return page;
    }

    // 高亮显示元素（模拟用户视觉焦点）
    async highlightElement(selector) {
        const page = this.browserManager.getPage();
        try {
            await page.evaluate((sel) => {
                const element = document.querySelector(sel);
                if (element) {
                    // 记录原始样式
                    const originalOutline = element.style.outline;
                    const originalTransition = element.style.transition;

                    // 应用高亮样式 - 使用过渡效果减少闪烁
                    element.style.transition = 'outline 0.2s ease-in-out';
                    element.style.outline = '3px solid #ff0000';
                    element.scrollIntoView({ behavior: 'smooth', block: 'center' });

                    // 保存清理函数，不自动移除（由后续操作覆盖）
                    element._originalOutline = originalOutline;
                    element._originalTransition = originalTransition;
                }
            }, selector);

            await this.delay(this.config.highlightDuration);
        } catch (e) {
            // 元素不存在时忽略
        }
    }

    // 延迟函数
    async delay(ms) {
        return new Promise(resolve => setTimeout(resolve, ms));
    }

    // 打印步骤信息
    logStep(stepNum, total, action, target) {
        const progress = `[${stepNum}/${total}]`;
        const progressBar = '█'.repeat(Math.floor((stepNum / total) * 20)) + 
                           '░'.repeat(20 - Math.floor((stepNum / total) * 20));
        
        console.log(`\n${progress} ${progressBar}`);
        console.log(`  🖱️  操作: ${action}`);
        console.log(`  🎯 目标: ${target}`);
    }

    // 安全点击（带高亮和延迟）
    async safeClick(selector, description = '') {
        const page = this.browserManager.getPage();
        this.currentStep++;
        
        this.logStep(this.currentStep, this.totalSteps, '点击', description || selector);
        
        // 高亮元素
        await this.highlightElement(selector);
        
        // 等待元素可见并点击
        try {
            await page.waitForSelector(selector, { state: 'visible', timeout: 10000 });
            await page.click(selector, { delay: 100 }); // 点击时也有延迟
            
            console.log(`  ✅ 点击成功`);
            await this.delay(this.config.stepDelay);
            return true;
        } catch (error) {
            console.log(`  ❌ 点击失败: ${error.message}`);
            
            if (this.config.screenshotOnError) {
                const screenshotPath = await this.takeScreenshot(`error_click_${this.currentStep}`);
                console.log(`  📸 已保存错误截图: ${screenshotPath}`);
            }
            
            this.errors.push({
                type: 'CLICK_ERROR',
                selector: selector,
                description: description,
                error: error.message,
                timestamp: new Date().toLocaleString('zh-CN')
            });
            
            return false;
        }
    }

    // 安全输入（模拟真实打字）
    async safeType(selector, text, description = '', clearFirst = true) {
        const page = this.browserManager.getPage();
        this.currentStep++;
        
        this.logStep(this.currentStep, this.totalSteps, '输入', `${description}: ${text}`);
        
        await this.highlightElement(selector);
        
        try {
            await page.waitForSelector(selector, { state: 'visible', timeout: 10000 });
            
            if (clearFirst) {
                await page.click(selector);
                await page.keyboard.press('Control+A');
                await this.delay(200);
            }
            
            // 逐字输入，模拟真实打字
            for (const char of text) {
                await page.keyboard.type(char, { delay: 50 + Math.random() * 100 });
            }
            
            console.log(`  ✅ 输入成功`);
            await this.delay(this.config.stepDelay);
            return true;
        } catch (error) {
            console.log(`  ❌ 输入失败: ${error.message}`);
            
            if (this.config.screenshotOnError) {
                await this.takeScreenshot(`error_type_${this.currentStep}`);
            }
            
            this.errors.push({
                type: 'TYPE_ERROR',
                selector: selector,
                text: text,
                error: error.message,
                timestamp: new Date().toLocaleString('zh-CN')
            });
            
            return false;
        }
    }

    // 截图
    async takeScreenshot(name) {
        const screenshotsDir = path.join(__dirname, 'reports', 'visual-screenshots');
        if (!fs.existsSync(screenshotsDir)) {
            fs.mkdirSync(screenshotsDir, { recursive: true });
        }
        
        const filename = `${name}_${Date.now()}.png`;
        const filepath = path.join(screenshotsDir, filename);
        
        await this.browserManager.getPage().screenshot({
            path: filepath,
            fullPage: true
        });
        
        this.screenshots.push(filepath);
        return filepath;
    }

    // 导航到页面
    async navigateTo(url, description = '') {
        const page = this.browserManager.getPage();
        this.currentStep++;
        
        this.logStep(this.currentStep, this.totalSteps, '导航', description || url);
        
        try {
            await page.goto(url, { waitUntil: 'networkidle' });
            console.log(`  ✅ 页面加载成功`);
            await this.delay(this.config.stepDelay);
            return true;
        } catch (error) {
            console.log(`  ❌ 页面加载失败: ${error.message}`);
            
            if (this.config.screenshotOnError) {
                await this.takeScreenshot(`error_navigate_${this.currentStep}`);
            }
            
            this.errors.push({
                type: 'NAVIGATION_ERROR',
                url: url,
                error: error.message,
                timestamp: new Date().toLocaleString('zh-CN')
            });
            
            return false;
        }
    }

    // 等待并验证元素
    async waitForAndVerify(selector, description = '', shouldExist = true) {
        const page = this.browserManager.getPage();
        this.currentStep++;
        
        const action = shouldExist ? '验证存在' : '验证不存在';
        this.logStep(this.currentStep, this.totalSteps, action, description || selector);
        
        try {
            if (shouldExist) {
                await page.waitForSelector(selector, { state: 'visible', timeout: 5000 });
                console.log(`  ✅ 元素存在`);
                
                // 高亮显示找到的元素
                await this.highlightElement(selector);
            } else {
                await page.waitForSelector(selector, { state: 'hidden', timeout: 5000 }).catch(() => {});
                const exists = await page.$(selector);
                if (!exists) {
                    console.log(`  ✅ 元素不存在（符合预期）`);
                } else {
                    console.log(`  ⚠️  元素仍然存在`);
                }
            }
            
            await this.delay(300);
            return true;
        } catch (error) {
            console.log(`  ❌ 验证失败: ${error.message}`);
            return false;
        }
    }

    // 执行完整的测试流程
    async runVisualTestFlow(testName, testFunction) {
        console.log('\n' + '═'.repeat(70));
        console.log(`📋 开始测试: ${testName}`);
        console.log('═'.repeat(70));
        
        this.currentStep = 0;
        this.totalSteps = testFunction.stepCount || 10; // 预估步骤数
        
        const startTime = Date.now();
        
        try {
            await testFunction(this);
            
            const duration = ((Date.now() - startTime) / 1000).toFixed(1);
            console.log(`\n✅ 测试 [${testName}] 完成，耗时: ${duration}s`);
            
            // 最终截图
            await this.takeScreenshot(`${testName}_completed`);
            
            return {
                success: true,
                duration: duration,
                errors: []
            };
        } catch (error) {
            const duration = ((Date.now() - startTime) / 1000).toFixed(1);
            console.log(`\n❌ 测试 [${testName}] 失败: ${error.message}`);
            console.log(error.stack);
            
            // 错误截图
            await this.takeScreenshot(`${testName}_error`);
            
            return {
                success: false,
                duration: duration,
                errors: [{ message: error.message, stack: error.stack }]
            };
        }
    }

    // 生成测试报告
    generateReport(testResults) {
        const reportTime = new Date().toLocaleString('zh-CN');
        const totalErrors = this.errors.length;
        const totalScreenshots = this.screenshots.length;
        
        let report = `
╔══════════════════════════════════════════════════════════════╗
║           可视化自动化测试报告 - ${reportTime}              ║
╠══════════════════════════════════════════════════════════════╣
║  📊 测试统计                                                 ║
╠══════════════════════════════════════════════════════════════╣
`;
        
        for (const result of testResults) {
            const status = result.success ? '✅ 通过' : '❌ 失败';
            report += `║  ${status} | ${result.name.padEnd(25)} | 耗时: ${result.duration}s\n`;
        }
        
        report += `╠══════════════════════════════════════════════════════════════╣\n`;
        report += `║  🐛 错误总数: ${totalErrors}\n`;
        report += `║  📸 截图数量: ${totalScreenshots}\n`;
        
        if (totalErrors > 0) {
            report += `╠══════════════════════════════════════════════════════════════╣\n`;
            report += `║  ❌ 错误详情:\n`;
            
            this.errors.slice(-5).forEach((error, index) => {
                report += `║  ${index + 1}. [${error.type}] ${error.message || error.error || error.selector}\n`;
                if (error.timestamp) {
                    report += `║     时间: ${error.timestamp}\n`;
                }
            });
            
            if (this.errors.length > 5) {
                report += `║  ... 还有 ${this.errors.length - 5} 个错误\n`;
            }
        }
        
        if (totalScreenshots > 0) {
            report += `╠══════════════════════════════════════════════════════════════╣\n`;
            report += `║  📸 截图位置:\n`;
            this.screenshots.slice(-3).forEach(screenshot => {
                report += `║  - ${path.basename(screenshot)}\n`;
            });
        }
        
        report += `╚══════════════════════════════════════════════════════════════╝\n`;
        
        console.log(report);
        
        return report;
    }

    async close() {
        if (this.browserManager) {
            await this.browserManager.close();
        }
    }
}

module.exports = VisualTestRunner;
