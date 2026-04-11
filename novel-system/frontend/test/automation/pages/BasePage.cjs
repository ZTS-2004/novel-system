class BasePage {
    constructor(page) {
        this.page = page;
        this.baseUrl = process.env.FRONTEND_URL || 'http://localhost:5173';
    }

    async open(path) {
        const url = path.startsWith('http') ? path : `${this.baseUrl}${path}`;
        await this.page.goto(url, { waitUntil: 'networkidle' });
        await this.page.waitForTimeout(500);
    }

    async waitForSelector(selector, timeout = 10000) {
        try {
            await this.page.waitForSelector(selector, { timeout });
            return true;
        } catch {
            return false;
        }
    }

    async click(selector, options = {}) {
        const element = await this.page.$(selector);
        if (element) {
            await element.click(options);
            return true;
        }
        throw new Error(`Element not found: ${selector}`);
    }

    async fill(selector, text) {
        const element = await this.page.$(selector);
        if (element) {
            await element.fill(text);
            return true;
        }
        throw new Error(`Input not found: ${selector}`);
    }

    async getText(selector) {
        const element = await this.page.$(selector);
        if (element) {
            return await element.textContent();
        }
        return null;
    }

    async getAttribute(selector, attribute) {
        const element = await this.page.$(selector);
        if (element) {
            return await element.getAttribute(attribute);
        }
        return null;
    }

    async isVisible(selector) {
        const element = await this.page.$(selector);
        if (element) {
            return await element.isVisible();
        }
        return false;
    }

    async isDisabled(selector) {
        const element = await this.page.$(selector);
        if (element) {
            return await element.isDisabled();
        }
        return true;
    }

    async waitForNavigation(action, timeout = 15000) {
        await Promise.all([
            this.page.waitForNavigation({ timeout, waitUntil: 'networkidle' }),
            action()
        ]);
    }

    async scrollTo(selector) {
        const element = await this.page.$(selector);
        if (element) {
            await element.scrollIntoViewIfNeeded();
            return true;
        }
        return false;
    }

    async hover(selector) {
        const element = await this.page.$(selector);
        if (element) {
            await element.hover();
            return true;
        }
        return false;
    }

    async getAllTexts(selector) {
        const elements = await this.page.$$(selector);
        const texts = [];
        for (const el of elements) {
            texts.push(await el.textContent());
        }
        return texts;
    }

    async getCurrentUrl() {
        return this.page.url();
    }

    async takeScreenshot(name) {
        const timestamp = Date.now();
        return await this.page.screenshot({ path: `./reports/screenshots/${name}_${timestamp}.png` });
    }

    async executeScript(script, ...args) {
        return await this.page.evaluate(script, ...args);
    }

    async reload() {
        await this.page.reload({ waitUntil: 'networkidle' });
    }

    async goBack() {
        await this.page.goBack();
    }

    async goForward() {
        await this.page.goForward();
    }

    async getPageContent() {
        return await this.page.content();
    }
}

module.exports = BasePage;