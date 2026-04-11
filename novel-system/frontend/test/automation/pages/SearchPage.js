const BasePage = require('./BasePage');

class SearchPage extends BasePage {
    constructor(page) {
        super(page);
        this.selectors = {
            searchInput: 'input[placeholder*="搜索"], input[placeholder*="书名"], .el-input__inner',
            searchBtn: 'button:has-text("搜索"), .search-btn, .el-button--primary',
            searchResults: '.search-container, .search-results, .novel-list',
            resultItem: '.novel-item, .book-item, [class*="novel-item"]',
            filterOptions: '.filter, [class*="filter"]',
            sortOptions: '.sort, [class*="sort"]',
            categoryFilter: '[class*="category"] select, [class*="category"] input',
            noResults: '.el-empty, .no-results, [class*="empty"]',
            searchSuggestion: '.suggestion, [class*="suggest"]'
        };
    }

    async load() {
        await this.open('/search');
    }

    async isLoaded() {
        await this.page.waitForLoadState('networkidle');
        return await this.isVisible(this.selectors.searchInput);
    }

    async search(keyword) {
        await this.fill(this.selectors.searchInput, keyword);
        await this.click(this.selectors.searchBtn);
        await this.page.waitForTimeout(2000);
    }

    async searchAndPressEnter(keyword) {
        await this.fill(this.selectors.searchInput, keyword);
        await this.page.keyboard.press('Enter');
        await this.page.waitForTimeout(2000);
    }

    async getResultCount() {
        const results = await this.page.$$(this.selectors.resultItem);
        return results.length;
    }

    async hasResults() {
        const count = await this.getResultCount();
        return count > 0;
    }

    async clickResult(index = 0) {
        const results = await this.page.$$(this.selectors.resultItem);
        if (results.length > index) {
            const resultItem = results[index];
            await resultItem.scrollIntoViewIfNeeded();
            await this.page.waitForTimeout(500);

            await this.page.evaluate((el) => {
                el.click();
            }, resultItem);

            await this.page.waitForTimeout(2000);
            const currentUrl = await this.page.url();
            return currentUrl.includes('/novel/');
        }
        return false;
    }

    async isNoResults() {
        return await this.isVisible(this.selectors.noResults);
    }
}

module.exports = SearchPage;