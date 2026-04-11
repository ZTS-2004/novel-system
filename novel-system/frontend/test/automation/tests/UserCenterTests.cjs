const { TestRunner, Assert } = require('../core/TestRunner.cjs');
const UserCenterPage = require('../pages/UserCenterPage.cjs');
const LoginPage = require('../pages/LoginPage.cjs');

async function runUserCenterTests(page, browserManager, consoleMonitor) {
    const runner = TestRunner.Instance;
    const userCenterPage = new UserCenterPage(page);
    const loginPage = new LoginPage(page);

    runner.test('未登录用户中心访问测试', async (context) => {
        await userCenterPage.load();
        await userCenterPage.page.waitForTimeout(2000);
        const currentUrl = await userCenterPage.getCurrentUrl();
        console.log(`   未登录访问用户中心URL: ${currentUrl}`);
    });

    runner.test('登录后访问用户中心测试', async (context) => {
        await loginPage.load();
        await loginPage.login('admin', 'admin123');
        await loginPage.page.waitForTimeout(2000);

        await userCenterPage.load();
        await userCenterPage.page.waitForTimeout(3000);
        const isLoggedIn = await userCenterPage.isLoggedIn();
        console.log(`   用户已登录: ${isLoggedIn}`);
    });

    runner.test('用户信息展示测试', async (context) => {
        await loginPage.load();
        await loginPage.login('admin', 'admin123');
        await loginPage.page.waitForTimeout(2000);

        await userCenterPage.load();
        await userCenterPage.page.waitForTimeout(2000);
        const userInfo = await userCenterPage.getUserInfo();
        console.log(`   用户信息: ${JSON.stringify(userInfo)}`);
    });

    runner.test('充值入口测试', async (context) => {
        await loginPage.load();
        await loginPage.login('admin', 'admin123');
        await loginPage.page.waitForTimeout(2000);

        await userCenterPage.load();
        await userCenterPage.page.waitForTimeout(2000);
        const rechargeBtn = await userCenterPage.isVisible(userCenterPage.selectors.rechargeBtn);
        if (rechargeBtn) {
            await userCenterPage.clickRecharge();
            await userCenterPage.page.waitForTimeout(1000);
            const currentUrl = await userCenterPage.getCurrentUrl();
            console.log(`   充值页面URL: ${currentUrl}`);
        }
    });

    runner.test('收藏入口测试', async (context) => {
        await loginPage.load();
        await loginPage.login('admin', 'admin123');
        await loginPage.page.waitForTimeout(2000);

        await userCenterPage.load();
        await userCenterPage.page.waitForTimeout(3000);
        await userCenterPage.waitForTabsLoaded();
        await userCenterPage.clickFavorites();
        await userCenterPage.page.waitForTimeout(1000);
        const currentUrl = await userCenterPage.getCurrentUrl();
        console.log(`   收藏Tab点击后URL: ${currentUrl}`);
    });

    runner.test('历史记录入口测试', async (context) => {
        await loginPage.load();
        await loginPage.login('admin', 'admin123');
        await loginPage.page.waitForTimeout(2000);

        await userCenterPage.load();
        await userCenterPage.page.waitForTimeout(3000);
        await userCenterPage.waitForTabsLoaded();
        await userCenterPage.clickHistory();
        await userCenterPage.page.waitForTimeout(1000);
        const currentUrl = await userCenterPage.getCurrentUrl();
        console.log(`   历史Tab点击后URL: ${currentUrl}`);
    });

    runner.test('反馈入口测试', async (context) => {
        await loginPage.load();
        await loginPage.login('admin', 'admin123');
        await loginPage.page.waitForTimeout(2000);

        await userCenterPage.load();
        await userCenterPage.page.waitForTimeout(3000);
        await userCenterPage.waitForTabsLoaded();
        await userCenterPage.clickFeedback();
        await userCenterPage.page.waitForTimeout(1000);
        const currentUrl = await userCenterPage.getCurrentUrl();
        console.log(`   反馈Tab点击后URL: ${currentUrl}`);
    });

    return runner;
}

module.exports = runUserCenterTests;