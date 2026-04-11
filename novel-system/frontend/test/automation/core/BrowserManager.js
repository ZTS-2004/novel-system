const { chromium, firefox, webkit } = require('playwright');
const path = require('path');
const fs = require('fs');

class BrowserManager {
    constructor() {
        this.browser = null;
        this.context = null;
        this.page = null;
        this.browserType = 'chromium';
        this.config = {
            headless: true,
            viewport: { width: 1920, height: 1080 },
            timeout: 30000,
            retries: 3
        };
    }

    async initialize(browserName = 'chromium', options = {}) {
        this.browserType = browserName;
        const browserOptions = {
            headless: options.headless ?? this.config.headless,
            args: [
                '--disable-dev-shm-usage',
                '--no-sandbox',
                '--disable-setuid-sandbox',
                '--disable-web-security',
                '--disable-features=IsolateOrigins,site-per-process'
            ]
        };

        let browser;
        switch (browserName.toLowerCase()) {
            case 'firefox':
                browser = await firefox.launch(browserOptions);
                break;
            case 'webkit':
                browser = await webkit.launch(browserOptions);
                break;
            case 'chromium':
            default:
                browser = await chromium.launch(browserOptions);
                break;
        }

        this.browser = browser;
        this.context = await browser.newContext({
            viewport: options.viewport || this.config.viewport,
            ignoreHTTPSErrors: true,
            userAgent: 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36'
        });

        this.page = await this.context.newPage();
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