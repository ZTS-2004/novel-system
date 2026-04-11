const BasePage = require('./BasePage.cjs');

class NovelDetailPage extends BasePage {
    constructor(page) {
        super(page);
        this.selectors = {
            novelTitle: '.novel-title, .novel-name, h1, [class*="title"]',
            novelCover: '.novel-cover, .cover-img, [class*="cover"]',
            novelInfo: '.novel-info, [class*="info"]',
            authorName: '.author-name, [class*="author"]',
            category: '.category, [class*="category"]',
            description: '.description, .summary, [class*="desc"]',
            chapterList: '.chapter-list, .catalog, [class*="chapter"]',
            chapterItem: '.chapter-item, .chapter, [class*="chapter-item"]',
            readBtn: 'button:has-text("阅读"), .read-btn, a:has-text("阅读")',
            startReadBtn: 'button:has-text("开始阅读"), .start-read-btn',
            favoriteBtn: 'button:has-text("收藏"), .favorite-btn',
            commentSection: '.comment-section, [class*="comment"]',
            addComment: 'textarea, input[placeholder*="评论"]',
            submitComment: 'button:has-text("评论"), .submit-comment',
            purchaseBtn: 'button:has-text("购买"), .purchase-btn'
        };
    }

    async load(novelId) {
        await this.open(`/novel/${novelId}`);
    }

    async isLoaded() {
        await this.page.waitForLoadState('networkidle');
        return await this.isVisible(this.selectors.novelTitle);
    }

    async getNovelInfo() {
        const title = await this.getText(this.selectors.novelTitle);
        const author = await this.getText(this.selectors.authorName);
        const category = await this.getText(this.selectors.category);
        const description = await this.getText(this.selectors.description);
        return { title, author, category, description };
    }

    async getChapterCount() {
        const chapters = await this.page.$$(this.selectors.chapterItem);
        return chapters.length;
    }

    async clickChapter(index = 0) {
        const chapters = await this.page.$$(this.selectors.chapterItem);
        if (chapters.length > index) {
            await chapters[index].click();
            await this.page.waitForLoadState('networkidle');
            return true;
        }
        return false;
    }

    async clickReadButton() {
        const readBtn = await this.page.$(this.selectors.readBtn);
        if (readBtn) {
            await readBtn.click();
            await this.page.waitForTimeout(1000);
            return true;
        }
        return false;
    }

    async clickFavorite() {
        const favoriteBtn = await this.page.$(this.selectors.favoriteBtn);
        if (favoriteBtn) {
            await favoriteBtn.click();
            await this.page.waitForTimeout(1000);
            return true;
        }
        return false;
    }

    async addComment(text) {
        const commentInput = await this.page.$(this.selectors.addComment);
        const submitBtn = await this.page.$(this.selectors.submitComment);
        if (commentInput && submitBtn) {
            await commentInput.fill(text);
            await submitBtn.click();
            await this.page.waitForTimeout(1500);
            return true;
        }
        return false;
    }

    async scrollToChapterList() {
        await this.scrollTo(this.selectors.chapterList);
    }
}

module.exports = NovelDetailPage;