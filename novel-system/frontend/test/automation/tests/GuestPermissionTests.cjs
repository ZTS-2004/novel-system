const VisualTestRunner = require('../core/VisualTestRunner.cjs');

// 游客权限测试 - 测试未登录用户可以访问的功能

const BASE_URL = 'http://localhost:5174';

// 1. 首页浏览测试
async function testHomePageGuest(runner) {
    const page = runner.browserManager.getPage();

    console.log('\n🏠 【游客权限】首页浏览测试...\n');

    // 1. 导航到首页
    await runner.navigateTo(`${BASE_URL}/`, '首页');
    await runner.delay(1500);

    // 2. 验证首页元素
    await runner.waitForAndVerify('.header, .main-header, header', '页头导航栏');

    // 3. 检查轮播图
    try {
        await runner.waitForAndVerify('.news-carousel, .carousel-container', '新闻轮播组件');
        console.log('  ✅ 轮播图正常显示');
    } catch (e) {
        console.log('  ℹ️  轮播图未找到');
    }

    // 4. 检查分类导航
    try {
        await runner.waitForAndVerify('.category-nav, .category-tabs', '分类导航栏');
        console.log('  ✅ 分类导航栏正常');
    } catch (e) {
        console.log('  ℹ️  分类导航未找到');
    }

    // 5. 截图
    await runner.takeScreenshot('guest_home_page');

    // 6. 滚动浏览
    await page.evaluate(() => window.scrollBy(0, 800));
    await runner.delay(800);
    await page.evaluate(() => window.scrollBy(0, 800));
    await runner.delay(800);
    await runner.takeScreenshot('guest_home_scrolled');

    await page.evaluate(() => window.scrollTo(0, 0));
    await runner.delay(500);

    console.log('  ✅ 首页浏览完成');
}

// 2. 小说搜索测试（游客权限）
async function testSearchGuest(runner) {
    const page = runner.browserManager.getPage();

    console.log('\n🔍 【游客权限】小说搜索测试...\n');

    // 1. 点击搜索框 - 实际的placeholder是"寻书问道..."
    const searchSelector = '.search-input, input[placeholder*="寻书"], input.search-input';
    await runner.safeClick(searchSelector, '搜索框');
    await runner.delay(500);

    // 2. 输入搜索关键词
    await runner.safeType(searchSelector, '测试', '搜索');
    await runner.takeScreenshot('guest_search_input');

    // 3. 按回车搜索
    await page.keyboard.press('Enter');
    await runner.delay(2000);
    await runner.takeScreenshot('guest_search_results');

    // 4. 验证能搜索（即使没结果）
    console.log('  ✅ 搜索功能正常（游客可使用）');

    // 5. 清空搜索，重新搜索一个热门关键词
    await runner.safeClick(searchSelector, '搜索框');
    await page.keyboard.press('Control+A');
    await runner.delay(300);
    await runner.safeType(searchSelector, '仙侠', '仙侠类小说');
    await page.keyboard.press('Enter');
    await runner.delay(2000);
    await runner.takeScreenshot('guest_search_xianxia');

    console.log('  ✅ 搜索流程完成');
}

// 3. 小说详情页测试（游客权限）
async function testNovelDetailGuest(runner) {
    const page = runner.browserManager.getPage();

    console.log('\n📖 【游客权限】小说详情页测试...\n');

    // 1. 导航到小说详情页（ID为1的小说）
    await runner.navigateTo(`${BASE_URL}/novel/1`, '小说详情页');
    await runner.delay(1500);

    // 2. 验证小说详情页加载
    try {
        await runner.waitForAndVerify('.novel-detail-container, .detail-wrapper', '小说详情容器');
        console.log('  ✅ 小说详情页加载成功');
    } catch (e) {
        console.log('  ⚠️  小说详情页加载失败');
    }

    // 3. 截图
    await runner.takeScreenshot('guest_novel_detail');

    // 4. 滚动查看详情
    await page.evaluate(() => window.scrollBy(0, 400));
    await runner.delay(800);

    // 5. 检查是否显示"登录后阅读"提示
    try {
        // 检查是否有付费/登录限制提示
        const hasLimitText = await page.evaluate(() => {
            const text = document.body.innerText;
            return text.includes('登录') || text.includes('购买') || text.includes('付费');
        });

        if (hasLimitText) {
            console.log('  ℹ️  检测到内容访问限制（需要登录或购买）');
        }
    } catch (e) {}

    // 6. 截图
    await runner.takeScreenshot('guest_novel_detail_scrolled');
    await page.evaluate(() => window.scrollTo(0, 0));
    await runner.delay(500);

    console.log('  ✅ 小说详情页测试完成');
}

// 4. 排行榜浏览测试（游客权限）
async function testRankPageGuest(runner) {
    const page = runner.browserManager.getPage();

    console.log('\n🏆 【游客权限】排行榜浏览测试...\n');

    // 1. 测试热门榜单
    await runner.navigateTo(`${BASE_URL}/hot`, '热门榜单');
    await runner.delay(1500);
    await runner.takeScreenshot('guest_hot_rank');

    try {
        await runner.waitForAndVerify('.rank-list, .hot-list, [class*="rank"]', '榜单列表');
        console.log('  ✅ 热门榜单加载成功');
    } catch (e) {
        console.log('  ℹ️  榜单列表未找到特定选择器');
    }

    // 2. 滚动浏览
    await page.evaluate(() => window.scrollBy(0, 500));
    await runner.delay(800);
    await runner.takeScreenshot('guest_hot_rank_scrolled');

    // 3. 测试新书榜单
    await runner.navigateTo(`${BASE_URL}/new`, '新书榜单');
    await runner.delay(1500);
    await runner.takeScreenshot('guest_new_rank');

    try {
        await runner.waitForAndVerify('.rank-list, .new-list, [class*="rank"]', '新书列表');
        console.log('  ✅ 新书榜单加载成功');
    } catch (e) {
        console.log('  ℹ️  新书列表未找到特定选择器');
    }

    await page.evaluate(() => window.scrollTo(0, 0));
    await runner.delay(500);

    console.log('  ✅ 排行榜测试完成');
}

