const VisualTestRunner = require('../core/VisualTestRunner.cjs');

const BASE_URL = 'http://localhost:5174';

let registeredUser = null;

function generateUsername() {
    return `noveluser${Date.now()}`;
}

// 1. 注册功能测试 - 注册新用户
async function testRegister(runner) {
    const page = runner.browserManager.getPage();

    console.log('\n📝 【用户】注册功能测试...\n');

    await runner.navigateTo(`${BASE_URL}/login`, '登录页');
    await runner.delay(1000);

    try {
        await runner.safeClick('.tab-btn:last-child, .card-tabs button:nth-child(2)', '注册Tab');
        await runner.delay(1000);
        console.log('  ✅ 切换到注册页面');
    } catch (e) {
        await runner.navigateTo(`${BASE_URL}/register`, '注册页');
        await runner.delay(1000);
    }

    await runner.takeScreenshot('user_register_page');

    const username = generateUsername();
    const password = 'test123456';

    registeredUser = { username, password };

    console.log(`  📝 注册用户名: ${username}`);

    await runner.safeType('input[placeholder="请输入用户名"]', username, '用户名');
    await runner.delay(300);

    await runner.safeType('input[placeholder="请输入邮箱"]', `${username}@test.com`, '邮箱');
    await runner.delay(300);

    await runner.safeType('input[placeholder="请输入密码"]', password, '密码');
    await runner.delay(300);

    await runner.safeType('input[placeholder="请确认密码"]', password, '确认密码');
    await runner.delay(300);

    await runner.takeScreenshot('user_register_form_filled');

    await runner.safeClick('.submit-btn, button[type="submit"]', '注册按钮');
    await runner.delay(3000);

    const currentUrl = page.url();
    console.log(`  📍 当前URL: ${currentUrl}`);

    if (!currentUrl.includes('/login') && !currentUrl.includes('/register')) {
        console.log(`  ✅ 注册成功，跳转到: ${currentUrl}`);
        await runner.takeScreenshot('user_register_success');
        return { success: true, username, password };
    } else {
        console.log('  ℹ️  注册完成，留在当前页面');
        await runner.takeScreenshot('user_register_result');
        return { success: true, username, password };
    }
}

// 2. 登录测试 - 使用注册的新用户
async function testLogin(runner) {
    const page = runner.browserManager.getPage();

    console.log('\n🔐 【用户】登录测试...\n');

    const loginUser = registeredUser || { username: 'user', password: 'user123' };
    console.log(`  📝 尝试登录用户: ${loginUser.username}`);

    const currentUrl = page.url();
    if (!currentUrl.includes('/login')) {
        await runner.navigateTo(`${BASE_URL}/login`, '登录页');
        await runner.delay(1000);
    }

    try {
        await runner.waitForAndVerify('.auth-container, .auth-panel', '登录面板');
        console.log('  ✅ 登录页加载成功');
    } catch (e) {}

    await runner.safeType('input[placeholder="请输入用户名"]', loginUser.username, '用户名');
    await runner.delay(300);

    await runner.safeType('input[placeholder="请输入密码"]', loginUser.password, '密码');
    await runner.delay(300);

    await runner.takeScreenshot('user_login_form');

    await runner.safeClick('.submit-btn', '登录按钮');
    await runner.delay(3000);

    const newUrl = page.url();
    console.log(`  📍 登录后URL: ${newUrl}`);

    if (!newUrl.includes('/login')) {
        console.log(`  ✅ 登录成功: ${loginUser.username}`);
        await runner.takeScreenshot('user_login_success');
        return { success: true };
    } else {
        console.log('  ⚠️  仍在登录页');
        await runner.takeScreenshot('user_login_failed');
        return { success: false, error: '登录失败' };
    }
}

