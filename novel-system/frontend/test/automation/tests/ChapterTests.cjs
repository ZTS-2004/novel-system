const { TestRunner, Assert } = require('../core/TestRunner.cjs');
const ChapterPage = require('../pages/ChapterPage.cjs');

async function runChapterTests(page, browserManager, consoleMonitor) {
    const runner = TestRunner.Instance;
    const novelId = 15;
    const chapterId = 593;
    const chapterPage = new ChapterPage(page);

    runner.beforeEach(async (context) => {
        consoleMonitor.clear();
        await chapterPage.load(novelId, chapterId);
        context.novelId = novelId;
        context.chapterId = chapterId;
    });

    runner.test('章节页加载测试', async (context) => {
        Assert.isTrue(await chapterPage.isLoaded(), '章节页未正确加载');
    });

    runner.test('章节标题显示测试', async (context) => {
        const title = await chapterPage.getChapterTitle();
        Assert.isNotNull(title, '章节标题为空');
    });

    runner.test('章节内容显示测试', async (context) => {
        const content = await chapterPage.getChapterContent();
        Assert.isNotNull(content, '章节内容为空');
        Assert.isTrue(content.length > 10, '章节内容过短');
    });

    runner.test('章节内容完整性测试', async (context) => {
        const hasContent = await chapterPage.hasContent();
        Assert.isTrue(hasContent, '章节内容不完整或为空');
    });

    runner.test('上一章按钮测试', async (context) => {
        const prevBtn = await chapterPage.page.$(chapterPage.selectors.prevChapter);
        if (prevBtn) {
            const isDisabled = await prevBtn.isDisabled();
            console.log(`   上一章按钮禁用状态: ${isDisabled}`);
        }
    });

    runner.test('下一章按钮测试', async (context) => {
        const nextBtn = await chapterPage.page.$(chapterPage.selectors.nextChapter);
        if (nextBtn) {
            const isDisabled = await nextBtn.isDisabled();
            console.log(`   下一章按钮禁用状态: ${isDisabled}`);
        }
    });

    runner.test('目录按钮测试', async (context) => {
        const catalogOpened = await chapterPage.openCatalog();
        if (catalogOpened) {
            await chapterPage.page.waitForTimeout(500);
        }
    });

    runner.test('设置按钮测试', async (context) => {
        const settingsOpened = await chapterPage.openSettings();
        if (settingsOpened) {
            await chapterPage.page.waitForTimeout(500);
        }
    });

    runner.test('字体放大测试', async (context) => {
        await chapterPage.openSettings();
        await chapterPage.changeFontSize('increase');
        await chapterPage.page.waitForTimeout(300);
    });

    runner.test('字体缩小测试', async (context) => {
        await chapterPage.openSettings();
        await chapterPage.changeFontSize('decrease');
        await chapterPage.page.waitForTimeout(300);
    });

    return runner;
}

module.exports = runChapterTests;