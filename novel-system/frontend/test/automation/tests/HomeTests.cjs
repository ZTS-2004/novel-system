const { TestRunner, Assert } = require('../core/TestRunner.cjs');
const HomePage = require('../pages/HomePage.cjs');

async function runHomeTests(page, browserManager, consoleMonitor) {
    const runner = TestRunner.Instance;
    const homePage = new HomePage(page);

    runner.beforeEach(async (context) => {
        consoleMonitor.clear();
        context.screenshotDir = browserManager.screenshotsDir;
    });

    runner.test('首页加载测试', async (context) => {
        await homePage.load();
        Assert.isTrue(await homePage.isLoaded(), '首页未正确加载');
        const title = await homePage.page.title();
        Assert.isNotNull(title, '页面标题为空');
    });

    runner.test('首页导航栏测试', async (context) => {
        await homePage.load();
        const navHome = await homePage.isVisible(homePage.selectors.navHome);
        Assert.isTrue(navHome, '导航栏首页链接未显示');
    });

    runner.test('热门小说模块测试', async (context) => {
        await homePage.load();
        const hotNovels = await homePage.getHotNovels();
        Assert.isTrue(hotNovels > 0, '热门小说模块为空或未找到');
    });

    runner.test('最新小说模块测试', async (context) => {
        await homePage.load();
        const newNovels = await homePage.getNewNovels();
        Assert.isTrue(newNovels > 0, '最新小说模块为空或未找到');
    });

    runner.test('小说列表展示测试', async (context) => {
        await homePage.load();
        const count = await homePage.getNovelCount();
        Assert.isTrue(count > 0, '小说列表为空');
    });

    runner.test('小说卡片点击测试', async (context) => {
        await homePage.load();
        const clicked = await homePage.clickNovel(0);
        Assert.isTrue(clicked, '无法点击小说卡片');
        const currentUrl = await homePage.getCurrentUrl();
        Assert.contains(currentUrl, '/novel/', '未跳转到小说详情页');
    });

    runner.test('导航到热门榜', async (context) => {
        await homePage.load();
        await homePage.navigateToHot();
        const currentUrl = await homePage.getCurrentUrl();
        Assert.contains(currentUrl, '/hot', '未跳转到热门榜页面');
    });

    runner.test('导航到最新榜', async (context) => {
        await homePage.load();
        await homePage.navigateToNew();
        const currentUrl = await homePage.getCurrentUrl();
        Assert.contains(currentUrl, '/new', '未跳转到最新榜页面');
    });

    runner.test('导航到搜索页', async (context) => {
        await homePage.load();
        await homePage.navigateToSearch();
        const currentUrl = await homePage.getCurrentUrl();
        Assert.contains(currentUrl, '/search', '未跳转到搜索页面');
    });

    runner.test('导航到登录页', async (context) => {
        await homePage.load();
        await homePage.navigateToLogin();
        const currentUrl = await homePage.getCurrentUrl();
        Assert.contains(currentUrl, '/login', '未跳转到登录页面');
    });

    runner.test('通知铃铛显示测试', async (context) => {
        await homePage.load();
        const hasNotification = await homePage.isVisible(homePage.selectors.notificationBell);
        console.log(`   通知铃铛可见: ${hasNotification}`);
    });

    return runner;
}

module.exports = runHomeTests;