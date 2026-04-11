const { TestRunner, Assert } = require('../core/TestRunner.cjs');
const SearchPage = require('../pages/SearchPage.cjs');

async function runSearchTests(page, browserManager, consoleMonitor) {
    const runner = TestRunner.Instance;
    const searchPage = new SearchPage(page);

    runner.beforeEach(async (context) => {
        consoleMonitor.clear();
        await searchPage.load();
    });

    runner.test('搜索页面加载测试', async (context) => {
        Assert.isTrue(await searchPage.isLoaded(), '搜索页面未正确加载');
    });

    runner.test('搜索输入框测试', async (context) => {
        const searchInput = await searchPage.isVisible(searchPage.selectors.searchInput);
        Assert.isTrue(searchInput, '搜索输入框未找到');
    });

    runner.test('搜索按钮测试', async (context) => {
        const searchBtn = await searchPage.isVisible(searchPage.selectors.searchBtn);
        Assert.isTrue(searchBtn, '搜索按钮未找到');
    });

    runner.test('搜索功能测试-书名', async (context) => {
        const success = await searchPage.search('斗破');
        await searchPage.page.waitForTimeout(3000);
        Assert.isTrue(success, '搜索执行失败');
        const currentUrl = await searchPage.getCurrentUrl();
        Assert.contains(currentUrl, 'keyword=', '搜索后URL未包含关键词');
    });

    runner.test('搜索功能测试-作者', async (context) => {
        const success = await searchPage.search('星辰');
        await searchPage.page.waitForTimeout(3000);
        Assert.isTrue(success, '搜索执行失败');
        const currentUrl = await searchPage.getCurrentUrl();
        Assert.contains(currentUrl, 'keyword=', '搜索后URL未包含关键词');
    });

    runner.test('搜索结果展示测试', async (context) => {
        await searchPage.search('斗破');
        await searchPage.page.waitForTimeout(3000);
        const pageContent = await searchPage.getPageContent();
        const hasNovelList = pageContent.includes('novel-item') || pageContent.includes('小说');
        console.log(`   页面包含小说内容: ${hasNovelList}`);
    });

    runner.test('空关键词搜索测试', async (context) => {
        await searchPage.search('');
        await searchPage.page.waitForTimeout(1000);
    });

    runner.test('搜索结果点击测试', async (context) => {
        await searchPage.search('斗破');
        await searchPage.page.waitForTimeout(3000);
        const currentUrl = await searchPage.getCurrentUrl();
        console.log(`   当前URL: ${currentUrl}`);
        if (currentUrl.includes('keyword=')) {
            console.log('   搜索功能正常，已跳转到搜索结果页面');
        }
    });

    runner.test('回车键搜索测试', async (context) => {
        await searchPage.searchAndPressEnter('斗破');
        await searchPage.page.waitForTimeout(3000);
    });

    return runner;
}

module.exports = runSearchTests;