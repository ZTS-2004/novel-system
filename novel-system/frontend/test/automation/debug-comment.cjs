const VisualTestRunner = require('./core/VisualTestRunner.cjs');

async function main() {
    const runner = new VisualTestRunner();
    try {
        await runner.initialize();
        await runner.delay(3000);

        const result = await runner.runVisualTestFlow('Debug_Comment', async (r) => {
            r.totalSteps = 10;
            const ts = Date.now();
            const username = `debug_c_${ts}`;
            const password = 'Test123456';

            // 注册
            await r.navigateTo('http://localhost:5173/register', '注册页');
            await r.delay(1500);
            await r.safeType('input[placeholder*="用户名"], input[name="username"]', username, '用户名', true);
            await r.safeType('input[type="password"]:not([placeholder*="确认"])', password, '密码', true);
            const confirmEl = await runner.browserManager.page.$('input[placeholder*="确认"]');
            if (confirmEl) await r.safeType('input[placeholder*="确认"]', password, '确认密码');
            await r.safeClick('button[type="submit"], button:has-text("注册")', '注册');

            // 等待登录
            let tokenFound = false;
            for (let i = 0; i < 16; i++) {
                await runner.delay(500);
                tokenFound = await runner.browserManager.page.evaluate(() => !!localStorage.getItem('token'));
                if (tokenFound) break;
            }
            console.log(`\n  注册后Token: ${tokenFound ? '✅' : '❌'}`);

            if (!tokenFound) {
                await r.navigateTo('http://localhost:5173/login', '登录页');
                await r.delay(1500);
                await r.safeType('input[placeholder*="用户名"], input[name="username"]', username, '用户名', true);
                await r.safeType('input[type="password"]', password, '密码', true);
                await r.safeClick('button[type="submit"], button:has-text("登录")', '登录');
                for (let i = 0; i < 16; i++) {
                    await runner.delay(500);
                    tokenFound = await runner.browserManager.page.evaluate(() => !!localStorage.getItem('token'));
                    if (tokenFound) break;
                }
                console.log(`  登录后Token: ${tokenFound ? '✅' : '❌'}`);
            }

            // 进入小说详情页
            await r.navigateTo('http://localhost:5173/novel/1', '小说详情页');
            await r.delay(3000);

            // 检查页面状态
            const pageInfo = await runner.browserManager.page.evaluate(() => {
                const ta = document.querySelector('textarea');
                return {
                    url: window.location.href,
                    localStorageToken: !!localStorage.getItem('token'),
                    localStorageUser: localStorage.getItem('user'),
                    hasTextarea: !!ta,
                    textareaDisabled: ta ? ta.disabled : null,
                    textareaPlaceholder: ta ? ta.placeholder : null,
                    bodyText: document.body.innerText.substring(0, 300)
                };
            });

            console.log('\n📝 页面状态:');
            console.log(`  URL: ${pageInfo.url}`);
            console.log(`  localStorage Token: ${pageInfo.localStorageToken ? '✅' : '❌'}`);
            console.log(`  localStorage User: ${pageInfo.localStorageUser ? '✅' : '❌'}`);
            if (pageInfo.localStorageUser) {
                try {
                    const u = JSON.parse(pageInfo.localStorageUser);
                    console.log(`  用户角色: ${u.role}`);
                } catch (e) {}
            }
            console.log(`  textarea存在: ${pageInfo.hasTextarea ? '✅' : '❌'}`);
            console.log(`  textarea禁用: ${pageInfo.textareaDisabled}`);
            console.log(`  textarea占位符: ${pageInfo.textareaPlaceholder}`);

            // 检查 Pinia store 状态
            const storeState = await runner.browserManager.page.evaluate(() => {
                const app = document.querySelector('#app').__vue_app__;
                if (!app) return { error: 'No Vue app' };
                const pinia = app.config.globalProperties.$pinia;
                if (!pinia) return { error: 'No Pinia' };
                const userStore = pinia.state.value.user;
                if (!userStore) return { error: 'No user store' };
                return {
                    token: userStore.token,
                    user: userStore.user,
                    isLoggedIn: !!userStore.token
                };
            });
            console.log('\n📝 Pinia Store:');
            console.log(`  Token: ${storeState.token ? '✅' : '❌'}`);
            console.log(`  User: ${storeState.user ? '✅' : '❌'}`);
            console.log(`  isLoggedIn: ${storeState.isLoggedIn ? '✅' : '❌'}`);
            if (storeState.error) console.log(`  Error: ${storeState.error}`);

            await r.takeScreenshot('debug_comment');
        });

        console.log('\n⏳ 5秒后关闭...');
        await runner.delay(5000);
    } catch (error) {
        console.error('\n💥 出错:', error.message);
    } finally {
        await runner.close();
        process.exit(0);
    }
}

main().catch(console.error);
