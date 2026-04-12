const { chromium } = require('playwright');

(async () => {
    const browser = await chromium.launch({ headless: false, slowMo: 300 });
    const page = await browser.newPage();

    page.on('response', async (response) => {
        const url = response.url();
        if (url.includes('/api/auth/')) {
            console.log(`📡 API: ${url} → ${response.status()}`);
            try {
                const body = await response.json();
                console.log(`   Body: ${JSON.stringify(body).substring(0, 300)}`);
            } catch (e) {}
        }
    });

    const ts = Date.now().toString().slice(-6);
    const username = `debug_${ts}`;
    const password = 'Test123456';

    // Step 1: 注册
    console.log(`\n=== Step 1: 注册 ${username} ===`);
    await page.goto('http://localhost:5173/register', { waitUntil: 'networkidle' });
    await page.waitForTimeout(2000);

    const usernameInput = await page.$('input[placeholder*="用户名"]');
    if (usernameInput) {
        await usernameInput.click();
        await page.keyboard.type(username, { delay: 50 });
    }
    const pwdInputs = await page.$$('input[type="password"]');
    for (const input of pwdInputs) {
        await input.click();
        await page.keyboard.type(password, { delay: 50 });
    }
    const regBtn = await page.$('button:has-text("注册")');
    if (regBtn) await regBtn.click();
    await page.waitForTimeout(5000);

    let result = await page.evaluate(() => ({
        url: window.location.href,
        token: localStorage.getItem('token'),
        user: localStorage.getItem('user')
    }));
    console.log(`注册后: URL=${result.url}, token=${result.token ? '有' : '无'}`);

    // Step 2: 登出
    console.log('\n=== Step 2: 登出 ===');
    await page.evaluate(() => {
        localStorage.removeItem('token');
        localStorage.removeItem('user');
    });
    await page.goto('http://localhost:5173/home', { waitUntil: 'networkidle' });
    await page.waitForTimeout(2000);

    result = await page.evaluate(() => ({
        url: window.location.href,
        token: localStorage.getItem('token')
    }));
    console.log(`登出后: URL=${result.url}, token=${result.token ? '有' : '无'}`);

    // Step 3: 重新登录
    console.log('\n=== Step 3: 重新登录 ===');
    await page.goto('http://localhost:5173/login', { waitUntil: 'networkidle' });
    await page.waitForTimeout(2000);

    // 检查登录页面状态
    const loginPageInfo = await page.evaluate(() => ({
        url: window.location.href,
        inputs: Array.from(document.querySelectorAll('input')).map(e => ({
            type: e.type,
            placeholder: e.placeholder,
            className: e.className,
            value: e.value,
            visible: e.offsetParent !== null
        })),
        buttons: Array.from(document.querySelectorAll('button')).map(e => ({
            text: e.textContent.trim(),
            className: e.className,
            type: e.type
        }))
    }));
    console.log('登录页面URL:', loginPageInfo.url);
    console.log('输入框:', JSON.stringify(loginPageInfo.inputs, null, 2));
    console.log('按钮:', JSON.stringify(loginPageInfo.buttons, null, 2));

    // 输入用户名
    const loginUsername = await page.$('input[placeholder*="用户名"]');
    if (loginUsername) {
        await loginUsername.click();
        await page.keyboard.type(username, { delay: 50 });
        const val = await loginUsername.inputValue();
        console.log(`用户名输入值: "${val}"`);
    } else {
        console.log('❌ 未找到用户名输入框');
    }

    // 输入密码
    const loginPassword = await page.$('input[type="password"]');
    if (loginPassword) {
        await loginPassword.click();
        await page.keyboard.type(password, { delay: 50 });
        const val = await loginPassword.inputValue();
        console.log(`密码输入值: "${val}"`);
    } else {
        console.log('❌ 未找到密码输入框');
    }

    // 点击登录按钮
    const loginBtn = await page.$('button:has-text("登录")');
    if (loginBtn) {
        console.log('点击登录按钮...');
        await loginBtn.click();
    } else {
        console.log('❌ 未找到登录按钮');
        // 尝试其他选择器
        const submitBtn = await page.$('button.submit-btn, button[type="submit"]');
        if (submitBtn) {
            console.log('找到submit按钮，点击...');
            await submitBtn.click();
        }
    }

    await page.waitForTimeout(5000);

    result = await page.evaluate(() => ({
        url: window.location.href,
        token: localStorage.getItem('token'),
        user: localStorage.getItem('user')
    }));
    console.log(`\n重新登录结果: URL=${result.url}, token=${result.token ? '有' : '无'}`);
    if (result.token) {
        console.log('✅ 重新登录成功！');
    } else {
        console.log('❌ 重新登录失败！');
    }

    await page.waitForTimeout(3000);
    await browser.close();
})();
