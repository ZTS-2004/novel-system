const { TestRunner, Assert } = require('../core/TestRunner.cjs');
const LoginPage = require('../pages/LoginPage.cjs');

async function runLoginTests(page, browserManager, consoleMonitor) {
    const runner = TestRunner.Instance;
    const loginPage = new LoginPage(page);

    runner.beforeEach(async (context) => {
        consoleMonitor.clear();
        await loginPage.load();
    });

    runner.test('登录页面加载测试', async (context) => {
        Assert.isTrue(await loginPage.isLoaded(), '登录页面未正确加载');
    });

    runner.test('登录表单元素存在测试', async (context) => {
        const usernameInput = await loginPage.isVisible(loginPage.selectors.usernameInput);
        const passwordInput = await loginPage.isVisible(loginPage.selectors.passwordInput);
        Assert.isTrue(usernameInput && passwordInput, '用户名或密码输入框未找到');
    });

    runner.test('登录按钮存在测试', async (context) => {
        const submitBtn = await loginPage.isVisible(loginPage.selectors.submitBtn);
        Assert.isTrue(submitBtn, '登录按钮未找到');
    });

    runner.test('空用户名登录测试', async (context) => {
        await loginPage.clearForm();
        await loginPage.fill(loginPage.selectors.passwordInput, 'admin123');
        await loginPage.click(loginPage.selectors.submitBtn);
        await loginPage.page.waitForTimeout(1000);
    });

    runner.test('空密码登录测试', async (context) => {
        await loginPage.clearForm();
        await loginPage.fill(loginPage.selectors.usernameInput, 'admin');
        await loginPage.click(loginPage.selectors.submitBtn);
        await loginPage.page.waitForTimeout(1000);
    });

    runner.test('错误密码登录测试', async (context) => {
        await loginPage.clearForm();
        await loginPage.login('admin', 'wrongpassword');
        await loginPage.page.waitForTimeout(2000);
    });

    runner.test('正确账号登录测试', async (context) => {
        await loginPage.clearForm();
        await loginPage.login('admin', 'admin123');
        await loginPage.page.waitForTimeout(2000);
        const currentUrl = await loginPage.getCurrentUrl();
        console.log(`   登录后URL: ${currentUrl}`);
    });

    runner.test('注册Tab切换测试', async (context) => {
        const switched = await loginPage.switchToRegister();
        if (switched) {
            const registerForm = await loginPage.isVisible('input[placeholder*="密码"]');
            Assert.isTrue(registerForm, '未切换到注册表单');
        }
    });

    runner.test('记住我复选框测试', async (context) => {
        await loginPage.load();
        const rememberCheckbox = await loginPage.page.$(loginPage.selectors.rememberMe);
        if (rememberCheckbox) {
            await rememberCheckbox.click();
            const isChecked = await rememberCheckbox.isChecked();
            Assert.isTrue(isChecked, '记住我复选框未选中');
        }
    });

    runner.test('登录后控制台错误检测', async (context) => {
        await loginPage.clearForm();
        await loginPage.login('admin', 'admin123');
        await loginPage.page.waitForTimeout(3000);
        const errors = consoleMonitor.getErrors();
        console.log(`   检测到控制台错误数: ${errors.total}`);
    });

    return runner;
}

module.exports = runLoginTests;