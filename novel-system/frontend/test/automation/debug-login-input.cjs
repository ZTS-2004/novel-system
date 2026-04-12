const { chromium } = require('playwright');

(async () => {
    const browser = await chromium.launch({ headless: false, slowMo: 500 });
    const page = await browser.newPage();

    // 监听网络请求
    page.on('response', async (response) => {
        const url = response.url();
        if (url.includes('/api/auth/')) {
            console.log(`📡 API响应: ${url} → 状态: ${response.status()}`);
            try {
                const body = await response.json();
                console.log(`   响应体: ${JSON.stringify(body).substring(0, 200)}`);
            } catch (e) {}
        }
    });

    // 监听控制台
    page.on('console', msg => {
        if (msg.type() === 'error' || msg.type() === 'warning') {
            console.log(`🖥️ 控制台[${msg.type()}]: ${msg.text()}`);
        }
    });

    console.log('\n=== 测试1: 检查注册页面输入框 ===');
    await page.goto('http://localhost:5173/register', { waitUntil: 'networkidle' });
    await page.waitForTimeout(2000);

    // 检查所有 input 元素
    const inputs = await page.$$eval('input', els => els.map(e => ({
        type: e.type,
        placeholder: e.placeholder,
        name: e.name,
        className: e.className,
        value: e.value,
        visible: e.offsetParent !== null
    })));
    console.log('找到的输入框:', JSON.stringify(inputs, null, 2));

    // 尝试输入
    const ts = Date.now().toString().slice(-6);
    const username = `debug_${ts}`;
    console.log(`\n尝试注册用户: ${username}`);

    // 使用 type 而不是 fill
    const usernameInput = await page.$('input[placeholder*="用户名"]');
    if (usernameInput) {
        await usernameInput.click();
        await page.waitForTimeout(300);
        await usernameInput.type(username);
        const val = await usernameInput.inputValue();
        console.log(`用户名输入后值: "${val}"`);
    } else {
        console.log('❌ 未找到用户名输入框');
    }

    const pwdInputs = await page.$$('input[type="password"]');
    console.log(`找到 ${pwdInputs.length} 个密码输入框`);
    for (let i = 0; i < pwdInputs.length; i++) {
        await pwdInputs[i].click();
        await page.waitForTimeout(300);
        await pwdInputs[i].type('Test123456');
        const val = await pwdInputs[i].inputValue();
        console.log(`密码输入框[${i}]值: "${val}"`);
    }

    // 点击注册
    await page.click('button:has-text("注册")');
    await page.waitForTimeout(5000);

    // 检查结果
    const afterRegister = await page.evaluate(() => ({
        url: window.location.href,
        token: localStorage.getItem('token'),
        user: localStorage.getItem('user')
    }));
    console.log('\n注册后状态:', JSON.stringify(afterRegister, null, 2));

    if (!afterRegister.token) {
        console.log('\n=== 注册失败，尝试登录 ===');
        await page.goto('http://localhost:5173/login', { waitUntil: 'networkidle' });
        await page.waitForTimeout(2000);

        const loginInputs = await page.$$eval('input', els => els.map(e => ({
            type: e.type,
            placeholder: e.placeholder,
            name: e.name,
            className: e.className,
            visible: e.offsetParent !== null
        })));
        console.log('登录页输入框:', JSON.stringify(loginInputs, null, 2));

        const loginUsername = await page.$('input[placeholder*="用户名"]');
        if (loginUsername) {
            await loginUsername.click();
            await loginUsername.type(username);
            const val = await loginUsername.inputValue();
            console.log(`登录用户名值: "${val}"`);
        }

        const loginPwd = await page.$('input[type="password"]');
        if (loginPwd) {
            await loginPwd.click();
            await loginPwd.type('Test123456');
            const val = await loginPwd.inputValue();
            console.log(`登录密码值: "${val}"`);
        }

        await page.click('button:has-text("登录")');
        await page.waitForTimeout(5000);

        const afterLogin = await page.evaluate(() => ({
            url: window.location.href,
            token: localStorage.getItem('token'),
            user: localStorage.getItem('user')
        }));
        console.log('\n登录后状态:', JSON.stringify(afterLogin, null, 2));
    }

    // 测试管理员登录
    console.log('\n=== 测试2: 管理员登录 ===');
    await page.evaluate(() => localStorage.clear());
    await page.goto('http://localhost:5173/login', { waitUntil: 'networkidle' });
    await page.waitForTimeout(2000);

    const adminUsername = await page.$('input[placeholder*="用户名"]');
    if (adminUsername) {
        await adminUsername.click();
        await adminUsername.type('admin');
    }
    const adminPwd = await page.$('input[type="password"]');
    if (adminPwd) {
        await adminPwd.click();
        await adminPwd.type('admin123');
    }
    await page.click('button:has-text("登录")');
    await page.waitForTimeout(5000);

    const adminResult = await page.evaluate(() => ({
        url: window.location.href,
        token: localStorage.getItem('token'),
        user: localStorage.getItem('user')
    }));
    console.log('管理员登录后状态:', JSON.stringify(adminResult, null, 2));

    await page.waitForTimeout(3000);
    await browser.close();
})();