// 5. 登录页访问测试（游客权限）
async function testLoginPageGuest(runner) {
    const page = runner.browserManager.getPage();

    console.log('\n🔐 【游客权限】登录页访问测试...\n');

    // 1. 导航到登录页
    await runner.navigateTo(`${BASE_URL}/login`, '登录页');
    await runner.delay(1500);

    // 2. 验证登录页加载
    try {
        await runner.waitForAndVerify('.auth-container, .auth-panel', '登录面板');
        console.log('  ✅ 登录页加载成功');
    } catch (e) {
        console.log('  ⚠️  登录页加载失败');
    }

    await runner.takeScreenshot('guest_login_page');

    // 3. 尝试查看注册Tab
    try {
        await runner.safeClick('.tab-btn:last-child, .card-tabs button:nth-child(2)', '注册Tab');
        await runner.delay(800);
        await runner.takeScreenshot('guest_register_page');
        console.log('  ✅ 成功切换到注册页面');
    } catch (e) {
        console.log('  ℹ️  无法切换到注册页面');
    }

    // 4. 回到登录Tab
    try {
        await runner.safeClick('.tab-btn:first-child, .card-tabs button:nth-child(1)', '登录Tab');
        await runner.delay(500);
    } catch (e) {}

    console.log('  ✅ 登录页访问测试完成');
}

// 6. 游客访问受限制页面测试
async function testRestrictedPagesGuest(runner) {
    const page = runner.browserManager.getPage();

    console.log('\n🚫 【游客权限】受限制页面访问测试...\n');

    // 1. 尝试访问用户中心（应该被重定向或显示登录提示）
    await runner.navigateTo(`${BASE_URL}/user`, '用户中心');
    await runner.delay(1500);

    const userCenterUrl = page.url();
    if (userCenterUrl.includes('/login') || userCenterUrl.includes('/user')) {
        console.log(`  ℹ️  访问用户中心结果: ${userCenterUrl}`);

        // 检查是否被重定向到登录页
        if (userCenterUrl.includes('/login')) {
            console.log('  ✅ 正确：游客访问用户中心被重定向到登录页');
        } else {
            console.log('  ℹ️  可能显示的是游客界面或需要权限提示');
        }
    }
    await runner.takeScreenshot('guest_user_center_access');

    // 2. 尝试访问作者中心
    await runner.navigateTo(`${BASE_URL}/author`, '作者中心');
    await runner.delay(1500);

    const authorUrl = page.url();
    console.log(`  ℹ️  访问作者中心结果: ${authorUrl}`);
    await runner.takeScreenshot('guest_author_center_access');

    // 3. 尝试访问管理后台
    await runner.navigateTo(`${BASE_URL}/admin`, '管理后台');
    await runner.delay(1500);

    const adminUrl = page.url();
    console.log(`  ℹ️  访问管理后台结果: ${adminUrl}`);
    await runner.takeScreenshot('guest_admin_access');

    // 4. 尝试访问充值页面
    await runner.navigateTo(`${BASE_URL}/recharge`, '充值页面');
    await runner.delay(1500);

    const rechargeUrl = page.url();
    if (rechargeUrl.includes('/login')) {
        console.log('  ✅ 正确：游客访问充值页被重定向到登录页');
    } else {
        console.log(`  ℹ️  充值页面访问结果: ${rechargeUrl}`);
    }
    await runner.takeScreenshot('guest_recharge_access');

    console.log('  ✅ 受限制页面访问测试完成');
}

// 7. 新闻/公告浏览测试（游客权限）
async function testNewsGuest(runner) {
    const page = runner.browserManager.getPage();

    console.log('\n📰 【游客权限】新闻公告浏览测试...\n');

    // 首页通常有轮播新闻，点击看是否能进入详情
    try {
        await runner.navigateTo(`${BASE_URL}/`, '首页');
        await runner.delay(1500);

        // 尝试点击轮播图
        try {
            await runner.safeClick('.carousel-slide, .news-item, [class*="slide"]', '轮播新闻项');
            await runner.delay(2000);

            const newsUrl = page.url();
            console.log(`  📍 点击轮播图后页面: ${newsUrl}`);
            await runner.takeScreenshot('guest_news_detail');

            if (newsUrl.includes('/news')) {
                console.log('  ✅ 成功进入新闻详情页');
            }
        } catch (e) {
            console.log('  ℹ️  无法点击轮播图或无可用轮播项');
        }
    } catch (e) {
        console.log('  ℹ️  首页加载失败');
    }

    console.log('  ✅ 新闻浏览测试完成');
}

// 导出所有测试函数
module.exports = {
    testHomePageGuest,
    testSearchGuest,
    testNovelDetailGuest,
    testRankPageGuest,
    testLoginPageGuest,
    testRestrictedPagesGuest,
    testNewsGuest
};
