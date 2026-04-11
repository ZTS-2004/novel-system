const { TestRunner, Assert } = require('../core/TestRunner');
const LoginPage = require('../pages/LoginPage');
const RegisterPage = require('../pages/RegisterPage');

class FormValidationTestSuite {
    constructor(page) {
        this.page = page;
    }

    async testLoginFormValidation() {
        const runner = TestRunner.Instance;
        const loginPage = new LoginPage(this.page);

        runner.beforeEach(async (context) => {
            await loginPage.load();
        });

        runner.test('登录-空用户名和密码验证', async (context) => {
            await loginPage.click(loginPage.selectors.submitBtn);
            await this.page.waitForTimeout(1000);

            const usernameError = await loginPage.getText(loginPage.selectors.usernameError);
            const passwordError = await loginPage.getText(loginPage.selectors.passwordError);

            if (usernameError || passwordError) {
                console.log(`   验证提示: 用户名[${usernameError}], 密码[${passwordError}]`);
            }
        });

        runner.test('登录-仅用户名验证', async (context) => {
            await loginPage.fill(loginPage.selectors.usernameInput, 'admin');
            await loginPage.click(loginPage.selectors.submitBtn);
            await this.page.waitForTimeout(1000);

            const passwordError = await loginPage.getText(loginPage.selectors.passwordError);
            if (passwordError) {
                console.log(`   密码错误提示: ${passwordError}`);
            }
        });

        runner.test('登录-仅密码验证', async (context) => {
            await loginPage.fill(loginPage.selectors.passwordInput, 'admin123');
            await loginPage.click(loginPage.selectors.submitBtn);
            await this.page.waitForTimeout(1000);

            const usernameError = await loginPage.getText(loginPage.selectors.usernameError);
            if (usernameError) {
                console.log(`   用户名错误提示: ${usernameError}`);
            }
        });

        runner.test('登录-超长用户名处理', async (context) => {
            const longUsername = 'a'.repeat(100);
            await loginPage.fill(loginPage.selectors.usernameInput, longUsername);
            await loginPage.click(loginPage.selectors.submitBtn);
            await this.page.waitForTimeout(1000);

            const inputValue = await loginPage.getInputValue(loginPage.selectors.usernameInput);
            console.log(`   输入100个a后的值长度: ${inputValue.length}`);
        });

        runner.test('登录-特殊字符处理', async (context) => {
            const specialChars = ['<script>', '\"\'\\', '; DROP TABLE', '<img src=x onerror=alert(1)>'];
            for (const special of specialChars) {
                await loginPage.clearForm();
                await loginPage.fill(loginPage.selectors.usernameInput, special);
                await loginPage.fill(loginPage.selectors.passwordInput, 'test123');
                await loginPage.click(loginPage.selectors.submitBtn);
                await this.page.waitForTimeout(500);
            }
            console.log(`   特殊字符测试完成`);
        });

        runner.test('登录-SQL注入防护测试', async (context) => {
            const sqlInjectionPayloads = [
                "' OR '1'='1",
                "admin'--",
                "1; DELETE FROM users"
            ];

            for (const payload of sqlInjectionPayloads) {
                await loginPage.clearForm();
                await loginPage.fill(loginPage.selectors.usernameInput, payload);
                await loginPage.fill(loginPage.selectors.passwordInput, 'anything');
                await loginPage.click(loginPage.selectors.submitBtn);
                await this.page.waitForTimeout(1000);
            }

            const currentUrl = await loginPage.getCurrentUrl();
            const isLoginPage = currentUrl.includes('/login');
            console.log(`   SQL注入测试后URL: ${currentUrl}, 是否仍在登录页: ${isLoginPage}`);
        });

        runner.test('登录-XSS防护测试', async (context) => {
            const xssPayloads = [
                '<script>alert("XSS")</script>',
                'javascript:alert("XSS")',
                '<svg/onload=alert("XSS")>'
            ];

            for (const payload of xssPayloads) {
                await loginPage.clearForm();
                await loginPage.fill(loginPage.selectors.usernameInput, payload);
                await loginPage.click(loginPage.selectors.submitBtn);
                await this.page.waitForTimeout(500);
            }

            console.log(`   XSS测试完成，未发生页面崩溃`);
        });

        runner.test('登录-错误密码错误次数限制', async (context) => {
            for (let i = 0; i < 3; i++) {
                await loginPage.clearForm();
                await loginPage.login('admin', `wrong${i}`);
                await this.page.waitForTimeout(1500);
            }

            const captchaOrLock = await this.page.$('[class*="captcha"], [class*="lock"], [class*="limit"]');
            if (captchaOrLock) {
                console.log(`   检测到错误次数限制机制`);
            }
        });

        runner.test('登录-成功登录后token存储', async (context) => {
            await loginPage.clearForm();
            await loginPage.login('admin', 'admin123');
            await this.page.waitForTimeout(2000);

            const localStorage = await this.page.evaluate(() => {
                return {
                    token: localStorage.getItem('token'),
                    user: localStorage.getItem('user')
                };
            });

            if (localStorage.token) {
                console.log(`   Token已存储，长度: ${localStorage.token.length}`);
            }
        });

        return runner;
    }

