const BasePage = require('./BasePage');

class HomePage extends BasePage {
    constructor(page) {
        super(page);
        this.selectors = {
            logo: '.logo, .app-logo, [class*="logo"]',
            navHome: 'nav a[href="/home"], nav a:has-text("首页")',
            navHot: 'nav a[href="/hot"], nav a:has-text("热门")',
            navNew: 'nav a[href="/new"], nav a:has-text("新作")',
            navSearch: 'nav a[href="/search"], nav a:has-text("搜索")',
            navLogin: 'nav a[href="/login"], nav a:has-text("登录")',
            navRegister: 'nav a[href="/register"], nav a:has-text("注册")',
            carousel: '.carousel, .el-carousel, [class*="carousel"]',
            hotSection: '.hot-section, .hot-novels, [class*="hot"]',
            newSection: '.new-section, .new-novels, [class*="new"]',
            novelList: '.novel-list, .book-list, [class*="novel"]',
            novelCard: '.novel-card, .book-item, [class*="card"]',
            footer: 'footer, .footer',
            notificationBell: '.notification-bell, .bell, [class*="notification"]'
        };
    }

    async load() {
        await this.open('/home');
    }

    async isLoaded() {
        await this.page.waitForLoadState('networkidle');
        return await this.isVisible(this.selectors.navHome);
    }

    async getNovelCount() {
        const novels = await this.page.$$(this.selectors.novelCard);
        return novels.length;
    }

    async clickNovel(index = 0) {
        const novels = await this.page.$$(this.selectors.novelCard);
        if (novels.length > index) {
            await novels[index].click();
            await this.page.waitForLoadState('networkidle');
            return true;
        }
        return false;
    }

    async getHotNovels() {
        const hotSection = await this.page.$(this.selectors.hotSection);
        if (hotSection) {
            const novels = await hotSection.$$(this.selectors.novelCard);
            return novels.length;
        }
        return 0;
    }

    async getNewNovels() {
        const newSection = await this.page.$(this.selectors.newSection);
        if (newSection) {
            const novels = await newSection.$$(this.selectors.novelCard);
            return novels.length;
        }
        return 0;
    }

    async navigateToHot() {
        await this.click(this.selectors.navHot);
        await this.page.waitForLoadState('networkidle');
    }

    async navigateToNew() {
        await this.click(this.selectors.navNew);
        await this.page.waitForLoadState('networkidle');
    }

    async navigateToSearch() {
        await this.click(this.selectors.navSearch);
        await this.page.waitForLoadState('networkidle');
    }

    async navigateToLogin() {
        await this.click(this.selectors.navLogin);
        await this.page.waitForLoadState('networkidle');
    }
}

module.exports = HomePage;