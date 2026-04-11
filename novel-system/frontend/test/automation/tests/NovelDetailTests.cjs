const { TestRunner, Assert } = require('../core/TestRunner.cjs');
const NovelDetailPage = require('../pages/NovelDetailPage.cjs');

async function runNovelDetailTests(page, browserManager, consoleMonitor) {
    const runner = TestRunner.Instance;
    const novelId = 15;
    const novelPage = new NovelDetailPage(page);

    runner.beforeEach(async (context) => {
        consoleMonitor.clear();
        await novelPage.load(novelId);
        context.novelId = novelId;
    });

    runner.test('小说详情页加载测试', async (context) => {
        Assert.isTrue(await novelPage.isLoaded(), '小说详情页未正确加载');
    });

    runner.test('小说标题显示测试', async (context) => {
        const title = await novelPage.getText(novelPage.selectors.novelTitle);
        Assert.isNotNull(title, '小说标题为空');
    });

    runner.test('作者信息显示测试', async (context) => {
        const author = await novelPage.getText(novelPage.selectors.authorName);
        Assert.isNotNull(author, '作者信息为空');
    });

    runner.test('小说分类显示测试', async (context) => {
        const category = await novelPage.getText(novelPage.selectors.category);
        Assert.isNotNull(category, '小说分类为空');
    });

    runner.test('小说简介显示测试', async (context) => {
        const description = await novelPage.getText(novelPage.selectors.description);
        Assert.isNotNull(description, '小说简介为空');
    });

    runner.test('章节目录加载测试', async (context) => {
        const chapterCount = await novelPage.getChapterCount();
        Assert.isTrue(chapterCount > 0, '章节目录为空');
    });

    runner.test('章节点击测试', async (context) => {
        const clicked = await novelPage.clickChapter(0);
        Assert.isTrue(clicked, '无法点击章节');
    });

    runner.test('阅读按钮功能测试', async (context) => {
        await novelPage.load(novelId);
        const readBtnVisible = await novelPage.isVisible(novelPage.selectors.readBtn);
        if (readBtnVisible) {
            await novelPage.clickReadButton();
            await novelPage.page.waitForTimeout(1000);
        }
    });

    runner.test('收藏按钮测试', async (context) => {
        await novelPage.load(novelId);
        const favoriteBtn = await novelPage.page.$(novelPage.selectors.favoriteBtn);
        if (favoriteBtn) {
            await favoriteBtn.click();
            await novelPage.page.waitForTimeout(1000);
        }
    });

    runner.test('目录滚动测试', async (context) => {
        await novelPage.load(novelId);
        await novelPage.scrollToChapterList();
        await novelPage.page.waitForTimeout(500);
    });

    runner.test('小说信息完整性测试', async (context) => {
        const info = await novelPage.getNovelInfo();
        Assert.isNotNull(info.title, '小说标题为空');
        Assert.isNotNull(info.author, '作者名为空');
    });

    return runner;
}

module.exports = runNovelDetailTests;