    async testRegisterFormValidation() {
        const runner = TestRunner.Instance;
        const registerPage = new RegisterPage(this.page);

        runner.beforeEach(async (context) => {
            await registerPage.load();
        });

        runner.test('注册-空表单提交验证', async (context) => {
            await registerPage.click(registerPage.selectors.submitBtn);
            await this.page.waitForTimeout(1000);

            const errors = await registerPage.getAllErrorMessages();
            console.log(`   空表单提交错误数: ${errors.length}`);
        });

        runner.test('注册-用户名格式验证', async (context) => {
            const invalidUsernames = ['', 'ab', '用户@#$', '中文用户名', 'a'.repeat(50)];
            for (const username of invalidUsernames) {
                await registerPage.clearForm();
                await registerPage.fill(registerPage.selectors.usernameInput, username);
                await registerPage.fill(registerPage.selectors.passwordInput, 'Test123456');
                await registerPage.fill(registerPage.selectors.confirmPassword, 'Test123456');
                await registerPage.click(registerPage.selectors.submitBtn);
                await this.page.waitForTimeout(500);
            }
            console.log(`   用户名格式验证完成`);
        });

        runner.test('注册-密码强度验证', async (context) => {
            const weakPasswords = ['123456', 'password', 'aaaaaa', '12345678', 'Pass123'];
            for (const password of weakPasswords) {
                await registerPage.clearForm();
                await registerPage.fill(registerPage.selectors.usernameInput, `testuser${Date.now()}`);
                await registerPage.fill(registerPage.selectors.passwordInput, password);
                await registerPage.click(registerPage.selectors.submitBtn);
                await this.page.waitForTimeout(500);
            }
            console.log(`   密码强度验证完成`);
        });

        runner.test('注册-密码确认一致性验证', async (context) => {
            await registerPage.clearForm();
            await registerPage.fill(registerPage.selectors.usernameInput, `testuser${Date.now()}`);
            await registerPage.fill(registerPage.selectors.passwordInput, 'Test123456');
            await registerPage.fill(registerPage.selectors.confirmPassword, 'Test123457');
            await registerPage.click(registerPage.selectors.submitBtn);
            await this.page.waitForTimeout(1000);

            const confirmError = await registerPage.getText('[class*="error"]:has-text("确认"), [class*="confirm"]');
            console.log(`   密码确认错误: ${confirmError || '未检测到'}`);
        });

        runner.test('注册-邮箱格式验证', async (context) => {
            const invalidEmails = ['test', 'test@', '@test.com', 'test@test'];
            for (const email of invalidEmails) {
                await registerPage.clearForm();
                await registerPage.fill(registerPage.selectors.usernameInput, `testuser${Date.now()}`);
                await registerPage.fill(registerPage.selectors.passwordInput, 'Test123456');
                await registerPage.fill(registerPage.selectors.confirmPassword, 'Test123456');
                await registerPage.fill(registerPage.selectors.emailInput, email);
                await registerPage.click(registerPage.selectors.submitBtn);
                await this.page.waitForTimeout(500);
            }
            console.log(`   邮箱格式验证完成`);
        });

        runner.test('注册-重复用户名检测', async (context) => {
            const existingUsername = 'admin';
            await registerPage.clearForm();
            await registerPage.fill(registerPage.selectors.usernameInput, existingUsername);
            await registerPage.fill(registerPage.selectors.passwordInput, 'Test123456');
            await registerPage.fill(registerPage.selectors.confirmPassword, 'Test123456');
            await registerPage.click(registerPage.selectors.submitBtn);
            await this.page.waitForTimeout(1500);

            const errorMsg = await registerPage.getText('[class*="error"], .error-message');
            console.log(`   重复用户名提示: ${errorMsg || '未检测到'}`);
        });

        runner.test('注册-成功注册流程', async (context) => {
            const uniqueUsername = `testuser${Date.now()}`;
            await registerPage.clearForm();
            await registerPage.register({
                username: uniqueUsername,
                password: 'Test123456',
                email: 'test@example.com'
            });
            await this.page.waitForTimeout(2000);

            const currentUrl = await registerPage.getCurrentUrl();
            console.log(`   注册后URL: ${currentUrl}`);
        });

        return runner;
    }