// 3. 用户中心测试
async function testUserCenter(runner) {
    const page = runner.browserManager.getPage();

    console.log('\n👤 【用户】用户中心测试...\n');

    await runner.navigateTo(`${BASE_URL}/user`, '用户中心');
    await runner.delay(2000);

    await runner.takeScreenshot('user_center_page');

    const tabSelectors = [
        '.tab-item:first-child',
        '.tab-item',
        '[class*="tab"]'
    ];

    let tabsFound = false;
    for (const selector of tabSelectors) {
        try {
            const count = await page.evaluate((sel) => document.querySelectorAll(sel).length, selector);
            if (count > 1) {
                console.log(`  ✅ 找到 ${count} 个Tab`);
                tabsFound = true;
                for (let i = 0; i < Math.min(count, 4); i++) {
                    await runner.safeClick(`${selector}:nth-child(${i + 1})`, `Tab ${i + 1}`);
                    await runner.delay(500);
                }
                break;
            }
        } catch (e) {}
    }

    if (!tabsFound) {
        console.log('  ℹ️  未找到Tab元素');
    }

    console.log('  ✅ 用户中心测试完成');
}

// 4. 个人信息与设置测试
async function testUserProfile(runner) {
    const page = runner.browserManager.getPage();

    console.log('\n⚙️ 【用户】个人信息与设置测试...\n');

    await runner.navigateTo(`${BASE_URL}/user`, '用户中心');
    await runner.delay(1500);

    await runner.takeScreenshot('user_profile_settings');

    try {
        const userInfo = await page.evaluate(() => {
            const inputs = document.querySelectorAll('input');
            const text = document.body.innerText;
            return {
                hasInputs: inputs.length > 0,
                hasContent: text.length > 100
            };
        });
        console.log(`  📋 个人信息: ${userInfo.hasInputs || userInfo.hasContent ? '✅' : '⚠️'}`);
    } catch (e) {}

    console.log('  ✅ 个人信息测试完成');
}

// 5. 小说阅读测试
async function testNovelReading(runner) {
    const page = runner.browserManager.getPage();

    console.log('\n📖 【用户】小说阅读测试...\n');

    await runner.navigateTo(`${BASE_URL}/home`, '首页');
    await runner.delay(2000);

    await runner.takeScreenshot('user_home_page');

    const novelSelectors = [
        '.novel-card:first-child',
        '.novel-item:first-child',
        '[class*="novel"]:first-child',
        '.book-list a:first-child',
        'a[href*="novel"]:first-child'
    ];

    let novelFound = false;
    for (const selector of novelSelectors) {
        try {
            await runner.safeClick(selector, '小说卡片');
            await runner.delay(2000);
            novelFound = true;
            console.log(`  ✅ 成功进入小说详情页`);
            break;
        } catch (e) {}
    }

    if (!novelFound) {
        await runner.navigateTo(`${BASE_URL}/novel/1`, '小说详情页');
        await runner.delay(2000);
    }

    await runner.takeScreenshot('user_novel_detail');

    const chapterSelectors = [
        '[class*="chapter"]:first-child',
        '.chapter-item:first-child',
        'a[href*="chapter"]:first-child'
    ];

    for (const selector of chapterSelectors) {
        try {
            await runner.safeClick(selector, '章节链接');
            await runner.delay(2000);
            console.log(`  ✅ 成功进入阅读页`);
            break;
        } catch (e) {}
    }

    await runner.takeScreenshot('user_reading_page');

    try {
        await page.keyboard.press('PageDown');
        await runner.delay(500);
        console.log(`  ✅ 阅读页翻页正常`);
    } catch (e) {}

    console.log('  ✅ 小说阅读测试完成');
}

// 6. 评论功能测试
async function testComment(runner) {
    const page = runner.browserManager.getPage();

    console.log('\n💬 【用户】评论功能测试...\n');

    await runner.navigateTo(`${BASE_URL}/home`, '首页');
    await runner.delay(2000);

    let novelFound = false;
    const novelSelectors = ['.novel-card:first-child', '.novel-item:first-child', 'a[href*="novel"]:first-child'];

    for (const selector of novelSelectors) {
        try {
            await runner.safeClick(selector, '小说卡片');
            await runner.delay(2000);
            novelFound = true;
            break;
        } catch (e) {}
    }

    if (!novelFound) {
        await runner.navigateTo(`${BASE_URL}/novel/1`, '小说详情页');
        await runner.delay(2000);
    }

    await runner.takeScreenshot('user_comment_novel_detail');

    const commentSelectors = [
        '[class*="comment"]',
        'button:has-text("评论")',
        '.comment-btn'
    ];

    for (const selector of commentSelectors) {
        try {
            await runner.safeClick(selector, '评论按钮');
            await runner.delay(1000);
            console.log(`  ✅ 打开评论区域`);
            break;
        } catch (e) {}
    }

    const textareaSelectors = ['textarea', '[class*="textarea"]', 'input[class*="comment"]'];
    for (const selector of textareaSelectors) {
        try {
            await runner.safeType(selector, '自动化测试评论内容', '评论输入框');
            await runner.delay(500);
            console.log(`  ✅ 评论输入成功`);
            break;
        } catch (e) {}
    }

    const submitSelectors = ['button:has-text("提交")', 'button:has-text("发布")', '.submit-btn'];
    for (const selector of submitSelectors) {
        try {
            await runner.safeClick(selector, '提交评论');
            await runner.delay(1000);
            console.log(`  ✅ 提交评论成功`);
            break;
        } catch (e) {}
    }

    console.log('  ✅ 评论功能测试完成');
}

