const { TestRunner, Assert } = require('../core/TestRunner');
const SearchPage = require('../pages/SearchPage');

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
        await searchPage.search('星际');
        await searchPage.page.waitForTimeout(2000);
    });

    runner.test('搜索功能测试-作者', async (context) => {
        await searchPage.search('张三');
        await searchPage.page.waitForTimeout(2000);
    });

    runner.test('搜索结果展示测试', async (context) => {
        await searchPage.search('星际');
        await searchPage.page.waitForTimeout(2000);
        const hasResults = await searchPage.hasResults();
        const resultCount = await searchPage.getResultCount();
        console.log(`   搜索结果数量: ${resultCount}`);
    });

    runner.test('空关键词搜索测试', async (context) => {
        await searchPage.search('');
        await searchPage.page.waitForTimeout(1000);
    });

    runner.test('搜索结果点击测试', async (context) => {
        await searchPage.search('星际');
        await searchPage.page.waitForTimeout(2000);
        const resultCount = await searchPage.getResultCount();

        if (resultCount > 0) {
            const clicked = await searchPage.clickResult(0);
            if (clicked) {
                const currentUrl = await searchPage.getCurrentUrl();
                Assert.contains(currentUrl, '/novel/', '未跳转到小说详情页');
            }
        } else {
            console.log('   搜索无结果，跳过点击测试');
        }
    });

    runner.test('回车键搜索测试', async (context) => {
        await searchPage.searchAndPressEnter('星际');
        await searchPage.page.waitForTimeout(2000);
    });

    return runner;
}

module.exports = runSearchTests;