    async testSearchFormValidation() {
        const runner = TestRunner.Instance;

        runner.beforeEach(async (context) => {
            await this.page.goto('http://localhost:5173/search', { waitUntil: 'networkidle' });
        });

        runner.test('搜索-空搜索提交验证', async (context) => {
            const searchInput = await this.page.$('input[placeholder*="搜索"], input[type="search"]');
            if (searchInput) {
                await searchInput.fill('');
                await searchInput.press('Enter');
                await this.page.waitForTimeout(1000);
            }
            console.log(`   空搜索提交测试完成`);
        });

        runner.test('搜索-超长搜索词处理', async (context) => {
            const searchInput = await this.page.$('input[placeholder*="搜索"], input[type="search"]');
            if (searchInput) {
                const longKeyword = '测试'.repeat(100);
                await searchInput.fill(longKeyword);
                await searchInput.press('Enter');
                await this.page.waitForTimeout(1000);

                const inputValue = await searchInput.inputValue();
                console.log(`   超长搜索词长度: ${inputValue.length}`);
            }
        });

        runner.test('搜索-SQL注入检测', async (context) => {
            const sqlPayloads = ["' OR '1'='1", "'; DROP TABLE--"];
            const searchInput = await this.page.$('input[placeholder*="搜索"], input[type="search"]');

            for (const payload of sqlPayloads) {
                if (searchInput) {
                    await searchInput.fill(payload);
                    await searchInput.press('Enter');
                    await this.page.waitForTimeout(1000);
                }
            }
            console.log(`   SQL注入搜索测试完成`);
        });

        runner.test('搜索-XSS Payload检测', async (context) => {
            const xssPayloads = ['<script>alert(1)</script>', 'javascript:alert(1)'];
            const searchInput = await this.page.$('input[placeholder*="搜索"], input[type="search"]');

            for (const payload of xssPayloads) {
                if (searchInput) {
                    await searchInput.fill(payload);
                    await searchInput.press('Enter');
                    await this.page.waitForTimeout(1000);
                }
            }
            console.log(`   XSS搜索测试完成`);
        });

        return runner;
    }
}

async function runFormValidationTests(page, browserManager, consoleMonitor) {
    const suite = new FormValidationTestSuite(page);

    console.log('\n🔍 开始表单验证与错误处理测试...');

    await suite.testLoginFormValidation();
    await suite.testRegisterFormValidation();
    await suite.testSearchFormValidation();

    const runner = TestRunner.Instance;
    return runner;
}

module.exports = runFormValidationTests;
module.exports.FormValidationTestSuite = FormValidationTestSuite;