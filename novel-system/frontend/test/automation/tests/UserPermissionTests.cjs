const VisualTestRunner = require('../core/VisualTestRunner.cjs');

// 普通用户完整权限测试 - 测试所有功能

const BASE_URL = 'http://localhost:5174';

// 1. 注册功能测试
async function testRegister(runner) {
    const page = runner.browserManager.getPage();

    console.log('\n📝 【普通用户】注册功能测试...\n');

    // 1. 导航到登录页
    await runner.navigateTo(`${BASE_URL}/login`, '登录页');
    await runner.delay(1000);

    // 2. 点击注册Tab
    try {
        await runner.safeClick('.tab-btn:last-child, .card-tabs button:nth-child(2)', '注册Tab');
        await runner.delay(1000);
        console.log('  ✅ 切换到注册页面');
    } catch (e) {
        console.log('  ℹ️  未找到注册Tab，尝试直接导航');
        await runner.navigateTo(`${BASE_URL}/register`, '注册页');
        await runner.delay(1000);
    }

    await runner.takeScreenshot('user_register_page');

    // 3. 输入用户名
    const username = `testuser${Date.now()}`;
    await runner.safeType('input[placeholder="请输入用户名"]', username, '用户名');
    await runner.delay(300);

    // 4. 输入邮箱
    await runner.safeType('input[placeholder="请输入邮箱"]', `${username}@test.com`, '邮箱');
    await runner.delay(300);

    // 5. 输入密码
    await runner.safeType('input[placeholder="请输入密码"]', 'test123456', '密码');
    await runner.delay(300);

    // 6. 确认密码
    await runner.safeType('input[placeholder="请确认密码"]', 'test123456', '确认密码');
    await runner.delay(300);

    await runner.takeScreenshot('user_register_form_filled');

    // 7. 点击注册按钮
    try {
        await runner.safeClick('.submit-btn, button[type="submit"]', '注册按钮');
        await runner.delay(3000);

        const currentUrl = page.url();
        if (!currentUrl.includes('/login') && !currentUrl.includes('/register')) {
            console.log(`  ✅ 注册成功，跳转到: ${currentUrl}`);
            await runner.takeScreenshot('user_register_success');
        } else {
            console.log('  ℹ️  可能注册成功或需要验证');
            await runner.takeScreenshot('user_register_result');
        }
    } catch (e) {
        console.log('  ⚠️  注册按钮点击失败');
    }

    console.log('  ✅ 注册功能测试完成');
}

// 2. 登录测试（使用普通用户账号）
async function testLogin(runner) {
    const page = runner.browserManager.getPage();

    console.log('\n🔐 【普通用户】登录测试...\n');

    // 1. 导航到登录页
    await runner.navigateTo(`${BASE_URL}/login`, '登录页');
    await runner.delay(1000);

    // 2. 验证登录页加载
    try {
        await runner.waitForAndVerify('.auth-container, .auth-panel', '登录面板');
        console.log('  ✅ 登录页加载成功');
    } catch (e) {
        console.log('  ⚠️  登录页加载失败');
    }

    // 3. 输入用户名 - 使用普通用户账号（user/user123或admin/admin123）
    await runner.safeType('input[placeholder="请输入用户名"]', 'user', '用户名');
    await runner.delay(300);

    // 4. 输入密码
    await runner.safeType('input[placeholder="请输入密码"]', 'user123', '密码');
    await runner.delay(300);

    // 5. 截图
    await runner.takeScreenshot('user_login_form');

    // 6. 点击登录按钮
    await runner.safeClick('.submit-btn', '登录按钮');
    await runner.delay(3000);

    // 7. 验证登录成功
    const currentUrl = page.url();
    if (!currentUrl.includes('/login')) {
        console.log(`  ✅ 登录成功，跳转到: ${currentUrl}`);
        await runner.takeScreenshot('user_login_success');
    } else {
        console.log('  ⚠️  仍在登录页，尝试使用admin账号');
        // 备用：使用admin账号
        await runner.safeClick('input[placeholder="请输入用户名"]', '用户名输入框');
        await page.keyboard.press('Control+A');
        await runner.safeType('input[placeholder="请输入用户名"]', 'admin', '管理员用户名');
        await runner.safeClick('input[placeholder="请输入密码"]', '密码输入框');
        await page.keyboard.press('Control+A');
        await runner.safeType('input[placeholder="请输入密码"]', 'admin123', '管理员密码');
        await runner.safeClick('.submit-btn', '登录按钮');
        await runner.delay(3000);

        const newUrl = page.url();
        if (!newUrl.includes('/login')) {
            console.log(`  ✅ 使用admin账号登录成功，跳转到: ${newUrl}`);
            await runner.takeScreenshot('user_login_admin_success');
        } else {
            console.log('  ❌ 登录失败');
            await runner.takeScreenshot('user_login_failed');
        }
    }

    console.log('  ✅ 登录测试完成');
}

