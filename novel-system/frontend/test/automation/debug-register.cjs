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

    const ts = Date.now().toString().slice(-6);
    const username = `test_${ts}`;
    console.log(`\n=== 测试注册: ${username} ===`);
    await page.goto('http://localhost:5173/register', { waitUntil: 'networkidle' });
    await page.waitForTimeout(2000);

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
        await page.keyboard.type(username, { delay: 50 });
        const val = await usernameInput.inputValue();
        console.log(`用户名输入值: "${val}"`);
    }

    const pwdInputs = await page.$$('input[type="password"]');
    for (let i = 0; i < pwdInputs.length; i++) {
        await pwdInputs[i].click();
        await page.keyboard.type('Test123456', { delay: 50 });
        const val = await pwdInputs[i].inputValue();
        console.log(`密码输入框[${i}]值: "${val}"`);
    }

    // 点击注册按钮
    const regBtn = await page.$('button:has-text("注册")');
    if (regBtn) {
        console.log('找到注册按钮，点击...');
        await regBtn.click();
    } else {
        const buttons = await page.$$eval('button', els => els.map(e => ({
            text: e.textContent.trim(),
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
    console.log('\n注册结果:', JSON.stringify(result, null, 2));

    await page.waitForTimeout(3000);
    await browser.close();
})();
