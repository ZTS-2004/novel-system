const BasePage = require('./BasePage.cjs');

class ChapterPage extends BasePage {
    constructor(page) {
        super(page);
        this.selectors = {
            chapterTitle: '.chapter-title, h1, [class*="title"]',
            chapterContent: '.chapter-content, .content, [class*="content"]',
            prevChapter: 'button:has-text("上一章"), .prev-btn, a:has-text("上一章")',
            nextChapter: 'button:has-text("下一章"), .next-btn, a:has-text("下一章")',
            catalogBtn: 'button:has-text("目录"), .catalog-btn',
            settingsBtn: 'button:has-text("设置"), .settings-btn',
            fontIncrease: 'button:has-text("放大"), .font-increase',
            fontDecrease: 'button:has-text("缩小"), .font-decrease',
            nightMode: 'button:has-text("夜间"), .night-mode',
            purchaseModal: '.purchase-modal, [class*="purchase"]',
            confirmPurchase: 'button:has-text("确认购买"), .confirm-purchase'
        };
    }

    async load(novelId, chapterId) {
        await this.open(`/novel/${novelId}/chapter/${chapterId}`);
    }

    async isLoaded() {
        await this.page.waitForLoadState('networkidle');
        return await this.isVisible(this.selectors.chapterContent);
    }

    async getChapterTitle() {
        return await this.getText(this.selectors.chapterTitle);
    }

    async getChapterContent() {
        return await this.getText(this.selectors.chapterContent);
    }

    async hasContent() {
        const content = await this.getText(this.selectors.chapterContent);
        return content && content.length > 0;
    }

    async clickPrevChapter() {
        const btn = await this.page.$(this.selectors.prevChapter);
        if (btn && !(await btn.isDisabled())) {
            await btn.click();
            await this.page.waitForLoadState('networkidle');
            return true;
        }
        return false;
    }

    async clickNextChapter() {
        const btn = await this.page.$(this.selectors.nextChapter);
        if (btn && !(await btn.isDisabled())) {
            await btn.click();
            await this.page.waitForLoadState('networkidle');
            return true;
        }
        return false;
    }

    async openCatalog() {
        const btn = await this.page.$(this.selectors.catalogBtn);
        if (btn) {
            await btn.click();
            await this.page.waitForTimeout(500);
            return true;
        }
        return false;
    }

    async openSettings() {
        const btn = await this.page.$(this.selectors.settingsBtn);
        if (btn) {
            await btn.click();
            await this.page.waitForTimeout(500);
            return true;
        }
        return false;
    }

    async changeFontSize(action = 'increase') {
        const btn = action === 'increase'
            ? await this.page.$(this.selectors.fontIncrease)
            : await this.page.$(this.selectors.fontDecrease);
        if (btn) {
            await btn.click();
            await this.page.waitForTimeout(300);
            return true;
        }
        return false;
    }

    async isPayChapter() {
        return await this.isVisible(this.selectors.purchaseModal);
    }

    async purchaseChapter() {
        const confirmBtn = await this.page.$(this.selectors.confirmPurchase);
        if (confirmBtn) {
            await confirmBtn.click();
            await this.page.waitForTimeout(2000);
            return true;
        }
        return false;
    }
}

module.exports = ChapterPage;