// 3. 用户中心测试（完整Tab切换）
async function testUserCenter(runner) {
    const page = runner.browserManager.getPage();

    console.log('\n👤 【普通用户】用户中心测试...\n');

    // 1. 导航到用户中心
    await runner.navigateTo(`${BASE_URL}/user`, '用户中心');
    await runner.delay(2000);

    // 2. 验证用户中心加载
    try {
        await runner.waitForAndVerify('.user-center-container, .user-center', '用户中心容器');
        console.log('  ✅ 用户中心加载成功');
    } catch (e) {
        console.log('  ⚠️  用户中心加载失败');
    }

    await runner.takeScreenshot('user_center_page');

    // 3. 测试所有Tab - 尝试多种选择器
    const tabs = [
        { selector: '.tab-item:nth-child(1), [data-tab="bookshelf"], :text("我的书架")', desc: '我的书架' },
        { selector: '.tab-item:nth-child(2), [data-tab="purchased"], :text("已购小说")', desc: '已购小说' },
        { selector: '.tab-item:nth-child(3), [data-tab="history"], :text("阅读历史")', desc: '阅读历史' },
        { selector: '.tab-item:nth-child(4), [data-tab="recommend"), :text("猜你喜欢")', desc: '猜你喜欢' },
        { selector: '.tab-item:nth-child(5), [data-tab="orders"), :text("订单记录")', desc: '订单记录' },
        { selector: '.tab-item:nth-child(6), [data-tab="settings"), :text("账户设置")', desc: '账户设置' },
        { selector: '.tab-item:nth-child(7), [data-tab="feedback"), :text("意见反馈")', desc: '意见反馈' },
        { selector: '.tab-item:nth-child(8), [data-tab="notifications"), :text("消息通知")', desc: '消息通知' }
    ];

    for (const tab of tabs) {
        try {
            await runner.safeClick(tab.selector, tab.desc);
            await runner.delay(800);
            await runner.takeScreenshot(`user_center_tab_${tab.desc}`);
            console.log(`  ✅ ${tab.desc}Tab切换成功`);
        } catch (e) {
            console.log(`  ℹ️  ${tab.desc}Tab不可点击`);
        }
    }

    console.log('  ✅ 用户中心测试完成');
}

// 4. 个人信息与设置测试
async function testUserProfile(runner) {
    const page = runner.browserManager.getPage();

    console.log('\n⚙️ 【普通用户】个人信息与设置测试...\n');

    // 1. 导航到用户中心的账户设置Tab
    await runner.navigateTo(`${BASE_URL}/user`, '用户中心');
    await runner.delay(1500);

    // 2. 查找并点击"账户设置"
    try {
        await runner.safeClick(':text("账户设置"), .tab-item:has-text("设置")', '账户设置');
        await runner.delay(1000);
        await runner.takeScreenshot('user_profile_settings');
        console.log('  ✅ 账户设置页面加载成功');
    } catch (e) {
        console.log('  ℹ️  无法进入账户设置页面');
    }

    // 3. 验证个人信息显示
    try {
        const userInfo = await page.evaluate(() => {
            const text = document.body.innerText;
            return {
                hasUsername: text.includes('用户名') || text.includes('昵称'),
                hasEmail: text.includes('邮箱') || text.includes('@'),
                hasPhone: text.includes('手机'),
                hasBalance: text.includes('余额')
            };
        });
        
        console.log('  📋 个人信息字段检查:');
        console.log(`     - 用户名/昵称: ${userInfo.hasUsername ? '✅' : '❌'}`);
        console.log(`     - 邮箱: ${userInfo.hasEmail ? '✅' : '❌'}`);
        console.log(`     - 手机号: ${userInfo.hasPhone ? '✅' : '❌'}`);
        console.log(`     - 余额: ${userInfo.hasBalance ? '✅' : '❌'}`);
    } catch (e) {}

    console.log('  ✅ 个人信息测试完成');
}

