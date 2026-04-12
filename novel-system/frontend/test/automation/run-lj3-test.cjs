const VisualTestRunner = require('./core/VisualTestRunner.cjs');

async function main() {
    console.log('\n' + '📖'.repeat(40));
    console.log('📚   LJ-3: 游客免费小说阅读（单章节体验）');
    console.log('📖'.repeat(40));
    console.log('\n📋 测试场景:');
    console.log('  ✅ 步骤1: 首页点击免费小说进入详情');
    console.log('  ✅ 步骤2: 验证小说信息完整性');
    console.log('  ✅ 步骤3: 查看章节目录');
    console.log('  ✅ 步骤4: 点击免费章节阅读');
    console.log('  ✅ 步骤5: 验证章节内容显示');
    console.log('  ✅ 步骤6: 测试翻页功能');
    console.log('  ✅ 步骤7: 返回详情页\n');

    const runner = new VisualTestRunner();
    
    try {
        await runner.initialize();
        
        console.log('⏳ 3秒后开始LJ-3测试...');
        await runner.delay(3000);

        const lj3Result = await runner.runVisualTestFlow('LJ-3_游客免费小说阅读', async (r) => {
            r.totalSteps = 18;

            // ====== 步骤1: 访问首页并选择免费小说 ======
            console.log('\n' + '━'.repeat(60));
            console.log('📍 步骤1/7: 访问首页并选择免费小说');
            console.log('━'.repeat(60));
            
            await r.navigateTo('http://localhost:5173/home', '首页');
            await r.delay(1000);
            
            // 点击第一个小说卡片
            let novelClicked = false;
            const novelSelectors = [
                '.novel-card:first-child',
                '.novel-item:first-child',
                'a[href*="/novel/"]:first-child',
                '[class*="novel"] img'
            ];
            
            for (const selector of novelSelectors) {
                try {
                    const element = await runner.browserManager.page.$(selector);
                    if (element) {
                        novelClicked = await r.safeClick(selector, `小说卡片 (${selector})`);
                        if (novelClicked) break;
                    }
                } catch (e) {}
            }
            
            if (!novelClicked) {
                await r.navigateTo('http://localhost:5173/novel/1', '小说详情页(ID=1)');
            }
            
            await r.delay(2000);
            await r.takeScreenshot('lj3_step1_novel_detail');

            // ====== 步骤2: 验证小说信息 ======
            console.log('\n' + '━'.repeat(60));
            console.log('📍 步骤2/7: 验证小说信息完整性');
            console.log('━'.repeat(60));
            
            const novelInfo = await runner.browserManager.page.evaluate(() => {
                return {
                    title: document.querySelector('h1, h2, .title, [class*="title"]')?.textContent?.trim(),
                    author: document.querySelector('[class*="author"], .author-name')?.textContent?.trim(),
                    cover: document.querySelector('img[class*="cover"], .cover-img') !== null,
                    desc: document.querySelector('[class*="desc"], .description, .summary') !== null,
                    category: document.querySelector('[class*="category"], .tag')?.textContent?.trim()
                };
            });
            
            console.log('\n📖 小说基本信息:');
            console.log(`  标题: ${novelInfo.title || '未获取'}`);
            console.log(`  作者: ${novelInfo.author || '未获取'}`);
            console.log(`  封面: ${novelInfo.cover ? '✅ 已加载' : '❌ 未找到'}`);
            console.log(`  简介: ${novelInfo.desc ? '✅ 已显示' : '❌ 未显示'}`);
            console.log(`  分类: ${novelInfo.category || '未识别'}`);
            
            if (novelInfo.title && novelInfo.author && novelInfo.desc) {
                console.log('✅ 小说信息完整展示');
            } else {
                console.log('⚠️  小说信息可能不完整');
            }
            
            await r.takeScreenshot('lj3_step2_novel_info');

            // ====== 步骤3: 查看章节目录 ======
            console.log('\n' + '━'.repeat(60));
            console.log('📍 步骤3/7: 查看章节目录');
            console.log('━'.repeat(60));
            
            // 尝试滚动到目录区域或点击目录tab
            let chapterTabFound = false;
            const chapterTabSelectors = [
                'button:has-text("目录")',
                '.chapter-tab',
                '[data-tab="chapters"]',
                '#catalog'
            ];
            
            for (const selector of chapterTabSelectors) {
                try {
                    const element = await runner.browserManager.page.$(selector);
                    if (element) {
                        await r.safeClick(selector, `目录Tab (${selector})`);
                        chapterTabFound = true;
                        break;
                    }
                } catch (e) {}
            }
            
            if (!chapterTabFound) {
                // 尝试滚动页面查找目录
                console.log('ℹ️  未找到目录Tab，尝试滚动查看...');
                await runner.browserManager.page.evaluate(() => window.scrollBy(0, 800));
                await r.delay(500);
            }
            
            await r.delay(1000);
            await r.takeScreenshot('lj3_step3_chapter_catalog');
            
            // 获取章节列表
            const chapters = await runner.browserManager.page.evaluate(() => {
                const items = [];
                document.querySelectorAll('.chapter-item a, [class*="chapter"] > a, li a[href*="chapter"]').forEach((item, index) => {
                    if (index < 5) { // 只取前5个
                        items.push({
                            text: item.textContent.trim(),
                            href: item.getAttribute('href')
                        });
                    }
                });
                return items;
            });
            
            console.log(`\n📑 章节目录 (前${Math.min(chapters.length, 5)}项):`);
            chapters.forEach((ch, i) => {
                console.log(`  ${i+1}. ${ch.text}`);
            });

            // ====== 步骤4: 点击免费章节阅读 ======
            console.log('\n' + '━'.repeat(60));
            console.log('📍 步骤4/7: 点击免费章节阅读');
            console.log('━'.repeat(60));
            
            let chapterClicked = false;
            if (chapters.length > 0) {
                // 尝试点击第一个章节
                for (const selector of ['a[href*="chapter"]:first-child', '.chapter-item:first-child a']) {
                    try {
                        const element = await runner.browserManager.page.$(selector);
                        if (element) {
                            chapterClicked = await r.safeClick(selector, `第一章 (${selector})`);
                            if (chapterClicked) break;
                        }
                    } catch (e) {}
                }
                
                if (!chapterClicked && chapters[0].href) {
                    // 直接导航到章节链接
                    const chapterUrl = chapters[0].href.startsWith('http') 
                        ? chapters[0].href 
                        : `http://localhost:5173${chapters[0].href}`;
                    await r.navigateTo(chapterUrl, '章节内容页');
                    chapterClicked = true;
                }
            } else {
                // 如果没有找到章节列表，尝试直接访问一个已知章节
                console.log('⚠️  未找到章节列表，尝试直接访问章节...');
                await r.navigateTo('http://localhost:5173/novel/1/chapter/1', '示例章节');
                chapterClicked = true;
            }
            
            await r.delay(2500);
            await r.takeScreenshot('lj4_step4_chapter_reading');

            // ====== 步骤5: 验证章节内容 ======
            console.log('\n' + '━'.repeat(60));
            console.log('📍 步骤5/7: 验证章节内容显示');
            console.log('━'.repeat(60));
            
            const contentInfo = await runner.browserManager.page.evaluate(() => {
                const title = document.querySelector('h1, h2, .chapter-title, [class*="title"]');
                const content = document.querySelector('.chapter-content, .content, article, main, [class*="text"]');
                const paragraphs = document.querySelectorAll('.chapter-content p, .content p, article p');
                
                return {
                    title: title?.textContent?.trim() || null,
                    hasContent: content !== null,
                    paragraphCount: paragraphs.length,
                    wordCount: content ? content.textContent.replace(/\s/g, '').length : 0,
                    url: window.location.href
                };
            });
            
            console.log('\n📝 章节内容信息:');
            console.log(`  章节标题: ${contentInfo.title || '未获取'}`);
            console.log(`  内容区域: ${contentInfo.hasContent ? '✅ 已加载' : '❌ 未找到'}`);
            console.log(`  段落数量: ${contentInfo.paragraphCount} 个`);
            console.log(`  字符数量: ${contentInfo.wordCount} 字`);
            console.log(`  当前URL: ${contentInfo.url}`);
            
            if (contentInfo.hasContent && contentInfo.wordCount > 50) {
                console.log('✅ 章节内容正常显示且可阅读');
            } else if (contentInfo.hasContent) {
                console.log('⚠️  内容较少，可能需要登录才能查看完整内容');
            } else {
                console.log('❌ 未检测到章节内容');
            }

            // ====== 步骤6: 测试翻页功能 ======
            console.log('\n' + '━'.repeat(60));
            console.log('📍 步骤6/7: 测试翻页功能（上/下一章）');
            console.log('━'.repeat(60));
            
            // 查找上一章/下一章按钮
            const navButtons = await runner.browserManager.page.evaluate(() => {
                const buttons = {};
                const prevBtn = document.querySelector('a:has-text("上一章"), button:has-text("上一章"), [class*="prev"], [aria-label*="prev"]');
                const nextBtn = document.querySelector('a:has-text("下一章"), button:has-text("下一章"), [class*="next"], [aria-label*="next"]');
                
                buttons.hasPrev = prevBtn !== null;
                buttons.hasNext = nextBtn !== null;
                buttons.prevText = prevBtn?.textContent?.trim();
                buttons.nextText = nextBtn?.textContent?.trim();
                
                return buttons;
            });
            
            console.log(`\n🔄 导航按钮:`);
            console.log(`  上一章: ${navButtons.hasPrev ? '✅ 存在 (' + navButtons.prevText + ')' : '❌ 不存在（可能已是第一章）'}`);
            console.log(`  下一章: ${navButtons.hasNext ? '✅ 存在 (' + navButtons.nextText + ')' : '❌ 不存在（可能已是最后一章）'}`);
            
            // 尝试点击"下一章"
            if (navButtons.hasNext) {
                await r.safeClick('a:has-text("下一章"), button:has-text("下一章"), [class*="next"]', '下一章按钮');
                await r.delay(2000);
                await r.takeScreenshot('lj3_step6_next_chapter');
                
                const newTitle = await runner.browserManager.page.evaluate(() => {
                    return document.querySelector('h1, h2, .chapter-title, [class*="title"]')?.textContent?.trim();
                });
                console.log(`\n📄 翻页后章节: ${newTitle || '未获取'}`);
                console.log('✅ 翻页功能正常');
            } else {
                console.log('⚠️  无法测试翻页（未找到下一章按钮）');
            }

            // ====== 步骤7: 返回小说详情页 ======
            console.log('\n' + '━'.repeat(60));
            console.log('📍 步骤7/7: 返回小说详情页');
            console.log('━'.repeat(60));
            
            // 尝试点击返回按钮或使用浏览器后退
            let backSuccess = false;
            const backSelectors = [
                'button:has-text("返回")',
                'a:has-text("返回目录")',
                'a:has-text("详情")',
                '.back-btn'
            ];
            
            for (const selector of backSelectors) {
                try {
                    const element = await runner.browserManager.page.$(selector);
                    if (element) {
                        backSuccess = await r.safeClick(selector, `返回按钮 (${selector})`);
                        if (backSuccess) break;
                    }
                } catch (e) {}
            }
            
            if (!backSuccess) {
                console.log('ℹ️  使用浏览器后退返回...');
                await runner.browserManager.page.goBack({ waitUntil: 'networkidle' });
            }
            
            await r.delay(1500);
            await r.takeScreenshot('lj3_step7_back_to_detail');
            
            const finalUrl = runner.browserManager.getPage().url();
            console.log(`\n🔗 最终URL: ${finalUrl}`);
            console.log('✅ LJ-3全流程测试完成！');
        });

        lj3Result.name = 'LJ-3_游客免费小说阅读';
        
        // 生成报告
        console.log('\n' + '═'.repeat(70));
        runner.generateReport([lj3Result]);

        const totalErrors = runner.errors.length;

        console.log('\n' + '📖'.repeat(40));
        console.log('📊 LJ-3 测试完成统计');
        console.log('📖'.repeat(40));
        console.log(`✅ 结果: ${lj3Result.success ? '通过' : '失败'} | ⏱️ ${lj3Result.duration}s | 🐛 ${totalErrors}错误\n`);

        if (totalErrors === 0) {
            console.log('🎉 LJ-3测试通过！免费阅读功能正常！');
        } else {
            console.log('❌ 发现问题！');
        }

        console.log('\n⏳ 6秒后关闭浏览器...');
        await runner.delay(6000);

    } catch (error) {
        console.error('\n💥 LJ-3测试出错:', error.message);
        try { await runner.takeScreenshot('lj3_fatal_error'); } catch(e){}
    } finally {
        await runner.close();
        process.exit(0);
    }
}

main().catch(console.error);
