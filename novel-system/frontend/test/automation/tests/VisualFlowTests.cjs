const VisualTestRunner = require('../core/VisualTestRunner.cjs');

// 登录功能测试
async function testLoginFlow(runner) {
    const page = runner.browserManager.getPage();

    console.log('\n🔐 开始登录流程测试...\n');

    // 1. 导航到登录页
    await runner.navigateTo('http://localhost:5173/login', '登录页面');

    // 2. 验证页面加载
    await runner.waitForAndVerify('.auth-container, .auth-panel', '登录面板容器');

    // 3. 输入用户名 - 使用实际的选择器
    await runner.safeType('input[placeholder="请输入用户名"]',
                          'admin', '用户名输入框');

    // 4. 输入密码
    await runner.safeType('input[placeholder="请输入密码"]',
                          'admin123', '密码输入框');

    // 5. 截图 - 填写完成
    await runner.takeScreenshot('login_form_filled');

    // 6. 点击登录按钮 - 实际的登录按钮（.submit-btn）
    await runner.safeClick('.submit-btn', '登录按钮');

    // 7. 等待跳转
    await runner.delay(2500);

    // 8. 验证是否登录成功（检查URL变化）
    const currentUrl = page.url();
    if (!currentUrl.includes('/login')) {
        console.log('  ✅ 登录成功，已跳转到: ' + currentUrl);
        await runner.takeScreenshot('login_success');
    } else {
        console.log('  ⚠️  仍在登录页面，可能登录失败');
        await runner.takeScreenshot('login_stay_on_page');
    }
}

// 首页功能测试
async function testHomePageFlow(runner) {
    const page = runner.browserManager.getPage();

    console.log('\n🏠 开始首页功能测试...\n');

    // 1. 导航到首页
    await runner.navigateTo('http://localhost:5173/', '首页');

    // 2. 等待页面加载
    await runner.delay(1500);

    // 3. 验证导航栏存在
    await runner.waitForAndVerify('.header, .main-header, header', '页头导航栏');

    // 4. 查找并验证轮播图组件
    try {
        await runner.waitForAndVerify('.news-carousel, .carousel-container', '新闻轮播组件');

        // 尝试点击轮播图的下一张按钮
        await runner.safeClick('.carousel-btn.next, .carousel-btn.prev', '轮播图切换按钮');
        await runner.delay(1500);

        console.log('  ✅ 轮播图交互正常');
    } catch (e) {
        console.log('  ℹ️  轮播图组件未找到或无可点击项');
    }

    // 5. 查找分类导航
    try {
        await runner.waitForAndVerify('.category-nav, .category-tabs', '分类导航栏');
        console.log('  ✅ 分类导航栏正常');
    } catch (e) {
        console.log('  ℹ️  分类导航未找到');
    }

    // 6. 截图 - 首页完整视图
    await runner.takeScreenshot('home_page_full');

    // 7. 滚动页面查看更多内容
    await page.evaluate(() => window.scrollBy(0, 600));
    await runner.delay(1000);

    // 8. 继续滚动
    await page.evaluate(() => window.scrollBy(0, 600));
    await runner.delay(1000);

    // 9. 截图 - 滚动后
    await runner.takeScreenshot('home_page_scrolled');

    // 10. 回到顶部
    await page.evaluate(() => window.scrollTo(0, 0));
    await runner.delay(500);
}

// 搜索功能测试
async function testSearchFlow(runner) {
    const page = runner.browserManager.getPage();

    console.log('\n🔍 开始搜索功能测试...\n');

    // 1. 查找搜索框 - 使用Header中的搜索框
    const searchInputSelector = 'input[placeholder*="搜索"], .search-input, header input[type="text"]';

    // 2. 点击搜索框
    await runner.safeClick(searchInputSelector, '搜索输入框');
    await runner.delay(500);

    // 3. 输入搜索关键词
    await runner.safeType(searchInputSelector, '测试', '搜索关键词');

    // 4. 截图 - 输入后
    await runner.takeScreenshot('search_input_filled');

    // 5. 按回车键搜索
    console.log('  🖱️  使用回车键搜索');
    await page.keyboard.press('Enter');
    await runner.delay(2000);

    // 6. 截图 - 搜索结果
    await runner.takeScreenshot('search_results');

    // 7. 验证搜索结果是否存在
    try {
        await runner.waitForAndVerify('.novel-item, [class*="novel"], .book-item', '搜索结果项', true);
        console.log('  ✅ 搜索结果显示正常');

        // 8. 尝试点击第一个搜索结果
        try {
            await runner.safeClick('.novel-item a, [class*="novel"] a, .book-item a', '第一个搜索结果');
            await runner.delay(1500);

            // 9. 截图 - 小说详情页
            await runner.takeScreenshot('novel_detail_from_search');
        } catch (e) {
            console.log('  ℹ️  无法点击搜索结果中的链接');
        }
    } catch (e) {
        console.log('  ℹ️  未找到明确的搜索结果列表（可能搜索为空或结构不同）');
    }
}

