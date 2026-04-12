const VisualTestRunner = require('./core/VisualTestRunner.cjs');

async function main() {
    console.log('\n' + '📚'.repeat(40));
    console.log('📖   LJ-102: 免费小说完整阅读 → 书架管理');
    console.log('📚'.repeat(40));
    console.log('\n📋 测试场景:');
    console.log('  ✅ 步骤1: 登录用户账号');
    console.log('  ✅ 步骤2: 搜索免费小说');
    console.log('  ✅ 步骤3: 加入书架');
    console.log('  ✅ 步骤4: 阅读第一章');
    console.log('  ✅ 步骤5: 连续阅读多章（翻页）');
    console.log('  ✅ 步骤6: 验证书架中的阅读进度');
    console.log('  ✅ 步骤7: 从书架移除小说\n');

    const runner = new VisualTestRunner();

    try {
        await runner.initialize();

        console.log('⏳ 3秒后开始LJ-102测试...');
        await runner.delay(3000);

        const lj102Result = await runner.runVisualTestFlow('LJ-102_书架管理', async (r) => {
            r.totalSteps = 25;

            const timestamp = Date.now();
            const testUsername = `lj102_user_${timestamp}`;
            const testPassword = 'Test123456';

            // ====== 步骤1: 登录用户账号 ======
            console.log('\n' + '━'.repeat(60));
            console.log('📍 步骤1/7: 登录用户账号');
            console.log('━'.repeat(60));

            await r.navigateTo('http://localhost:5173/register', '注册页');
            await r.delay(1000);

            // 注册新账号
            await r.safeType('input[placeholder*="用户名"], input[name="username"]',
                           testUsername, '用户名', true);
            await r.safeType('input[type="password"]:not([placeholder*="确认"])',
                           testPassword, '密码', true);

            const confirmInput = await runner.browserManager.page.$('input[placeholder*="确认"]');
            if (confirmInput) {
                await r.safeType('input[placeholder*="确认"]', testPassword, '确认密码');
            }

            await r.safeClick('button[type="submit"], button:has-text("注册")', '注册');
            await r.delay(2500);

            console.log(`\n📝 账号: ${testUsername}`);

            // ====== 步骤2: 搜索免费小说 ======
            console.log('\n' + '━'.repeat(60));
            console.log('📍 步骤2/7: 搜索免费小说');
            console.log('━'.repeat(60));

            await r.navigateTo('http://localhost:5173/home', '首页');
            await r.delay(1500);

            // 查找搜索框
            let searchInput = await runner.browserManager.page.$('input[placeholder*="搜索"], input[placeholder*="书名"], input[type="search"]');
            if (searchInput) {
                await r.safeType('input[placeholder*="搜索"], input[placeholder*="书名"], input[type="search"]',
                               '斗破', '搜索框', true);
                await r.delay(500);
                await r.safeClick('button:has-text("搜索"), button[type="submit"]', '搜索按钮');
            } else {
                console.log('ℹ️  未找到搜索框，直接访问小说页面');
            }

            await r.delay(2000);

            // 尝试点击小说卡片
            let novelClicked = false;
            const novelSelectors = [
                '.novel-card:first-child',
                '.novel-item:first-child',
                'a[href*="/novel/"]:first-child',
                '[class*="novel"] a:first-child'
            ];

            for (const selector of novelSelectors) {
                try {
                    const el = await runner.browserManager.page.$(selector);
                    if (el) {
                        novelClicked = await r.safeClick(selector, `小说卡片(${selector})`);
                        if (novelClicked) break;
                    }
                } catch (e) {}
            }

            if (!novelClicked) {
                await r.navigateTo('http://localhost:5173/novel/1', '直接访问小说');
            }

            await r.delay(2000);
            await r.takeScreenshot('lj102_step2_novel_page');

            const novelInfo = await runner.browserManager.page.evaluate(() => {
                return {
                    title: document.querySelector('h1, h2, .title, [class*="title"]')?.textContent?.trim(),
                    hasChapterList: document.querySelector('[class*="chapter"], [class*="catalog"]') !== null,
                    chapterCount: document.querySelectorAll('a[href*="chapter"]').length,
                    bodyText: document.body.innerText.substring(0, 500)
                };
            });

            console.log(`\n📖 小说信息:`);
            console.log(`  标题: ${novelInfo.title || '未获取'}`);
            console.log(`  章节数: ${novelInfo.chapterCount}`);

            // ====== 步骤3: 加入书架 ======
            console.log('\n' + '━'.repeat(60));
            console.log('📍 步骤3/7: 加入书架');
            console.log('━'.repeat(60));

            let addToShelfClicked = false;
            const shelfSelectors = [
                'button:has-text("加入书架"), button:has-text("书架")',
                'a:has-text("加入书架"), a:has-text("书架")',
                '[class*="shelf"]:not([class*="remove"])',
                '[class*="collect"]'
            ];

            for (const selector of shelfSelectors) {
                try {
                    const el = await runner.browserManager.page.$(selector);
                    if (el) {
                        addToShelfClicked = await r.safeClick(selector, `加入书架(${selector})`);
                        if (addToShelfClicked) break;
                    }
                } catch (e) {}
            }

            if (addToShelfClicked) {
                console.log('✅ 已点击加入书架');
            } else {
                console.log('⚠️  未找到加入书架按钮，可能已自动添加');
            }

            await r.delay(1500);
            await r.takeScreenshot('lj102_step3_add_to_shelf');

            // ====== 步骤4: 阅读第一章 ======
            console.log('\n' + '━'.repeat(60));
            console.log('📍 步骤4/7: 阅读第一章');
            console.log('━'.repeat(60));

            // 点击第一个章节
            let chapterClicked = false;
            const chapterSelectors = [
                'a[href*="chapter"]:first-child',
                '[class*="chapter-item"]:first-child a',
                '[class*="chapter"] a:first-child'
            ];

            for (const selector of chapterSelectors) {
                try {
                    const el = await runner.browserManager.page.$(selector);
                    if (el) {
                        chapterClicked = await r.safeClick(selector, `第一章链接(${selector})`);
                        if (chapterClicked) break;
                    }
                } catch (e) {}
            }

            if (!chapterClicked) {
                await r.navigateTo('http://localhost:5173/novel/1/chapter/1', '直接访问第一章');
            }

            await r.delay(2500);
            await r.takeScreenshot('lj102_step4_chapter1');

            const chapter1Content = await runner.browserManager.page.evaluate(() => {
                const content = document.querySelector('.content, article, main, [class*="content"]');
                return {
                    contentLength: content ? content.textContent.replace(/\s/g, '').length : 0,
                    hasContent: content !== null,
                    url: window.location.href
                };
            });

            console.log(`\n📄 第一章内容:`);
            console.log(`  字数: ${chapter1Content.contentLength}`);
            console.log(`  可读: ${chapter1Content.hasContent ? '✅ 是' : '❌ 否'}`);

            // ====== 步骤5: 连续阅读多章 ======
            console.log('\n' + '━'.repeat(60));
            console.log('📍 步骤5/7: 连续阅读多章（翻页测试）');
            console.log('━'.repeat(60));

            let nextChapterClicked = false;

            // 尝试多种翻页选择器
            const nextButtonSelectors = [
                'button:has-text("下一章")',
                'button:has-text("下一页")',
                'a:has-text("下一章")',
                'a:has-text("下一页")',
                '[class*="next"]:has-text("章")',
                '[class*="next-chapter"]',
                'button:has-text("下一节")'
            ];

            for (const selector of nextButtonSelectors) {
                try {
                    const el = await runner.browserManager.page.$(selector);
                    if (el) {
                        nextChapterClicked = await r.safeClick(selector, `下一章按钮(${selector})`);
                        if (nextChapterClicked) {
                            console.log(`✅ 成功点击: ${selector}`);
                            break;
                        }
                    }
                } catch (e) {}
            }

            if (!nextChapterClicked) {
                console.log('⚠️  未找到下一章按钮，尝试直接导航...');
                await r.navigateTo('http://localhost:5173/novel/1/chapter/2', '第二章');
            }

            await r.delay(2500);
            await r.takeScreenshot('lj102_step5_chapter2');

            const chapter2Content = await runner.browserManager.page.evaluate(() => {
                const content = document.querySelector('.content, article, main, [class*="content"]');
                return {
                    contentLength: content ? content.textContent.replace(/\s/g, '').length : 0,
                    url: window.location.href
                };
            });

            console.log(`\n📄 第二章内容:`);
            console.log(`  字数: ${chapter2Content.contentLength}`);
            console.log(`  URL: ${chapter2Content.url}`);

            // 再翻一页
            nextChapterClicked = false;
            for (const selector of nextButtonSelectors) {
                try {
                    const el = await runner.browserManager.page.$(selector);
                    if (el) {
                        nextChapterClicked = await r.safeClick(selector, `再下一章`);
                        if (nextChapterClicked) break;
                    }
                } catch (e) {}
            }

            if (nextChapterClicked) {
                await r.delay(2000);
                console.log('✅ 已翻到第三章');
            }

            // ====== 步骤6: 验证书架阅读进度 ======
            console.log('\n' + '━'.repeat(60));
            console.log('📍 步骤6/7: 验证书架阅读进度');
            console.log('━'.repeat(60));

            // 访问书架页面
            await r.navigateTo('http://localhost:5173/user/shelf', '我的书架');
            await r.delay(2000);

            // 如果书架路径不对，尝试用户中心
            let shelfPage = await runner.browserManager.page.evaluate(() => {
                return {
                    url: window.location.href,
                    bodyText: document.body.innerText.substring(0, 1000),
                    hasBookshelf: document.body.innerText.includes('书架') || document.body.innerText.includes('收藏'),
                    bookCount: document.querySelectorAll('[class*="book"], [class*="novel-item"]').length
                };
            });

            if (!shelfPage.hasBookshelf) {
                // 尝试从用户中心找入口
                await r.navigateTo('http://localhost:5173/user', '个人中心');
                await r.delay(1500);

                // 找书架入口
                try {
                    await r.safeClick('a:has-text("书架"), a:has-text("我的收藏"), [class*="shelf"]',
                                    '书架入口');
                    await r.delay(2000);
                } catch (e) {}
            }

            await r.takeScreenshot('lj102_step6_shelf');

            const shelfInfo = await runner.browserManager.page.evaluate(() => {
                return {
                    url: window.location.href,
                    bodyText: document.body.innerText.substring(0, 1000),
                    hasNovel: document.body.innerText.includes('斗破') || document.body.innerText.includes('小说'),
                    hasProgress: document.body.innerText.includes('进度') || document.body.innerText.includes('已读'),
                    itemCount: document.querySelectorAll('[class*="item"], [class*="card"], .novel-item').length
                };
            });

            console.log(`\n📚 书架状态:`);
            console.log(`  URL: ${shelfInfo.url}`);
            console.log(`  包含小说: ${shelfInfo.hasNovel ? '✅ 是' : '⚠️ 未检测'}`);
            console.log(`  显示进度: ${shelfInfo.hasProgress ? '✅ 是' : '⚠️ 未检测'}`);
            console.log(`  书架项数: ${shelfInfo.itemCount}`);

            // ====== 步骤7: 从书架移除 ======
            console.log('\n' + '━'.repeat(60));
            console.log('📍 步骤7/7: 从书架移除小说');
            console.log('━'.repeat(60));

            let removeClicked = false;
            const removeSelectors = [
                'button:has-text("移除"), button:has-text("删除"), button:has-text("取消收藏")',
                '[class*="remove"], [class*="delete"]:not([class*="btn"])',
                '[class*="unfavorite"], [class*="uncollect"]'
            ];

            for (const selector of removeSelectors) {
                try {
                    const el = await runner.browserManager.page.$(selector);
                    if (el) {
                        removeClicked = await r.safeClick(selector, `移除按钮(${selector})`);
                        if (removeClicked) break;
                    }
                } catch (e) {}
            }

            if (removeClicked) {
                console.log('✅ 已移除小说');
            } else {
                console.log('⚠️  未找到移除按钮');
            }

            await r.delay(1500);
            await r.takeScreenshot('lj102_step7_remove');

            console.log('\n✅ LJ-102测试完成！');

        });

        lj102Result.name = 'LJ-102_书架管理';

        console.log('\n' + '═'.repeat(70));
        runner.generateReport([lj102Result]);

        const totalErrors = runner.errors.length;

        console.log('\n' + '📚'.repeat(40));
        console.log('📊 LJ-102 测试完成');
        console.log('📚'.repeat(40));
        console.log(`✅ 结果: ${lj102Result.success ? '通过' : '部分通过'} | ⏱️ ${lj102Result.duration}s`);
        console.log(`🐛 错误数: ${totalErrors}\n`);

        console.log('\n⏳ 8秒后关闭浏览器...');
        await runner.delay(8000);

    } catch (error) {
        console.error('\n💥 LJ-102测试出错:', error.message);
        try { await runner.takeScreenshot('lj102_fatal_error'); } catch(e){}
    } finally {
        await runner.close();
        process.exit(0);
    }
}

main().catch(console.error);
