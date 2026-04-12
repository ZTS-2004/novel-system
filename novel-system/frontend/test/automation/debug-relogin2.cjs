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
    const username = `debug2_${ts}`;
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
        token: localStorage.getItem('token')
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

    // Step 3: 重新登录 - 使用 submit-btn 选择器
    console.log('\n=== Step 3: 重新登录 ===');
    await page.goto('http://localhost:5173/login', { waitUntil: 'networkidle' });
    await page.waitForTimeout(2000);

    const loginUsername = await page.$('input[placeholder*="用户名"]');
    if (loginUsername) {
        await loginUsername.click();
        await page.keyboard.type(username, { delay: 50 });
    }

    const loginPassword = await page.$('input[type="password"]');
    if (loginPassword) {
        await loginPassword.click();
        await page.keyboard.type(password, { delay: 50 });
    }

    // 使用 submit-btn 而不是 has-text("登录")
    const submitBtn = await page.$('button.submit-btn');
    if (submitBtn) {
        console.log('点击 submit-btn 登录按钮...');
        await submitBtn.click();
    } else {
        console.log('❌ 未找到 submit-btn');
    }

    await page.waitForTimeout(5000);

    result = await page.evaluate(() => ({
        url: window.location.href,
        token: localStorage.getItem('token')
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
