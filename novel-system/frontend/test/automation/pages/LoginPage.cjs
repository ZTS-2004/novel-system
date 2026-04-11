const BasePage = require('./BasePage.cjs');

class LoginPage extends BasePage {
    constructor(page) {
        super(page);
        this.selectors = {
            usernameInput: 'input[type="text"], input[placeholder*="用户"], input[placeholder*="账号"]',
            passwordInput: 'input[type="password"]',
            submitBtn: 'button[type="submit"], button:has-text("登录"), .login-btn',
            registerTab: 'button:has-text("注册"), .tab:has-text("注册")',
            usernameError: '[class*="error"]:has-text("用户"), .error-text',
            passwordError: '[class*="error"]:has-text("密码"), .error-text',
            rememberMe: 'input[type="checkbox"], .remember-me',
            forgetPassword: 'a:has-text("忘记"), .forget-password'
        };
    }

    async load() {
        await this.open('/login');
    }

    async isLoaded() {
        await this.page.waitForLoadState('networkidle');
        return await this.isVisible(this.selectors.usernameInput);
    }

    async login(username, password, remember = false) {
        await this.fill(this.selectors.usernameInput, username);
        await this.fill(this.selectors.passwordInput, password);

        if (remember) {
            const rememberCheckbox = await this.page.$(this.selectors.rememberMe);
            if (rememberCheckbox && !(await rememberCheckbox.isChecked())) {
                await rememberCheckbox.click();
            }
        }

        await this.click(this.selectors.submitBtn);
        await this.page.waitForTimeout(2000);
    }

    async switchToRegister() {
        const registerBtn = await this.page.$(this.selectors.registerTab);
        if (registerBtn) {
            await registerBtn.click();
            await this.page.waitForTimeout(500);
            return true;
        }
        return false;
    }

    async getErrorMessage() {
        const usernameError = await this.getText(this.selectors.usernameError);
        const passwordError = await this.getText(this.selectors.passwordError);
        return usernameError || passwordError || null;
    }

    async isLoginButtonDisabled() {
        return await this.isDisabled(this.selectors.submitBtn);
    }

    async clearForm() {
        const usernameInput = await this.page.$(this.selectors.usernameInput);
        const passwordInput = await this.page.$(this.selectors.passwordInput);
        if (usernameInput) await usernameInput.fill('');
        if (passwordInput) await passwordInput.fill('');
    }
}

module.exports = LoginPage;