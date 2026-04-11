const BasePage = require('./BasePage');

class UserCenterPage extends BasePage {
    constructor(page) {
        super(page);
        this.selectors = {
            userAvatar: '.avatar, [class*="avatar"]',
            username: '.username, [class*="username"], .nickname',
            balance: '.balance, [class*="balance"]',
            rechargeBtn: 'button:has-text("充值"), .recharge-btn',
            favoritesLink: 'a:has-text("收藏"), [href*="favorite"]',
            historyLink: 'a:has-text("历史"), [href*="history"]',
            feedbackLink: 'a:has-text("反馈"), [href*="feedback"]',
            settingsLink: 'a:has-text("设置"), [href*="settings"]',
            logoutBtn: 'button:has-text("退出"), .logout-btn',
            orderList: '.order-list, [class*="order"]',
            notification: '.notification, [class*="notification"]'
        };
    }

    async load() {
        await this.open('/user');
    }

    async isLoaded() {
        await this.page.waitForLoadState('networkidle');
        return await this.isVisible(this.selectors.username);
    }

    async getUserInfo() {
        const username = await this.getText(this.selectors.username);
        const avatar = await this.getAttribute(this.selectors.userAvatar, 'src');
        const balance = await this.getText(this.selectors.balance);
        return { username, avatar, balance };
    }

    async clickRecharge() {
        await this.click(this.selectors.rechargeBtn);
        await this.page.waitForLoadState('networkidle');
    }

    async clickFavorites() {
        await this.click(this.selectors.favoritesLink);
        await this.page.waitForLoadState('networkidle');
    }

    async clickHistory() {
        await this.click(this.selectors.historyLink);
        await this.page.waitForLoadState('networkidle');
    }

    async clickFeedback() {
        await this.click(this.selectors.feedbackLink);
        await this.page.waitForLoadState('networkidle');
    }

    async clickSettings() {
        await this.click(this.selectors.settingsLink);
        await this.page.waitForLoadState('networkidle');
    }

    async logout() {
        await this.click(this.selectors.logoutBtn);
        await this.page.waitForTimeout(1000);
    }

    async isLoggedIn() {
        return await this.isVisible(this.selectors.username);
    }
}

module.exports = UserCenterPage;