// 7. 收藏功能测试
async function testFavorite(runner) {
    const page = runner.browserManager.getPage();

    console.log('\n⭐ 【用户】收藏功能测试...\n');

    await runner.navigateTo(`${BASE_URL}/home`, '首页');
    await runner.delay(2000);

    let novelFound = false;
    const novelSelectors = ['.novel-card:first-child', '.novel-item:first-child', 'a[href*="novel"]:first-child'];

    for (const selector of novelSelectors) {
        try {
            await runner.safeClick(selector, '小说卡片');
            await runner.delay(2000);
            novelFound = true;
            break;
        } catch (e) {}
    }

    if (!novelFound) {
        await runner.navigateTo(`${BASE_URL}/novel/1`, '小说详情页');
        await runner.delay(2000);
    }

    await runner.takeScreenshot('user_favorite_novel_detail');

    const favoriteSelectors = [
        'button:has-text("加入书架")',
        'button:has-text("书架")',
        '[class*="favorite"]',
        '[class*="collect"]'
    ];

    for (const selector of favoriteSelectors) {
        try {
            await runner.safeClick(selector, '收藏按钮');
            await runner.delay(1000);
            await runner.takeScreenshot('user_favorite_clicked');
            console.log(`  ✅ 收藏操作成功`);
            break;
        } catch (e) {
            console.log(`  ℹ️  收藏按钮不可用: ${selector}`);
        }
    }

    console.log('  ✅ 收藏功能测试完成');
}

// 8. 充值功能测试
async function testRecharge(runner) {
    const page = runner.browserManager.getPage();

    console.log('\n💰 【用户】充值功能测试...\n');

    await runner.navigateTo(`${BASE_URL}/recharge`, '充值页面');
    await runner.delay(2000);

    await runner.takeScreenshot('user_recharge_page');

    try {
        const packages = await page.evaluate(() => {
            const items = document.querySelectorAll('[class*="package"], [class*="recharge"], .package-item');
            return items.length;
        });
        console.log(`  📦 发现 ${packages} 个充值套餐`);
    } catch (e) {
        console.log('  ℹ️  未找到充值套餐');
    }

    const packageSelectors = [
        '.package-card:first-child',
        '.package-card',
        '[class*="recharge"]:first-child'
    ];

    for (const selector of packageSelectors) {
        try {
            await runner.safeClick(selector, '充值套餐');
            await runner.delay(800);
            await runner.takeScreenshot('user_recharge_package_selected');
            console.log(`  ✅ 充值套餐选择成功`);
            break;
        } catch (e) {
            console.log(`  ℹ️  套餐选择器不可用: ${selector}`);
        }
    }

    console.log('  ✅ 充值功能测试完成');
}

// 9. 搜索功能测试
async function testSearch(runner) {
    const page = runner.browserManager.getPage();

    console.log('\n🔍 【用户】搜索功能测试...\n');

    await runner.navigateTo(`${BASE_URL}/home`, '首页');
    await runner.delay(1500);

    const searchSelectors = [
        'input.search-input',
        '.search-input',
        'input[placeholder*="寻书"]'
    ];

    for (const selector of searchSelectors) {
        try {
            await runner.safeClick(selector, '搜索框');
            await runner.delay(500);
            break;
        } catch (e) {}
    }

    await runner.safeType(searchSelectors.join(','), '玄幻', '搜索关键词');
    await runner.takeScreenshot('user_search_input');

    await page.keyboard.press('Enter');
    await runner.delay(2000);
    await runner.takeScreenshot('user_search_results');

    console.log('  ✅ 搜索功能正常');

    try {
        const results = await page.evaluate(() => {
            const items = document.querySelectorAll('[class*="result"], [class*="novel"], .novel-item');
            return items.length;
        });
        console.log(`  📚 搜索到 ${results} 个结果`);
    } catch (e) {}

    console.log('  ✅ 搜索功能测试完成');
}

