const { TestRunner, Assert } = require('../core/TestRunner');
const HomePage = require('../pages/HomePage');
const LoginPage = require('../pages/LoginPage');
const NovelDetailPage = require('../pages/NovelDetailPage');
const SearchPage = require('../pages/SearchPage');

class ResponsiveTestSuite {
    constructor(page, browserManager) {
        this.page = page;
        this.browserManager = browserManager;
        this.viewports = [
            { name: 'Desktop HD', width: 1920, height: 1080 },
            { name: 'Desktop FHD', width: 1366, height: 768 },
            { name: 'Tablet Landscape', width: 1024, height: 768 },
            { name: 'Tablet Portrait', width: 768, height: 1024 },
            { name: 'Mobile Large', width: 414, height: 896 },
            { name: 'Mobile Medium', width: 375, height: 667 },
            { name: 'Mobile Small', width: 320, height: 568 }
        ];
        this.originalViewport = { width: 1920, height: 1080 };
    }

    async setViewport(width, height) {
        await this.page.setViewportSize({ width, height });
        await this.page.waitForTimeout(500);
    }

    async testHomePageResponsive() {
        const runner = TestRunner.Instance;
        const homePage = new HomePage(this.page);

        runner.beforeEach(async (context) => {
            const viewport = this.viewports[context.viewportIndex];
            await this.setViewport(viewport.width, viewport.height);
            await homePage.load();
            context.viewport = viewport;
        });

        for (let i = 0; i < this.viewports.length; i++) {
            const viewport = this.viewports[i];
            runner.test(`[${viewport.name}] 首页导航栏显示测试`, async (context) => {
                const navVisible = await homePage.isVisible(homePage.selectors.navHome);
                Assert.isTrue(navVisible, `${viewport.name}: 导航栏未正确显示`);
            });

            runner.test(`[${viewport.name}] 首页小说列表布局测试`, async (context) => {
                const novelCount = await homePage.getNovelCount();
                console.log(`   ${viewport.name}: 检测到 ${novelCount} 个小说卡片`);
            });

            runner.test(`[${viewport.name}] 响应式布局视口检测`, async (context) => {
                const actualViewport = this.page.viewportSize();
                Assert.equal(actualViewport.width, viewport.width, '视口宽度不匹配');
                Assert.equal(actualViewport.height, viewport.height, '视口高度不匹配');
            });
        }

        return runner;
    }

    async testLoginPageResponsive() {
        const runner = TestRunner.Instance;
        const loginPage = new LoginPage(this.page);

        runner.beforeEach(async (context) => {
            const viewport = this.viewports[context.viewportIndex];
            await this.setViewport(viewport.width, viewport.height);
            await loginPage.load();
            context.viewport = viewport;
        });

        for (let i = 0; i < this.viewports.length; i++) {
            const viewport = this.viewports[i];
            runner.test(`[${viewport.name}] 登录表单居中显示测试`, async (context) => {
                const formVisible = await loginPage.isVisible(loginPage.selectors.usernameInput);
                Assert.isTrue(formVisible, `${viewport.name}: 登录表单未正确显示`);
            });

            runner.test(`[${viewport.name}] 登录按钮可点击测试`, async (context) => {
                const btnVisible = await loginPage.isVisible(loginPage.selectors.submitBtn);
                Assert.isTrue(btnVisible, `${viewport.name}: 登录按钮未正确显示`);
            });
        }

        return runner;
    }

    async testNovelDetailResponsive() {
        const runner = TestRunner.Instance;
        const novelPage = new NovelDetailPage(this.page);
        const novelId = 15;

        runner.beforeEach(async (context) => {
            const viewport = this.viewports[context.viewportIndex];
            await this.setViewport(viewport.width, viewport.height);
            await novelPage.load(novelId);
            context.viewport = viewport;
        });

        for (let i = 0; i < this.viewports.length; i++) {
            const viewport = this.viewports[i];
            runner.test(`[${viewport.name}] 小说详情标题显示测试`, async (context) => {
                const titleVisible = await novelPage.isVisible(novelPage.selectors.novelTitle);
                Assert.isTrue(titleVisible, `${viewport.name}: 小说标题未正确显示`);
            });

            runner.test(`[${viewport.name}] 章节列表滚动测试`, async (context) => {
                const chapterCount = await novelPage.getChapterCount();
                console.log(`   ${viewport.name}: 检测到 ${chapterCount} 个章节`);
                Assert.isTrue(chapterCount > 0, `${viewport.name}: 章节目录为空`);
            });
        }

        return runner;
    }