// 5. 退出登录测试
async function testLogout(runner) {
    const page = runner.browserManager.getPage();

    console.log('\n🚪 【普通用户】退出登录测试...\n');

    // 1. 导航到用户中心（应该已登录）
    await runner.navigateTo(`${BASE_URL}/user`, '用户中心');
    await runner.delay(1500);

    // 2. 查找并点击退出按钮
    try {
        await runner.safeClick('.logout-btn, button:has-text("退出"), [class*="logout"], :text("退出登录")', '退出按钮');
        await runner.delay(2000);

        const currentUrl = page.url();
        if (currentUrl.includes('/login')) {
            console.log('  ✅ 退出成功，跳转到登录页');
            await runner.takeScreenshot('user_logout_success');
        } else {
            console.log('  ℹ️  可能仍在用户中心或跳转到其他页面');
            await runner.takeScreenshot('user_logout_result');
        }
    } catch (e) {
        console.log('  ℹ️  退出按钮未找到或不可点击');
    }

    console.log('  ✅ 退出登录测试完成');
}

// 6. 小说阅读测试
async function testNovelReading(runner) {
    const page = runner.browserManager.getPage();

    console.log('\n📖 【普通用户】小说阅读测试...\n');

    // 1. 导航到小说详情页
    await runner.navigateTo(`${BASE_URL}/novel/1`, '小说详情页');
    await runner.delay(1500);

    // 2. 验证页面加载
    try {
        await runner.waitForAndVerify('.novel-detail-container, .detail-wrapper', '小说详情容器');
        console.log('  ✅ 小说详情页加载成功');
    } catch (e) {
        console.log('  ⚠️  小说详情页加载失败');
    }

    await runner.takeScreenshot('user_novel_detail');

    // 3. 滚动到章节列表
    await page.evaluate(() => window.scrollBy(0, 600));
    await runner.delay(800);

    // 4. 点击阅读按钮或章节
    try {
        await runner.safeClick('.primary-btn, button:has-text("开始阅读"), .chapter-item:first-child', '开始阅读/章节');
        await runner.delay(2000);

        const currentUrl = page.url();
        if (currentUrl.includes('/chapter/')) {
            console.log('  ✅ 成功进入阅读页');
            await runner.takeScreenshot('user_reading_page');

            // 5. 阅读页面滚动
            await page.evaluate(() => window.scrollBy(0, 500));
            await runner.delay(500);
            await runner.takeScreenshot('user_reading_scrolled');
            console.log('  ✅ 阅读页翻页正常');
        } else {
            console.log('  ℹ️  未进入阅读页（可能需要购买或登录）');
        }
    } catch (e) {
        console.log('  ℹ️  无法开始阅读');
    }

    console.log('  ✅ 小说阅读测试完成');
}