// 小说详情页测试
async function testNovelDetailFlow(runner) {
    const page = runner.browserManager.getPage();

    console.log('\n📖 开始小说详情页测试...\n');

    // 如果当前不在详情页，尝试导航到一个详情页
    let currentUrl = page.url();
    if (!currentUrl.includes('/novel/') && !currentUrl.includes('/detail/')) {
        console.log('  📍 当前不在小说详情页，尝试导航...');
        // 尝试导航到ID为1的小说详情页
        await runner.navigateTo('http://localhost:5173/novel/1', '小说详情页');
        await runner.delay(1500);
    }

    currentUrl = page.url();
    console.log(`  📍 当前页面: ${currentUrl}`);

    // 1. 验证详情页基本元素
    try {
        await runner.waitForAndVerify('.novel-detail-container, .detail-wrapper', '小说详情容器', true);
        console.log('  ✅ 详情页容器正常');
    } catch (e) {
        console.log('  ⚠️  详情页容器未找到');
    }

    // 2. 截图 - 详情页顶部
    await runner.takeScreenshot('novel_detail_top');

    // 3. 滚动查看更多信息
    await page.evaluate(() => window.scrollBy(0, 500));
    await runner.delay(800);

    // 4. 查找并点击章节列表
    try {
        await runner.waitForAndVerify('.chapter-list, .chapter-section', '章节列表区域', true);

        // 截图 - 章节列表
        await runner.takeScreenshot('chapter_list_visible');

        // 5. 点击第一章（实际是点击整个chapter-item）
        try {
            await runner.safeClick('.chapter-item:first-child, .chapter-grid .chapter-item:first-child', '第一章');
            await runner.delay(2000);

            // 6. 截图 - 章节阅读页
            await runner.takeScreenshot('chapter_reading_page');

            // 7. 如果成功进入阅读页，等待一下
            const newUrl = page.url();
            if (newUrl.includes('/chapter/')) {
                console.log('  ✅ 成功进入章节阅读页');
            }
        } catch (e) {
            console.log('  ℹ️  无法点击章节（可能需要登录或付费）');
        }
    } catch (e) {
        console.log('  ℹ️  未找到章节列表');
    }

    // 回到详情页顶部测试收藏功能
    await page.evaluate(() => window.scrollTo(0, 0));
    await runner.delay(500);

    // 8. 测试收藏功能（如果已登录）
    try {
        // Element Plus按钮需要使用文本匹配或其他选择器
        await runner.safeClick('.action-buttons .el-button:nth-child(2)', '加入书架按钮（第二个按钮）');
        await runner.delay(1500);

        // 9. 截图 - 收藏后状态
        await runner.takeScreenshot('after_collect');
        console.log('  ✅ 书架操作完成');
    } catch (e) {
        console.log('  ℹ️  未找到书架按钮或未登录');
    }
}

// 用户中心测试
async function testUserCenterFlow(runner) {
    const page = runner.browserManager.getPage();

    console.log('\n👤 开始用户中心测试...\n');

    // 1. 导航到用户中心
    try {
        // 尝试直接导航到用户中心
        await runner.navigateTo('http://localhost:5173/user', '用户中心页面');
        await runner.delay(1500);
    } catch (e) {
        console.log('  ⚠️  无法导航到用户中心');
    }

    // 2. 验证用户中心页面
    try {
        await runner.waitForAndVerify('.user-center-container', '用户中心容器', true);
        console.log('  ✅ 用户中心页面正常');
    } catch (e) {
        console.log('  ⚠️  用户中心容器未找到');
    }

    // 3. 截图 - 用户中心
    await runner.takeScreenshot('user_center_page');

    // 4. 查找并点击统计卡片（使用正确的选择器）
    const tabItems = [
        { selector: '.stats-section .stat-card:nth-child(1)', desc: '我的书架' },
        { selector: '.stats-section .stat-card:nth-child(2)', desc: '已购小说' },
        { selector: '.stats-section .stat-card:nth-child(3)', desc: '阅读天数' }
    ];

    let clickedAtLeastOne = false;
    for (const item of tabItems) {
        try {
            await runner.safeClick(item.selector, item.desc);
            await runner.delay(800);
            await runner.takeScreenshot(`user_center_${item.desc}`);
            clickedAtLeastOne = true;
        } catch (e) {
            console.log(`  ℹ️  ${item.desc} 标签页不可点击`);
        }
    }

    if (!clickedAtLeastOne) {
        console.log('  ℹ️  统计卡片区域可能结构不同或不可交互');
    }

    // 5. 尝试点击Tab菜单项（使用content-section中的tab-item）
    try {
        await runner.safeClick('.content-section .tab-item:nth-child(1)', '我的书架Tab');
        await runner.delay(800);
        await runner.takeScreenshot('tab_favorites');
    } catch (e) {
        console.log('  ℹ️  Tab菜单不可点击');
    }

    // 6. 尝试点击充值按钮
    try {
        await runner.safeClick('.recharge-btn', '充值按钮');
        await runner.delay(1000);
        await runner.takeScreenshot('recharge_dialog');
        // 关闭弹窗
        await page.keyboard.press('Escape');
        await runner.delay(500);
    } catch (e) {
        console.log('  ℹ️  充值按钮未找到或不可点击');
    }
}

// 导出所有测试函数
module.exports = {
    testLoginFlow,
    testHomePageFlow,
    testSearchFlow,
    testNovelDetailFlow,
    testUserCenterFlow
};
