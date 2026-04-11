const BasePage = require('./BasePage.cjs');

class UserCenterPage extends BasePage {
    constructor(page) {
        super(page);
        this.selectors = {
            userAvatar: '.avatar, [class*="avatar"]',
            username: '.username, [class*="username"], .nickname, .user-name',
            balance: '.balance, [class*="balance"]',
            rechargeBtn: 'button:has-text("充值"), .recharge-btn',
            favoritesTab: '.content-section .tab-item:has-text("书架"), section.content-section .tab-item',
            historyTab: '.content-section .tab-item:has-text("阅读历史")',
            feedbackTab: '.content-section .tab-item:has-text("反馈")',
            settingsLink: 'button:has-text("设置"), [href*="settings"]',
            logoutBtn: 'button:has-text("退出"), .logout-btn',
            orderList: '.order-list, [class*="order"]',
            notification: '.notification, [class*="notification"]',
            statCard: '.stat-card, [class*="stat"]',
            tabsHeader: '.tabs-header, .content-section',
            contentSection: '.content-section'
        };
    }

    async load() {
        await this.open('/user');
    }

    async isLoaded() {
        await this.page.waitForLoadState('networkidle');
        await this.page.waitForTimeout(1000);
        return await this.isVisible(this.selectors.username) || await this.isVisible('.user-center-container');
    }

    async getUserInfo() {
        const username = await this.getText(this.selectors.username);
        const avatar = await this.getAttribute(this.selectors.userAvatar, 'src');
        const balance = await this.getText(this.selectors.balance);
        return { username, avatar, balance };
    }

    async clickRecharge() {
        const rechargeBtn = await this.page.$('button:has-text("充值")');
        if (rechargeBtn) {
            await rechargeBtn.click();
        } else {
            await this.click(this.selectors.rechargeBtn);
        }
        await this.page.waitForLoadState('networkidle');
    }

    async clickFavorites() {
        const tabsSection = await this.page.$('.content-section');
        if (tabsSection) {
            const favTab = await tabsSection.$('.tab-item:has-text("书架")');
            if (favTab) {
                await favTab.click();
                return;
            }
        }
        const favTab = await this.page.$('.tab-item:has-text("书架")');
        if (favTab) {
            await favTab.click();
        }
        await this.page.waitForTimeout(500);
    }

    async clickHistory() {
        const tabsSection = await this.page.$('.content-section');
        if (tabsSection) {
            const historyTab = await tabsSection.$('.tab-item:has-text("阅读历史")');
            if (historyTab) {
                await historyTab.click();
                return;
            }
        }
        const historyTab = await this.page.$('.tab-item:has-text("阅读历史")');
        if (historyTab) {
            await historyTab.click();
        }
        await this.page.waitForTimeout(500);
    }

    async clickFeedback() {
        const tabsSection = await this.page.$('.content-section');
        if (tabsSection) {
            const feedbackTab = await tabsSection.$('.tab-item:has-text("反馈")');
            if (feedbackTab) {
                await feedbackTab.click();
                return;
            }
        }
        const feedbackTab = await this.page.$('.tab-item:has-text("反馈")');
        if (feedbackTab) {
            await feedbackTab.click();
        }
        await this.page.waitForTimeout(500);
    }

    async clickSettings() {
        await this.click(this.selectors.settingsLink);
        await this.page.waitForLoadState('networkidle');
    }

    async logout() {
        const logoutBtn = await this.page.$('button:has-text("退出")');
        if (logoutBtn) {
            await logoutBtn.click();
        } else {
            await this.click(this.selectors.logoutBtn);
        }
        await this.page.waitForTimeout(1000);
    }

    async isLoggedIn() {
        return await this.isVisible(this.selectors.username) || await this.isVisible('.user-card');
    }

    async waitForTabsLoaded() {
        try {
            await this.page.waitForSelector('.content-section', { timeout: 5000 });
            await this.page.waitForTimeout(1000);
        } catch (e) {
            console.log('   等待Tabs加载超时');
        }
    }

    async getCurrentUrl() {
        return this.page.url();
    }
}

module.exports = UserCenterPage;