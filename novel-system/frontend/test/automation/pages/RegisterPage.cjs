const BasePage = require('./BasePage.cjs');

class RegisterPage extends BasePage {
    constructor(page) {
        super(page);
        this.selectors = {
            usernameInput: 'input[placeholder*="用户"], input[placeholder*="账号"], input[type="text"]',
            passwordInput: 'input[placeholder*="密码"], input[type="password"]',
            confirmPasswordInput: 'input[placeholder*="确认"], input[placeholder*="二次"]',
            emailInput: 'input[type="email"], input[placeholder*="邮箱"]',
            submitBtn: 'button[type="submit"], button:has-text("注册"), .register-btn',
            loginTab: 'button:has-text("登录"), .tab:has-text("登录")',
            agreement: 'input[type="checkbox"], .agreement',
            errorMessage: '[class*="error"], .error-text, .el-form-item__error'
        };
    }

    async load() {
        await this.open('/register');
    }

    async isLoaded() {
        await this.page.waitForLoadState('networkidle');
        return await this.isVisible(this.selectors.usernameInput);
    }

    async register(userData) {
        if (userData.username) {
            await this.fill(this.selectors.usernameInput, userData.username);
        }
        if (userData.password) {
            await this.fill(this.selectors.passwordInput, userData.password);
        }
        if (userData.confirmPassword) {
            await this.fill(this.selectors.confirmPasswordInput, userData.confirmPassword);
        }
        if (userData.email) {
            await this.fill(this.selectors.emailInput, userData.email);
        }

        const agreementCheckbox = await this.page.$(this.selectors.agreement);
        if (agreementCheckbox && !(await agreementCheckbox.isChecked())) {
            await agreementCheckbox.click();
        }

        await this.click(this.selectors.submitBtn);
        await this.page.waitForTimeout(2000);
    }

    async switchToLogin() {
        const loginBtn = await this.page.$(this.selectors.loginTab);
        if (loginBtn) {
            await loginBtn.click();
            await this.page.waitForTimeout(500);
            return true;
        }
        return false;
    }

    async getErrorMessage() {
        return await this.getText(this.selectors.errorMessage);
    }

    async isSubmitButtonDisabled() {
        return await this.isDisabled(this.selectors.submitBtn);
    }
}

module.exports = RegisterPage;