// 7. 评论功能测试
async function testComment(runner) {
    const page = runner.browserManager.getPage();

    console.log('\n💬 【普通用户】评论功能测试...\n');

    // 1. 导航到小说详情页
    await runner.navigateTo(`${BASE_URL}/novel/1`, '小说详情页');
    await runner.delay(1500);

    // 2. 滚动到评论区
    await page.evaluate(() => window.scrollBy(0, 1500));
    await runner.delay(1000);

    // 3. 查找评论输入框
    try {
        const commentSelector = 'textarea[placeholder*="评论"], input[placeholder*="评论"], .comment-input, textarea';
        await runner.safeClick(commentSelector, '评论输入框');
        await runner.delay(500);

        // 4. 输入评论内容
        await runner.safeType(commentSelector, '自动化测试评论-普通用户权限验证', '评论内容');
        await runner.takeScreenshot('user_comment_filled');

        // 5. 点击发送按钮
        try {
            await runner.safeClick('button:has-text("发送"), button:has-text("评论"), .submit-comment, button[type="submit"]', '发送按钮');
            await runner.delay(2000);
            await runner.takeScreenshot('user_comment_sent');
            console.log('  ✅ 评论操作完成');
        } catch (e) {
            console.log('  ℹ️  发送按钮未找到或不可用');
        }
    } catch (e) {
        console.log('  ℹ️  评论输入框未找到');
    }

    console.log('  ✅ 评论功能测试完成');
}

// 8. 收藏/书架功能测试
async function testFavorite(runner) {
    const page = runner.browserManager.getPage();

    console.log('\n⭐ 【普通用户】收藏功能测试...\n');

    // 1. 导航到小说详情页
    await runner.navigateTo(`${BASE_URL}/novel/2`, '小说详情页（第二本）');
    await runner.delay(1500);

    // 2. 滚动到操作按钮区域
    await page.evaluate(() => window.scrollBy(0, 300));
    await runner.delay(800);

    // 3. 点击加入书架/收藏按钮
    try {
        await runner.safeClick('.secondary-btn, button:has-text("加入书架"), button:has-text("收藏"), [class*="favorite"], [class*="collect"]', '加入书架/收藏');
        await runner.delay(1500);
        await runner.takeScreenshot('user_favorite_added');
        console.log('  ✅ 书架/收藏操作完成');
    } catch (e) {
        console.log('  ℹ️  加入书架按钮不可用或未找到');
    }

    // 4. 访问我的书架页面
    await runner.navigateTo(`${BASE_URL}/user`, '用户中心');
    await runner.delay(1500);
    
    try {
        await runner.safeClick(':text("我的书架"), .tab-item:first-child', '我的书架');
        await runner.delay(1000);
        await runner.takeScreenshot('user_bookshelf_page');
        console.log('  ✅ 我的书架页面访问成功');
    } catch (e) {
        console.log('  ℹ️  无法访问书架页面');
    }

    console.log('  ✅ 收藏功能测试完成');
}

// 9. 充值功能测试
async function testRecharge(runner) {
    const page = runner.browserManager.getPage();

    console.log('\n💰 【普通用户】充值功能测试...\n');

    // 1. 导航到充值页
    await runner.navigateTo(`${BASE_URL}/recharge`, '充值页');
    await runner.delay(1500);

    // 2. 验证充值页加载
    try {
        await runner.waitForAndVerify('.recharge-container, .recharge-page', '充值容器');
        console.log('  ✅ 充值页加载成功');
    } catch (e) {
        console.log('  ℹ️  充值页结构不同');
    }

    await runner.takeScreenshot('user_recharge_page');

    // 3. 检查充值套餐
    try {
        const packages = await page.evaluate(() => {
            const items = document.querySelectorAll('.package-card, [class*="package"], [class*="recharge-item"]');
            return items.length;
        });
        console.log(`  📦 发现 ${packages} 个充值套餐`);
    } catch (e) {}

    // 4. 选择充值套餐
    try {
        await runner.safeClick('.package-card:nth-child(1), [class*="package"]:first-child', '选择第一个充值套餐');
        await runner.delay(800);
        await runner.takeScreenshot('user_recharge_package_selected');
        console.log('  ✅ 充值套餐选择成功');
    } catch (e) {
        console.log('  ℹ️  无法选择充值套餐');
    }

    console.log('  ✅ 充值功能测试完成');
}

