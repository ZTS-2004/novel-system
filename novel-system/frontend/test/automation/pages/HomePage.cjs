const BasePage = require('./BasePage.cjs');

class HomePage extends BasePage {
    constructor(page) {
        super(page);
        this.selectors = {
            logo: '.logo, .app-logo, [class*="logo"]',
            navHome: '.header button:has-text("首页"), .app-header button:has-text("首页"), button:has-text("首页")',
            navHot: '.category-nav button:has-text("热门榜"), button:has-text("热门榜"), .rank-btn:has-text("热门榜")',
            navNew: '.category-nav button:has-text("新书榜"), button:has-text("新书榜"), .rank-btn:has-text("新书榜")',
            navSearch: 'input[placeholder*="寻书"], input[placeholder*="搜索"], .search-input',
            navLogin: '.header-actions button:has-text("登录"), button:has-text("登录")',
            navRegister: 'button:has-text("注册"), .nav-btn:has-text("注册")',
            carousel: '.carousel, .el-carousel, [class*="carousel"], .hero-visual, .news-carousel',
            hotSection: '.featured-section, .featured-grid, [class*="featured"], [class*="hot"]',
            newSection: '.recent-section, .recent-grid, [class*="recent"], [class*="new"]',
            novelList: '.novel-list, .book-list, [class*="novel"], .featured-grid, .recent-grid',
            novelCard: '.featured-card, .novel-card, .book-item, [class*="card"][class*="novel"], .card-cover, [class*="novel"][class*="item"]',
            footer: 'footer, .footer',
            notificationBell: '.notification-bell, .bell, [class*="notification"], .notification-btn',
            categoryNav: '.category-nav, .category-inner',
            hotNovels: '.featured-card, .hot-novel',
            newNovels: '.recent-card, .new-novel',
            searchInput: 'input[placeholder*="寻书"], input[placeholder*="搜索"], .search-input',
            searchBtn: 'button:has-text("搜索"), .search-btn, .search-box button'
        };
    }

    async load() {
        await this.open('/home');
    }

    async isLoaded() {
        await this.page.waitForLoadState('networkidle');
        await this.page.waitForTimeout(1500);
        return await this.isVisible(this.selectors.navHome) || await this.isVisible('.app-header') || await this.isVisible('.home-container');
    }

    async getNovelCount() {
        await this.page.waitForTimeout(500);
        const novels = await this.page.$$(this.selectors.novelCard);
        return novels.length;
    }

    async clickNovel(index = 0) {
        await this.page.waitForTimeout(1500);
        const novels = await this.page.$$(this.selectors.novelCard);
        console.log(`   找到 ${novels.length} 个小说卡片`);
        if (novels.length > index) {
            await novels[index].click();
            await this.page.waitForLoadState('networkidle');
            await this.page.waitForTimeout(800);
            return true;
        }
        return false;
    }

    async getHotNovels() {
        await this.page.waitForTimeout(1000);
        const hotSection = await this.page.$(this.selectors.hotSection);
        if (hotSection) {
            const novels = await hotSection.$$(this.selectors.novelCard);
            return novels.length;
        }
        const allNovels = await this.page.$$(this.selectors.novelCard);
        return allNovels.length;
    }

    async getNewNovels() {
        await this.page.waitForTimeout(1000);
        const newSection = await this.page.$(this.selectors.newSection);
        if (newSection) {
            const novels = await newSection.$$(this.selectors.novelCard);
            return novels.length;
        }
        const allNovels = await this.page.$$('.recent-card, .new-novel');
        return allNovels.length;
    }

    async navigateToHot() {
        const hotBtn = await this.page.$('button:has-text("热门榜")');
        if (hotBtn) {
            await hotBtn.click();
        } else {
            await this.click(this.selectors.navHot);
        }
        await this.page.waitForLoadState('networkidle');
        await this.page.waitForTimeout(800);
    }

    async navigateToNew() {
        const newBtn = await this.page.$('button:has-text("新书榜")');
        if (newBtn) {
            await newBtn.click();
        } else {
            await this.click(this.selectors.navNew);
        }
        await this.page.waitForLoadState('networkidle');
        await this.page.waitForTimeout(800);
    }

    async navigateToSearch() {
        await this.page.goto(`${this.baseUrl}/search`, { waitUntil: 'networkidle' });
        await this.page.waitForTimeout(1000);
        return true;
    }

    async navigateToLogin() {
        await this.click(this.selectors.navLogin);
        await this.page.waitForLoadState('networkidle');
        await this.page.waitForTimeout(800);
    }

    async search(keyword) {
        const input = await this.page.$(this.selectors.searchInput);
        if (input) {
            await input.fill(keyword);
            await this.page.keyboard.press('Enter');
            await this.page.waitForLoadState('networkidle');
            await this.page.waitForTimeout(1000);
            return true;
        }
        return false;
    }

    async getCurrentUrl() {
        return this.page.url();
    }
}

module.exports = HomePage;