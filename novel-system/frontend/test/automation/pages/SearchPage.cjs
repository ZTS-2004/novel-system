const BasePage = require('./BasePage.cjs');

class SearchPage extends BasePage {
    constructor(page) {
        super(page);
        this.selectors = {
            searchInput: '.search-input input, input[placeholder*="搜索"], input[placeholder*="小说"]',
            searchBtn: 'button.search-btn, .el-button:has-text("搜索")',
            searchResults: '.novel-list-section, .novel-list, [class*="novel-list"]',
            resultItem: '.novel-item, .novel-card, [class*="novel-item"]',
            filterOptions: '.filter, [class*="filter"]',
            sortOptions: '.sort, [class*="sort"]',
            categoryFilter: '[class*="category"] select, [class*="category"] input',
            noResults: '.el-empty, [class*="empty"]',
            searchSuggestion: '.suggestion, [class*="suggest"]'
        };
    }

    async load() {
        await this.open('/search');
    }

    async isLoaded() {
        await this.page.waitForLoadState('networkidle');
        await this.page.waitForTimeout(500);
        return await this.isVisible(this.selectors.searchInput);
    }

    async search(keyword) {
        const input = await this.page.$(this.selectors.searchInput);
        if (input) {
            await input.fill(keyword);
            await this.page.waitForTimeout(300);
            const btn = await this.page.$('button.search-btn');
            if (btn) {
                await btn.click();
            } else {
                await this.page.keyboard.press('Enter');
            }
        }
        await this.page.waitForTimeout(2000);
        return true;
    }

    async searchAndPressEnter(keyword) {
        const input = await this.page.$(this.selectors.searchInput);
        if (input) {
            await input.fill(keyword);
            await this.page.keyboard.press('Enter');
        }
        await this.page.waitForTimeout(2000);
    }

    async getResultCount() {
        const results = await this.page.$$('.novel-item');
        return results.length;
    }

    async hasResults() {
        const count = await this.getResultCount();
        return count > 0;
    }

    async clickResult(index = 0) {
        await this.page.waitForTimeout(1000);
        const results = await this.page.$$('.novel-item');
        console.log(`   找到 ${results.length} 个搜索结果`);
        if (results.length > index) {
            await results[index].click();
            await this.page.waitForLoadState('networkidle');
            await this.page.waitForTimeout(1000);
            return true;
        }
        return false;
    }

    async isNoResults() {
        return await this.isVisible('.el-empty');
    }

    async getCurrentUrl() {
        return this.page.url();
    }
}

module.exports = SearchPage;