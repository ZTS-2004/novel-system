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

    page.on('console', msg => {
        if (msg.type() === 'error' || msg.type() === 'warning') {
            console.log(`🖥️ [${msg.type()}]: ${msg.text()}`);
        }
    });

    // 测试登录
    console.log('=== 测试管理员登录 ===');
    await page.goto('http://localhost:5173/login', { waitUntil: 'networkidle' });
    await page.waitForTimeout(2000);

    // 检查输入框
    const inputs = await page.$$eval('input', els => els.map(e => ({
        type: e.type,
        placeholder: e.placeholder,
        className: e.className,
        visible: e.offsetParent !== null
    })));
    console.log('输入框:', JSON.stringify(inputs, null, 2));

    // 使用 type 方法输入
    const usernameInput = await page.$('input[placeholder*="用户名"]');
    if (usernameInput) {
        await usernameInput.click();
        await page.keyboard.type('admin', { delay: 50 });
        const val = await usernameInput.inputValue();
        console.log(`用户名输入值: "${val}"`);
    }

    const pwdInput = await page.$('input[type="password"]');
    if (pwdInput) {
        await pwdInput.click();
        await page.keyboard.type('admin123', { delay: 50 });
        const val = await pwdInput.inputValue();
        console.log(`密码输入值: "${val}"`);
    }

    // 点击登录按钮
    const submitBtn = await page.$('button.submit-btn');
    if (submitBtn) {
        console.log('找到提交按钮，点击...');
        await submitBtn.click();
    } else {
        console.log('❌ 未找到提交按钮');
        const buttons = await page.$$eval('button', els => els.map(e => ({
            text: e.textContent,
            className: e.className,
            type: e.type
        })));
        console.log('所有按钮:', JSON.stringify(buttons, null, 2));
    }

    await page.waitForTimeout(5000);

    const result = await page.evaluate(() => ({
        url: window.location.href,
        token: localStorage.getItem('token'),
        user: localStorage.getItem('user')
    }));
    console.log('\n登录结果:', JSON.stringify(result, null, 2));

    await page.waitForTimeout(3000);
    await browser.close();
})();
