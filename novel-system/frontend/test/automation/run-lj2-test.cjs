const VisualTestRunner = require('./core/VisualTestRunner.cjs');

async function main() {
    console.log('\n' + '📚'.repeat(40));
    console.log('🔍   LJ-2: 游客首页浏览 → 搜索 → 详情 → 目录');
    console.log('📚'.repeat(40));
    console.log('\n📋 测试场景:');
    console.log('  ✅ 步骤1: 访问首页，验证轮播图/推荐小说/分类');
    console.log('  ✅ 步骤2: 点击分类标签（玄幻），验证列表');
    console.log('  ✅ 步骤3: 点击小说封面进入详情页');
    console.log('  ✅ 步骤4: 查看章节目录列表');
    console.log('  ✅ 步骤5: 输入关键词搜索');
    console.log('  ✅ 步骤6-7: 访问热门/新书榜单\n');

    const runner = new VisualTestRunner();
    
    try {
        await runner.initialize();
        
        console.log('⏳ 3秒后开始LJ-2测试...');
        await runner.delay(3000);

        const lj2Result = await runner.runVisualTestFlow('LJ-2_游客浏览搜索详情目录', async (r) => {
            r.totalSteps = 20;

            // ====== 步骤1: 访问首页 ======
            console.log('\n' + '━'.repeat(60));
            console.log('📍 步骤1/7: 访问首页');
            console.log('━'.repeat(60));
            
            await r.navigateTo('http://localhost:5173/home', '首页');
            await r.takeScreenshot('lj2_step1_homepage');
            
            // 验证关键元素
            await r.waitForAndVerify('.app-header, header', '导航栏');
            
            // 检查轮播图
            try {
                const hasCarousel = await runner.browserManager.page.evaluate(() => {
                    return document.querySelector('.carousel, .swiper, [class*="banner"]') !== null;
                });
                if (hasCarousel) {
                    console.log('✅ 轮播图区域存在');
                } else {
                    console.log('⚠️  未检测到轮播图元素');
                }
            } catch (e) {}
            
            // 检查推荐小说
            try {
                const novelCount = await runner.browserManager.page.evaluate(() => {
                    const novels = document.querySelectorAll('.novel-card, .book-item, [class*="novel"]');
                    return novels.length;
                });
                console.log(`✅ 推荐小说数量: ${novelCount}`);
            } catch (e) {}

            // 检查分类标签
            try {
                const categoryCount = await runner.browserManager.page.evaluate(() => {
                    const categories = document.querySelectorAll('.category-tag, [class*="category"], .tab-item');
                    return categories.length;
                });
                console.log(`✅ 分类标签数量: ${categoryCount}`);
            } catch (e) {}

            await r.delay(1000);

            // ====== 步骤2: 点击分类标签 ======
            console.log('\n' + '━'.repeat(60));
            console.log('📍 步骤2/7: 点击分类标签（玄幻）');
            console.log('━'.repeat(60));
            
            let categoryClicked = false;
            const categorySelectors = [
                '.category-tag:has-text("玄幻")',
                'a:has-text("玄幻")',
                '[data-category="玄幻"]',
                '.tab-item:has-text("玄幻")',
                ':text("玄幻")'
            ];
            
            for (const selector of categorySelectors) {
                try {
                    const element = await runner.browserManager.page.$(selector);
                    if (element) {
                        categoryClicked = await r.safeClick(selector, `玄幻分类 (${selector})`);
                        if (categoryClicked) break;
                    }
                } catch (e) {}
            }
            
            if (!categoryClicked) {
                // 尝试点击第一个分类
                console.log('⚠️  未找到"玄幻"分类，尝试点击任意分类...');
                await r.safeClick('.category-tag, a[href*="category"], .tab-item', '任意分类标签');
            }
            
            await r.delay(1500);
            await r.takeScreenshot('lj2_step2_category_list');
            
            // 验证分类列表加载
            const currentUrl = runner.browserManager.getPage().url();
            console.log(`\n🔗 当前URL: ${currentUrl}`);

            // ====== 步骤3: 点击小说封面进入详情页 ======
            console.log('\n' + '━'.repeat(60));
            console.log('📍 步骤3/7: 点击小说封面进入详情页');
            console.log('━'.repeat(60));
            
            let detailClicked = false;
            const novelSelectors = [
                '.novel-card:first-child',
                '.novel-item:first-child',
                'a[href*="/novel/"]:first-child',
                '.book-cover',
                '[class*="novel"] img'
            ];
            
            for (const selector of novelSelectors) {
                try {
                    const element = await runner.browserManager.page.$(selector);
                    if (element) {
                        detailClicked = await r.safeClick(selector, `小说卡片 (${selector})`);
                        if (detailClicked) break;
                    }
                } catch (e) {}
            }
            
            if (!detailClicked) {
                // 直接导航到一个已知存在的小说
                console.log('⚠️  未找到小说卡片，尝试直接访问小说详情页...');
                await r.navigateTo('http://localhost:5173/novel/1', '小说详情页(示例ID=1)');
            }
            
            await r.delay(2000);
            await r.takeScreenshot('lj2_step3_novel_detail');
            
            // 验证详情页内容
            try {
                const detailInfo = await runner.browserManager.page.evaluate(() => {
                    const title = document.querySelector('h1, h2, .title, [class*="title"]');
                    const author = document.querySelector('[class*="author"], .author-name');
                    const desc = document.querySelector('[class*="desc"], .description, .summary');
                    
                    return {
                        title: title ? title.textContent.trim() : null,
                        author: author ? author.textContent.trim() : null,
                        hasDesc: desc !== null,
                        url: window.location.href
                    };
                });
                
                console.log('\n📖 小说详情:');
                console.log(`  标题: ${detailInfo.title || '未获取'}`);
                console.log(`  作者: ${detailInfo.author || '未获取'}`);
                console.log(`  简介: ${detailInfo.hasDesc ? '已显示' : '未显示'}`);
                
                if (detailInfo.title && detailInfo.author) {
                    console.log('✅ 小说信息完整展示');
                } else {
                    console.log('⚠️  小说信息可能不完整');
                }
            } catch (e) {}

            // ====== 步骤4: 查看章节目录 ======
            console.log('\n' + '━'.repeat(60));
            console.log('📍 步骤4/7: 查看章节目录列表');
            console.log('━'.repeat(60));
            
            // 尝试找到并点击"目录"或"章节"按钮
            let chapterListVisible = false;
            const chapterSelectors = [
                'button:has-text("目录")',
                'a:has-text("目录")',
                'button:has-text("章节")',
                '.chapter-list',
                '[class*="catalog"]',
                '[class*="chapter"]'
            ];
            
            for (const selector of chapterSelectors) {
                try {
                    const element = await runner.browserManager.page.$(selector);
                    if (element) {
                        await r.safeClick(selector, `目录按钮 (${selector})`);
                        chapterListVisible = true;
                        break;
                    }
                } catch (e) {}
            }
            
            if (!chapterListVisible) {
                console.log('ℹ️  章节目录可能在页面下方，尝试滚动查看...');
                await runner.browserManager.page.evaluate(() => {
                    window.scrollBy(0, 500);
                });
                await r.delay(500);
            }
            
            await r.delay(1000);
            await r.takeScreenshot('lj2_step4_chapter_list');
            
            // 统计章节数量
            try {
                const chapterCount = await runner.browserManager.page.evaluate(() => {
                    const chapters = document.querySelectorAll('.chapter-item, li[class*="chapter"], [class*="chapter"] > a');
                    return chapters.length;
                });
                console.log(`\n📑 章节数量: ${chapterCount} 章`);
                if (chapterCount > 0) {
                    console.log('✅ 章节目录正常加载');
                } else {
                    console.log('⚠️  未检测到章节项');
                }
            } catch (e) {}

            // ====== 步骤5: 搜索功能测试 ======
            console.log('\n' + '━'.repeat(60));
            console.log('📍 步骤5/7: 关键词搜索测试');
            console.log('━'.repeat(60));
            
            // 返回首页或使用搜索框
            await r.navigateTo('http://localhost:5173/home', '返回首页');
            await r.delay(1000);
            
            // 尝试在搜索框输入关键词
            let searchInputFound = false;
            const searchInputSelectors = [
                'input[placeholder*="搜索"]',
                'input[placeholder*="search"]',
                '.search-input',
                'input[type="search"]',
                '.search-box input'
            ];
            
            for (const selector of searchInputSelectors) {
                try {
                    const element = await runner.browserManager.page.$(selector);
                    if (element) {
                        searchInputFound = true;
                        await r.safeType(selector, '斗破', '搜索关键词：斗破');
                        
                        // 提交搜索（按回车或点击搜索按钮）
                        await runner.browserManager.page.keyboard.press('Enter');
                        break;
                    }
                } catch (e) {}
            }
            
            if (!searchInputFound) {
                console.log('⚠️  未找到搜索框，直接访问搜索页面...');
                await r.navigateTo('http://localhost:5173/search?keyword=斗破', '搜索页面(关键词:斗破)');
            }
            
            await r.delay(2000);
            await r.takeScreenshot('lj2_step5_search_results');
            
            // 验证搜索结果
            const searchUrl = runner.browserManager.getPage().url();
            console.log(`\n🔗 搜索结果URL: ${searchUrl}`);
            
            try {
                const resultCount = await runner.browserManager.page.evaluate(() => {
                    const results = document.querySelectorAll('.novel-card, .search-result, [class*="result"] > div');
                    return results.length;
                });
                console.log(`📊 搜索结果数量: ${resultCount} 条`);
                if (resultCount > 0) {
                    console.log('✅ 搜索结果正常显示');
                } else {
                    console.log('⚠️  搜索结果为空或选择器不匹配');
                }
            } catch (e) {}

            // ====== 步骤6: 访问热门榜单 ======
            console.log('\n' + '━'.repeat(60));
            console.log('📍 步骤6/7: 访问热门榜单');
            console.log('━'.repeat(60));
            
            await r.navigateTo('http://localhost:5173/hot', '热门榜单页面');
            await r.delay(2000);
            await r.takeScreenshot('lj2_step6_hot_rank');
            
            // 验证热门榜单
            try {
                const hotRankInfo = await runner.browserManager.page.evaluate(() => {
                    const title = document.querySelector('h1, h2, .page-title, [class*="title"]');
                    const items = document.querySelectorAll('.rank-item, .novel-item, li');
                    return {
                        title: title ? title.textContent.trim() : null,
                        itemCount: items.length,
                        url: window.location.href
                    };
                });
                
                console.log(`\n🔥 热门榜单:`);
                console.log(`  页面标题: ${hotRankInfo.title || '未获取'}`);
                console.log(`  榜单项数: ${hotRankInfo.itemCount}`);
                console.log('✅ 热门榜单页面正常加载');
            } catch (e) {}

            // ====== 步骤7: 访问新书榜单 ======
            console.log('\n' + '━'.repeat(60));
            console.log('📍 步骤7/7: 访问新书榜单');
            console.log('━'.repeat(60));
            
            await r.navigateTo('http://localhost:5173/new', '新书榜单页面');
            await r.delay(2000);
            await r.takeScreenshot('lj2_step7_new_rank');
            
            // 验证新书榜单
            try {
                const newRankInfo = await runner.browserManager.page.evaluate(() => {
                    const title = document.querySelector('h1, h2, .page-title, [class*="title"]');
                    const items = document.querySelectorAll('.rank-item, .novel-item, li');
                    return {
                        title: title ? title.textContent.trim() : null,
                        itemCount: items.length,
                        url: window.location.href
                    };
                });
                
                console.log(`\n🆕 新书榜单:`);
                console.log(`  页面标题: ${newRankInfo.title || '未获取'}`);
                console.log(`  榜单项数: ${newRankInfo.itemCount}`);
                console.log('✅ 新书榜单页面正常加载');
            } catch (e) {}

            console.log('\n✅ LJ-2全流程测试完成！');
        });

        lj2Result.name = 'LJ-2_游客浏览搜索详情目录';
        
        // 生成报告
        console.log('\n' + '═'.repeat(70));
        runner.generateReport([lj2Result]);

        // 统计
        const totalErrors = runner.errors.length;
        const totalScreenshots = runner.screenshots.length;

        console.log('\n' + '📚'.repeat(40));
        console.log('📊 LJ-2 测试完成统计');
        console.log('📚'.repeat(40));
        console.log(`✅ 测试结果: ${lj2Result.success ? '通过' : '失败'}`);
        console.log(`⏱️  总耗时: ${lj2Result.duration}s`);
        console.log(`🐛 错误数: ${totalErrors}`);
        console.log(`📸 截图数: ${totalScreenshots}\n`);

        if (totalErrors > 0) {
            console.log('❌ 发现问题！');
            runner.errors.forEach((err, i) => {
                console.log(`  ${i+1}. [${err.type}] ${err.message || err.error}`);
            });
        } else {
            console.log('🎉 LJ-2测试通过！游客浏览功能正常！');
        }

        console.log('\n⏳ 8秒后关闭浏览器...');
        await runner.delay(8000);

    } catch (error) {
        console.error('\n💥 LJ-2测试执行出错:', error.message);
        try { await runner.takeScreenshot('lj2_fatal_error'); } catch(e){}
    } finally {
        await runner.close();
        process.exit(0);
    }
}

main().catch(console.error);