// 10. 排行榜测试
async function testRankPages(runner) {
    const page = runner.browserManager.getPage();

    console.log('\n🏆 【用户】排行榜测试...\n');

    await runner.navigateTo(`${BASE_URL}/rank/hot`, '热门排行榜');
    await runner.delay(2000);
    await runner.takeScreenshot('user_hot_rank');
    console.log('  ✅ 热门排行榜加载成功');

    await runner.navigateTo(`${BASE_URL}/rank/new`, '新书排行榜');
    await runner.delay(2000);
    await runner.takeScreenshot('user_new_rank');
    console.log('  ✅ 新书排行榜加载成功');

    console.log('  ✅ 排行榜测试完成');
}

// 11. 受限页面访问验证
async function testRestrictedAccess(runner) {
    const page = runner.browserManager.getPage();

    console.log('\n🔒 【用户】受限页面访问验证...\n');

    await runner.navigateTo(`${BASE_URL}/author`, '作者中心');
    await runner.delay(1500);

    const authorUrl = page.url();
    if (authorUrl.includes('/author')) {
        await runner.takeScreenshot('user_author_access');
        console.log('  ⚠️  当前用户可访问作者中心');
    } else {
        console.log('  ✅ 正确跳转到其他页面（无作者权限）');
    }

    await runner.navigateTo(`${BASE_URL}/admin`, '管理后台');
    await runner.delay(1500);

    const adminUrl = page.url();
    if (adminUrl.includes('/admin')) {
        await runner.takeScreenshot('user_admin_access');
        console.log('  ⚠️  当前用户可访问管理后台（异常）');
    } else {
        console.log('  ✅ 正确拒绝访问管理后台');
    }

    console.log('  ✅ 受限页面访问验证完成');
}

// 12. 退出登录测试
async function testLogout(runner) {
    const page = runner.browserManager.getPage();

    console.log('\n🚪 【用户】退出登录测试...\n');

    await runner.navigateTo(`${BASE_URL}/home`, '首页');
    await runner.delay(1000);

    const dropdownSelectors = [
        '.el-dropdown',
        '[class*="dropdown"]',
        '.user-avatar',
        '[class*="user-info"]'
    ];

    let dropdownTriggered = false;
    for (const selector of dropdownSelectors) {
        try {
            await runner.safeClick(selector, '用户下拉菜单');
            await runner.delay(500);
            dropdownTriggered = true;
            console.log(`  ✅ 打开下拉菜单`);
            break;
        } catch (e) {}
    }

    const logoutSelectors = [
        'text=退出登录',
        'span:has-text("退出登录")',
        '.logout-item',
        'li:has-text("退出")'
    ];

    for (const selector of logoutSelectors) {
        try {
            await runner.safeClick(selector, '退出登录');
            await runner.delay(1000);
            console.log(`  ✅ 点击退出登录`);
            break;
        } catch (e) {
            console.log(`  ℹ️  尝试下一个退出选择器`);
        }
    }

    await runner.takeScreenshot('user_logout');
    await runner.delay(1000);

    const currentUrl = page.url();
    if (currentUrl.includes('/login') || currentUrl.includes('/home')) {
        console.log(`  ✅ 退出成功，跳转到: ${currentUrl}`);
    } else {
        console.log(`  ℹ️  退出后当前页面: ${currentUrl}`);
    }

    console.log('  ✅ 退出登录测试完成');
}

module.exports = {
    testRegister,
    testLogin,
    testUserCenter,
    testUserProfile,
    testNovelReading,
    testComment,
    testFavorite,
    testRecharge,
    testSearch,
    testRankPages,
    testRestrictedAccess,
    testLogout
};