const { chromium } = require('playwright');
const path = require('path');
const fs = require('fs');

class BrowserManager {
    constructor() {
        this.browser = null;
        this.context = null;
        this.page = null;
        this.browserType = 'chromium';
        this.config = {
            headless: false,
            viewport: { width: 1280, height: 720 },
            timeout: 30000,
            retries: 3
        };
    }

    async initialize(browserName = 'chromium', options = {}) {
        this.browserType = browserName;
        const browserOptions = {
            headless: options.headless ?? this.config.headless,
            executablePath: process.env.CHROMIUM_PATH || undefined,
            args: [
                '--disable-dev-shm-usage',
                '--no-sandbox',
                '--disable-setuid-sandbox',
                '--disable-web-security',
                '--disable-features=IsolateOrigins,site-per-process'
            ]
        };

        let browser;
        try {
            browser = await chromium.launch(browserOptions);
        } catch (e) {
            console.log('尝试使用系统Chrome...');
            const chromePaths = [
                'C:\\Program Files\\Google\\Chrome\\Application\\chrome.exe',
                'C:\\Program Files (x86)\\Google\\Chrome\\Application\\chrome.exe',
                process.env.LOCALAPPDATA + '\\Google\\Chrome\\Application\\chrome.exe'
            ];

            for (const chromePath of chromePaths) {
                if (fs.existsSync(chromePath)) {
                    browserOptions.executablePath = chromePath;
                    try {
                        browser = await chromium.launch(browserOptions);
                        console.log(`使用Chrome: ${chromePath}`);
                        break;
                    } catch (e2) {
                        continue;
                    }
                }
            }

            if (!browser) {
                throw new Error('无法启动浏览器，请安装Chrome或运行: npx playwright install chromium');
            }
        }

        this.browser = browser;

        // 使用传入的viewport或默认配置
        const viewport = options.viewport || this.config.viewport;

        this.context = await browser.newContext({
            viewport: viewport,
            ignoreHTTPSErrors: true,
            userAgent: 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36'
        });

        this.page = await this.context.newPage();

        // 将浏览器窗口移动到屏幕左上角
        await this.page.evaluate(({ width, height }) => {
            window.moveTo(0, 0);
            window.resizeTo(width, height);
        }, viewport);

        await this.page.setDefaultTimeout(this.config.timeout);
        await this.page.setDefaultNavigationTimeout(this.config.timeout);

        return { browser: this.browser, context: this.context, page: this.page };
    }

    async takeScreenshot(name, fullPage = false) {
        const screenshotsDir = path.join(__dirname, '../reports/screenshots');
        if (!fs.existsSync(screenshotsDir)) {
            fs.mkdirSync(screenshotsDir, { recursive: true });
        }
        const timestamp = Date.now();
        const filename = `${name}_${timestamp}.png`;
        const filepath = path.join(screenshotsDir, filename);
        await this.page.screenshot({ path: filepath, fullPage });
        return filepath;
    }

    async takeElementScreenshot(selector, name) {
        const screenshotsDir = path.join(__dirname, '../reports/screenshots');
        if (!fs.existsSync(screenshotsDir)) {
            fs.mkdirSync(screenshotsDir, { recursive: true });
        }
        const timestamp = Date.now();
        const filename = `${name}_${timestamp}.png`;
        const filepath = path.join(screenshotsDir, filename);
        const element = await this.page.$(selector);
        if (element) {
            await element.screenshot({ path: filepath });
            return filepath;
        }
        return null;
    }

    async close() {
        if (this.page) await this.page.close();
        if (this.context) await this.context.close();
        if (this.browser) await this.browser.close();
    }

    getPage() {
        return this.page;
    }

    getContext() {
        return this.context;
    }

    async newPage() {
        return await this.context.newPage();
    }

    async resetContext() {
        if (this.context) await this.context.close();
        this.context = await this.browser.newContext({
            viewport: this.config.viewport,
            ignoreHTTPSErrors: true
        });
        this.page = await this.context.newPage();
        return this.page;
    }
}

module.exports = BrowserManager;
