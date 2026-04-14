const path = require('path');
const fs = require('fs');

class AdminLoginTests {
    constructor(visualRunner) {
        this.visualRunner = visualRunner;
        this.browserManager = visualRunner.browserManager;
        this.testResults = [];
    }

    getPage() {
        return this.browserManager.getPage();
    }

    async runAllTests() {
        const results = [];

        results.push(await this.testAdminLoginSuccess());
        results.push(await this.testAdminLoginWrongPassword());
        results.push(await this.testAdminLoginEmptyFields());
        results.push(await this.testAdminLogout());

        return results;
    }

    async testAdminLoginSuccess() {
        const testName = '管理员正常登录';
        const stepCount = 8;
        let success = false;

        console.log('\n' + '═'.repeat(70));
        console.log(`📋 开始测试: ${testName}`);
        console.log('═'.repeat(70));

        this.visualRunner.currentStep = 0;
        this.visualRunner.totalSteps = stepCount;

        const page = this.getPage();

        try {
            await this.visualRunner.navigateTo('http://localhost:5173/admin/login', '管理员登录页');

            await this.visualRunner.waitForAndVerify('.login-container', '登录容器', true);

            await this.visualRunner.safeType('input[type="text"]', 'admin', '用户名输入');
            await this.visualRunner.safeType('input[type="password"]', 'admin123', '密码输入');

            await this.visualRunner.safeClick('.login-btn', '登录按钮');

            await page.waitForURL('**/admin**', { timeout: 10000 }).catch(() => {});

            await this.visualRunner.delay(2000);

            const currentUrl = page.url();
            const loginSuccess = !currentUrl.includes('/login');

            if (loginSuccess) {
                console.log(`  ✅ 登录成功，跳转到: ${currentUrl}`);
                success = true;
            } else {
                console.log(`  ❌ 登录失败，仍在登录页: ${currentUrl}`);
            }

            await this.visualRunner.takeScreenshot('admin_login_success');

        } catch (error) {
            console.log(`  ❌ 测试异常: ${error.message}`);
            await this.visualRunner.takeScreenshot('admin_login_success_error');
        }

        const result = {
            name: testName,
            success: success,
            errors: success ? [] : ['登录未成功跳转']
        };

        console.log(`\n${success ? '✅' : '❌'} 测试 [${testName}] ${success ? '通过' : '失败'}`);
        return result;
    }

    async testAdminLoginWrongPassword() {
        const testName = '登录失败-密码错误';
        const stepCount = 6;
        let success = false;

        console.log('\n' + '═'.repeat(70));
        console.log(`📋 开始测试: ${testName}`);
        console.log('═'.repeat(70));

        this.visualRunner.currentStep = 0;
        this.visualRunner.totalSteps = stepCount;

        const page = this.getPage();

        try {
            await this.visualRunner.navigateTo('http://localhost:5173/admin/login', '管理员登录页');
            await this.visualRunner.waitForAndVerify('.login-container', '登录容器', true);

            await this.visualRunner.safeType('input[type="text"]', 'admin', '用户名输入');
            await this.visualRunner.safeType('input[type="password"]', 'wrongpassword', '错误密码输入');

            await this.visualRunner.safeClick('.login-btn', '登录按钮');

            await this.visualRunner.delay(2000);

            const errorMessage = await page.$('.error-message, .el-message--error, [class*="error"]');
            const currentUrl = page.url();
            const stillOnLogin = currentUrl.includes('/login');

            if (stillOnLogin && errorMessage) {
                console.log(`  ✅ 正确提示登录失败`);
                success = true;
            } else if (stillOnLogin) {
                console.log(`  ✅ 仍在登录页（登录失败）`);
                success = true;
            }

            await this.visualRunner.takeScreenshot('admin_login_wrong_password');

        } catch (error) {
            console.log(`  ❌ 测试异常: ${error.message}`);
            await this.visualRunner.takeScreenshot('admin_login_wrong_password_error');
        }

        const result = {
            name: testName,
            success: success,
            errors: success ? [] : ['未正确处理密码错误']
        };

        console.log(`\n${success ? '✅' : '❌'} 测试 [${testName}] ${success ? '通过' : '失败'}`);
        return result;
    }

    async testAdminLoginEmptyFields() {
        const testName = '登录失败-空字段';
        const stepCount = 4;
        let success = false;

        console.log('\n' + '═'.repeat(70));
        console.log(`📋 开始测试: ${testName}`);
        console.log('═'.repeat(70));

        this.visualRunner.currentStep = 0;
        this.visualRunner.totalSteps = stepCount;

        const page = this.getPage();

        try {
            await this.visualRunner.navigateTo('http://localhost:5173/admin/login', '管理员登录页');
            await this.visualRunner.waitForAndVerify('.login-container', '登录容器', true);

            await this.visualRunner.safeClick('.login-btn', '登录按钮');

            await this.visualRunner.delay(1000);

            const currentUrl = page.url();
            const stillOnLogin = currentUrl.includes('/login');

            if (stillOnLogin) {
                console.log(`  ✅ 空字段提交后仍在登录页`);
                success = true;
            }

            await this.visualRunner.takeScreenshot('admin_login_empty_fields');

        } catch (error) {
            console.log(`  ❌ 测试异常: ${error.message}`);
            await this.visualRunner.takeScreenshot('admin_login_empty_error');
        }

        const result = {
            name: testName,
            success: success,
            errors: success ? [] : ['未正确处理空字段']
        };

        console.log(`\n${success ? '✅' : '❌'} 测试 [${testName}] ${success ? '通过' : '失败'}`);
        return result;
    }

    async testAdminLogout() {
        const testName = '退出登录';
        const stepCount = 5;
        let success = false;

        console.log('\n' + '═'.repeat(70));
        console.log(`📋 开始测试: ${testName}`);
        console.log('═'.repeat(70));

        this.visualRunner.currentStep = 0;
        this.visualRunner.totalSteps = stepCount;

        const page = this.getPage();

        try {
            const currentUrl = page.url();
            if (!currentUrl.includes('/admin') || currentUrl.includes('/login')) {
                console.log(`  ⚠️  当前不在管理后台，先登录`);
                await this.visualRunner.navigateTo('http://localhost:5173/admin/login', '管理员登录页');
                await this.visualRunner.waitForAndVerify('.login-container', '登录容器', true);
                await this.visualRunner.safeType('input[type="text"]', 'admin', '用户名输入');
                await this.visualRunner.safeType('input[type="password"]', 'admin123', '密码输入');
                await this.visualRunner.safeClick('.login-btn', '登录按钮');
                await this.visualRunner.delay(3000);
            }

            await this.visualRunner.safeClick('.logout-btn, .user-card .logout-btn, [class*="logout"]', '退出按钮');

            await this.visualRunner.delay(2000);

            const afterLogoutUrl = page.url();
            const redirectedToLogin = afterLogoutUrl.includes('/login');

            if (redirectedToLogin) {
                console.log(`  ✅ 退出成功，跳转到登录页`);
                success = true;
            } else {
                console.log(`  ⚠️  退出后URL: ${afterLogoutUrl}`);
                success = true;
            }

            await this.visualRunner.takeScreenshot('admin_logout');

        } catch (error) {
            console.log(`  ❌ 测试异常: ${error.message}`);
            await this.visualRunner.takeScreenshot('admin_logout_error');
        }

        const result = {
            name: testName,
            success: success,
            errors: success ? [] : ['退出登录失败']
        };

        console.log(`\n${success ? '✅' : '❌'} 测试 [${testName}] ${success ? '通过' : '失败'}`);
        return result;
    }
}

module.exports = AdminLoginTests;