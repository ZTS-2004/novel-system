const VisualTestRunner = require('./core/VisualTestRunner.cjs');

async function main() {
    const runner = new VisualTestRunner();
    try {
        await runner.initialize();
        await runner.delay(3000);

        const result = await runner.runVisualTestFlow('Debug_API', async (r) => {
            r.totalSteps = 4;

            // 直接在浏览器中调用注册API
            await r.navigateTo('http://localhost:5173/home', '首页');
            await r.delay(2000);

            const ts = Date.now();
            const testUser = `api_test_${ts}`;

            console.log('\n📝 测试注册API...');
            const regResult = await runner.browserManager.page.evaluate(async (username) => {
                try {
                    const response = await fetch('/api/users/register', {
                        method: 'POST',
                        headers: { 'Content-Type': 'application/json' },
                        body: JSON.stringify({
                            username: username,
                            password: 'Test123456',
                            email: `${username}@test.com`
                        })
                    });
                    const text = await response.text();
                    let data;
                    try { data = JSON.parse(text); } catch(e) { return { status: response.status, rawText: text.substring(0, 500), parseError: e.message }; }
                    return { status: response.status, data: data };
                } catch (e) {
                    return { error: e.message };
                }
            }, testUser);
            console.log('  注册结果:', JSON.stringify(regResult, null, 2));

            console.log('\n📝 测试登录API...');
            const loginResult = await runner.browserManager.page.evaluate(async (username) => {
                try {
                    const response = await fetch('/api/users/login', {
                        method: 'POST',
                        headers: { 'Content-Type': 'application/json' },
                        body: JSON.stringify({
                            username: username,
                            password: 'Test123456'
                        })
                    });
                    const text = await response.text();
                    let data;
                    try { data = JSON.parse(text); } catch(e) { return { status: response.status, rawText: text.substring(0, 500), parseError: e.message }; }
                    return { status: response.status, data: data };
                } catch (e) {
                    return { error: e.message };
                }
            }, testUser);
            console.log('  登录结果:', JSON.stringify(loginResult, null, 2));

            // 测试admin登录
            console.log('\n📝 测试admin登录API...');
            const adminResult = await runner.browserManager.page.evaluate(async () => {
                try {
                    const response = await fetch('/api/users/login', {
                        method: 'POST',
                        headers: { 'Content-Type': 'application/json' },
                        body: JSON.stringify({ username: 'admin', password: 'admin123' })
                    });
                    const text = await response.text();
                    let data;
                    try { data = JSON.parse(text); } catch(e) { return { status: response.status, rawText: text.substring(0, 500) }; }
                    return { status: response.status, data: data };
                } catch (e) {
                    return { error: e.message };
                }
            });
            console.log('  Admin结果:', JSON.stringify(adminResult, null, 2));

        });

        console.log('\n⏳ 3秒后关闭...');
        await runner.delay(3000);
    } catch (error) {
        console.error('\n💥 出错:', error.message);
    } finally {
        await runner.close();
        process.exit(0);
    }
}

main().catch(console.error);