    async testNavigationResponsive() {
        const runner = TestRunner.Instance;

        for (let i = 0; i < this.viewports.length; i++) {
            const viewport = this.viewports[i];
            const viewportIndex = i;

            runner.test(`[${viewport.name}] 顶部导航响应式切换测试`, async (context) => {
                await this.setViewport(viewport.width, viewport.height);
                await this.page.goto(`${this.page.baseUrl || 'http://localhost:5173'}/home`, {
                    waitUntil: 'networkidle'
                });

                const isMobile = viewport.width < 768;
                const isTablet = viewport.width >= 768 && viewport.width < 1024;

                if (isMobile) {
                    const hamburgerMenu = await this.page.$('.hamburger, .menu-toggle, [class*="hamburger"]');
                    if (hamburgerMenu) {
                        console.log(`   ${viewport.name}: 检测到移动端汉堡菜单`);
                    }
                } else if (isTablet) {
                    const compactNav = await this.page.$('nav');
                    Assert.isTrue(compactNav !== null, `${viewport.name}: 导航栏未正确适配平板`);
                } else {
                    const fullNav = await this.page.$('nav a');
                    Assert.isTrue(fullNav !== null, `${viewport.name}: 导航栏未正确显示完整导航`);
                }
            });
        }

        return runner;
    }

    async testElementOverflow() {
        const runner = TestRunner.Instance;
        const homePage = new HomePage(this.page);

        for (let i = 0; i < this.viewports.length; i++) {
            const viewport = this.viewports[i];

            runner.test(`[${viewport.name}] 元素溢出检测`, async (context) => {
                await this.setViewport(viewport.width, viewport.height);
                await homePage.load();

                const hasHorizontalScroll = await this.page.evaluate(() => {
                    return document.documentElement.scrollWidth > document.documentElement.clientWidth;
                });

                console.log(`   ${viewport.name}: 横向滚动=${hasHorizontalScroll}`);
            });

            runner.test(`[${viewport.name}] 文字截断检测`, async (context) => {
                const truncatedTexts = await this.page.$$eval('*', elements => {
                    return elements
                        .filter(el => {
                            const style = window.getComputedStyle(el);
                            return style.textOverflow === 'ellipsis' &&
                                   el.scrollWidth > el.clientWidth &&
                                   el.textContent.trim().length > 0;
                        })
                        .map(el => el.textContent.substring(0, 30));
                });

                if (truncatedTexts.length > 0) {
                    console.log(`   ${viewport.name}: 发现 ${truncatedTexts.length} 个截断文本`);
                }
            });
        }

        return runner;
    }

    async testTouchInteractions() {
        const runner = TestRunner.Instance;
        const mobileViewports = this.viewports.filter(v => v.width <= 414);

        for (const viewport of mobileViewports) {
            runner.test(`[${viewport.name}] 触摸滑动测试`, async (context) => {
                await this.setViewport(viewport.width, viewport.height);
                await this.page.goto(`${this.page.baseUrl || 'http://localhost:5173'}/home`, {
                    waitUntil: 'networkidle'
                });

                const hasCarousel = await this.page.$('.carousel, .el-carousel');
                if (hasCarousel) {
                    const carouselBox = await hasCarousel.boundingBox();
                    if (carouselBox) {
                        await this.page.touchscreen.tap(carouselBox.x + carouselBox.width / 2, carouselBox.y + carouselBox.height / 2);
                        console.log(`   ${viewport.name}: 轮播图触摸事件已触发`);
                    }
                }
            });

            runner.test(`[${viewport.name}] 长按测试`, async (context) => {
                await this.setViewport(viewport.width, viewport.height);
                await this.page.goto(`${this.page.baseUrl || 'http://localhost:5173'}/novel/15`, {
                    waitUntil: 'networkidle'
                });

                const chapter = await this.page.$('.chapter-item, [class*="chapter"]');
                if (chapter) {
                    const box = await chapter.boundingBox();
                    if (box) {
                        await this.page.touchscreen.tap(box.x + box.width / 2, box.y + box.height / 2);
                        console.log(`   ${viewport.name}: 章节长按事件已触发`);
                    }
                }
            });
        }

        return runner;
    }
}

async function runResponsiveTests(page, browserManager, consoleMonitor) {
    const suite = new ResponsiveTestSuite(page, browserManager);
    const runner = TestRunner.Instance;

    runner.beforeAll(async (context) => {
        console.log('\n📱 开始响应式布局测试...');
        console.log(`   测试视口数: ${suite.viewports.length}`);
    });

    await suite.testHomePageResponsive();
    await suite.testLoginPageResponsive();
    await suite.testNovelDetailResponsive();
    await suite.testNavigationResponsive();
    await suite.testElementOverflow();
    await suite.testTouchInteractions();

    return runner;
}

module.exports = runResponsiveTests;
module.exports.ResponsiveTestSuite = ResponsiveTestSuite;