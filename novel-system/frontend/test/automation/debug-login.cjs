const VisualTestRunner = require('./core/VisualTestRunner.cjs');

async function main() {
    console.log('\n' + '🔧'.repeat(40));
    console.log('🔧   调试登录问题');
    console.log('🔧'.repeat(40));

    const runner = new VisualTestRunner();

    try {
        await runner.initialize();

        console.log('\n⏳ 3秒后开始测试...');
        await runner.delay(3000);

        const result = await runner.runVisualTestFlow('Debug_Login', async (r) => {
            r.totalSteps = 8;

            const timestamp = Date.now();
            const testUsername = `debug_${timestamp}`;
            const testPassword = 'Test123456';

            // 步骤1: 注册
            console.log('\n步骤1: 注册新用户');
            await r.navigateTo('http://localhost:5175/register', '注册页');
            await r.delay(1500);

            await r.safeType('input[placeholder*="用户名"], input[name="username"]',
                           testUsername, '用户名', true);
            await r.safeType('input[type="password"]:not([placeholder*="确认"])',
                           testPassword, '密码', true);
            const confirmInput = await runner.browserManager.page.$('input[placeholder*="确认"]');
            if (confirmInput) {
                await r.safeType('input[placeholder*="确认"]', testPassword, '确认密码');
            }
            await r.safeClick('button[type="submit"], button:has-text("注册")', '注册');
            await r.delay(3000);

            // 步骤2: 检查注册后的状态
            console.log('\n步骤2: 检查注册后的状态');
            let state = await runner.browserManager.page.evaluate(() => {
                return {
                    url: window.location.href,
                    token: localStorage.getItem('token'),
                    user: localStorage.getItem('user')
                };
            });
            console.log(`  URL: ${state.url}`);
            console.log(`  Token: ${state.token ? '✅' : '❌'}`);
            console.log(`  User: ${state.user ? '✅' : '❌'}`);

            // 如果注册没自动登录，手动登录
            if (!state.token) {
                console.log('\n步骤3: 手动登录');
                await r.navigateTo('http://localhost:5175/login', '登录页');
                await r.delay(1500);

                await r.safeType('input[placeholder*="用户名"], input[name="username"]',
                               testUsername, '用户名', true);
                await r.safeType('input[type="password"]',
                               testPassword, '密码', true);
                await r.delay(500);

                // 手动点击并等待
                console.log('  点击登录按钮...');
                await runner.browserManager.page.click('button[type="submit"], button:has-text("登录")');
                await r.delay(4000);

                state = await runner.browserManager.page.evaluate(() => {
                    return {
                        url: window.location.href,
                        token: localStorage.getItem('token'),
                        user: localStorage.getItem('user'),
                        allStorage: Object.keys(localStorage)
                    };
                });
                console.log(`  URL: ${state.url}`);
                console.log(`  Token: ${state.token ? '✅' : '❌'}`);
                console.log(`  User: ${state.user ? '✅' : '❌'}`);
                console.log(`  Storage keys: ${state.allStorage.join(', ')}`);
            }

            // 步骤4: 直接测试API调用
            console.log('\n步骤4: 直接调用API测试');
            const apiResult = await runner.browserManager.page.evaluate(async () => {
                try {
                    const response = await fetch('/api/users/login', {
                        method: 'POST',
                        headers: {
                            'Content-Type': 'application/json'
                        },
                        body: JSON.stringify({
                            username: 'test_user_debug',
                            password: 'Test123456'
                        })
                    });
                    const data = await response.json();
                    return {
                        status: response.status,
                        ok: response.ok,
                        data: data
                    };
                } catch (e) {
                    return { error: e.message };
                }
            });
            console.log('  API结果:', JSON.stringify(apiResult, null, 2));

            // 截图
            await r.takeScreenshot('debug_login');

            console.log('\n✅ 调试完成');

        });

        result.name = 'Debug_Login';

        console.log('\n' + '═'.repeat(70));

        console.log('\n⏳ 5秒后关闭浏览器...');
        await runner.delay(5000);

    } catch (error) {
        console.error('\n💥 调试出错:', error.message);
    } finally {
        await runner.close();
        process.exit(0);
    }
}

main().catch(console.error);