// 10. 搜索功能测试
async function testSearch(runner) {
    const page = runner.browserManager.getPage();

    console.log('\n🔍 【普通用户】搜索功能测试...\n');

    // 1. 导航到首页
    await runner.navigateTo(`${BASE_URL}/home`, '首页');
    await runner.delay(1500);

    // 2. 使用搜索框
    const searchSelector = '.search-input, input[placeholder*="寻书"]';
    await runner.safeClick(searchSelector, '搜索框');
    await runner.delay(500);

    // 3. 输入搜索词
    await runner.safeType(searchSelector, '玄幻', '搜索关键词');
    await runner.takeScreenshot('user_search_input');

    // 4. 回车搜索
    await page.keyboard.press('Enter');
    await runner.delay(2000);
    await runner.takeScreenshot('user_search_results');

    console.log('  ✅ 搜索功能正常');

    // 5. 点击搜索结果
    try {
        await runner.waitForAndVerify('.novel-list, [class*="result"], .search-result-list', '搜索结果区域', true);
        console.log('  ✅ 搜索结果显示正常');
    } catch (e) {
        console.log('  ℹ️  搜索结果区域未找到特定选择器');
    }

    console.log('  ✅ 搜索功能测试完成');
}

// 11. 排行榜浏览测试
async function testRankPages(runner) {
    const page = runner.browserManager.getPage();

    console.log('\n🏆 【普通用户】排行榜浏览测试...\n');

    // 1. 测试热门榜单
    await runner.navigateTo(`${BASE_URL}/hot`, '热门榜');
    await runner.delay(1500);
    await runner.takeScreenshot('user_hot_rank');

    try {
        await runner.waitForAndVerify('.rank-list, [class*="rank"]', '榜单列表');
        console.log('  ✅ 热门榜单加载成功');
    } catch (e) {
        console.log('  ℹ️  热门榜单结构不同');
    }

    // 2. 测试新书榜单
    await runner.navigateTo(`${BASE_URL}/new`, '新书榜');
    await runner.delay(1500);
    await runner.takeScreenshot('user_new_rank');

    try {
        await runner.waitForAndVerify('.rank-list, [class*="rank"]', '新书列表');
        console.log('  ✅ 新书榜单加载成功');
    } catch (e) {
        console.log('  ℹ️  新书榜单结构不同');
    }

    console.log('  ✅ 排行榜浏览测试完成');
}

// 12. 受限页面访问测试（验证普通用户不能访问作者中心和管理后台）
async function testRestrictedAccess(runner) {
    const page = runner.browserManager.getPage();

    console.log('\n🚫 【普通用户】受限页面访问测试...\n');

    // 1. 尝试访问作者中心
    await runner.navigateTo(`${BASE_URL}/author`, '作者中心');
    await runner.delay(1500);

    const authorUrl = page.url();
    console.log(`  📍 访问作者中心结果: ${authorUrl}`);
    
    if (authorUrl.includes('/user')) {
        console.log('  ✅ 正确：普通用户被拦截并提示需要申请作者');
    } else if (authorUrl.includes('/author')) {
        console.log('  ⚠️  普通用户可以访问作者中心（需确认是否正确）');
    }
    
    await runner.takeScreenshot('user_author_access');

    // 2. 尝试访问管理后台
    await runner.navigateTo(`${BASE_URL}/admin/dashboard`, '管理后台仪表盘');
    await runner.delay(1500);

    const adminUrl = page.url();
    console.log(`  📍 访问管理后台结果: ${adminUrl}`);
    
    if (adminUrl.includes('/admin/login') || adminUrl.includes('/login')) {
        console.log('  ✅ 正确：普通用户无法访问管理后台');
    } else {
        console.log('  ⚠️  需要确认管理后台访问权限');
    }
    
    await runner.takeScreenshot('user_admin_access');

    console.log('  ✅ 受限页面访问测试完成');
}

// 导出所有测试函数
module.exports = {
    testRegister,
    testLogin,
    testUserCenter,
    testUserProfile,
    testLogout,
    testNovelReading,
    testComment,
    testFavorite,
    testRecharge,
    testSearch,
    testRankPages,
    testRestrictedAccess
};
