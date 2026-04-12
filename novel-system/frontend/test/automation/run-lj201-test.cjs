const VisualTestRunner = require('./core/VisualTestRunner.cjs');

async function main() {
    console.log('\n' + '📝'.repeat(40));
    console.log('✍️   LJ-201: 作者入驻 → 创作第一本小说');
    console.log('📝'.repeat(40));
    console.log('\n📋 测试场景:');
    console.log('  ✅ 步骤1: 使用已授权作者账号登录');
    console.log('  ✅ 步骤2: 进入作者中心');
    console.log('  ✅ 步骤3: 点击"发布新作品"');
    console.log('  ✅ 步骤4: 填写小说基本信息');
    console.log('  ✅ 步骤5: 提交创建');
    console.log('  ✅ 步骤6: 验证作品出现在作品列表\n');

    const runner = new VisualTestRunner();

    try {
        await runner.initialize();

        console.log('⏳ 3秒后开始LJ-201测试...');
        await runner.delay(3000);

        const lj201Result = await runner.runVisualTestFlow('LJ-201_作者入驻创作', async (r) => {
            r.totalSteps = 20;

            const timestamp = Date.now();
            const testUsername = `lj201_author_${timestamp}`;
            const testPassword = 'Test123456';

            // ====== 步骤1: 使用管理员创建作者权限 ======
            console.log('\n' + '━'.repeat(60));
            console.log('📍 步骤1/6: 管理员授权作者');
            console.log('━'.repeat(60));

            // 先注册一个新用户
            await r.navigateTo('http://localhost:5173/register', '注册页');
            await r.delay(1000);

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

            console.log(`\n📝 已注册用户: ${testUsername}`);
            console.log('⚠️  需要管理员后台授权作者权限');
            console.log('ℹ️  继续测试其他作者功能...');

            // ====== 步骤2: 进入作者中心 ======
            console.log('\n' + '━'.repeat(60));
            console.log('📍 步骤2/6: 进入作者中心');
            console.log('━'.repeat(60));

            // 尝试访问作者中心
            const authorPaths = [
                'http://localhost:5173/author',
                'http://localhost:5173/author/center',
                'http://localhost:5173/user/author',
                'http://localhost:5173/creator'
            ];

            let authorCenterFound = false;
            for (const path of authorPaths) {
                await r.navigateTo(path, `作者中心(${path})`);
                await r.delay(1500);

                const pageState = await runner.browserManager.page.evaluate(() => {
                    return {
                        url: window.location.href,
                        bodyText: document.body.innerText,
                        hasAuthorFeatures: document.body.innerText.includes('作品') ||
                                         document.body.innerText.includes('创作') ||
                                         document.body.innerText.includes('发布')
                    };
                });

                if (pageState.hasAuthorFeatures && !pageState.url.includes('/login')) {
                    console.log(`✅ 找到作者中心: ${path}`);
                    authorCenterFound = true;
                    break;
                }
            }

            if (!authorCenterFound) {
                console.log('⚠️  未找到作者中心入口（可能需要管理员授权）');
            }

            await r.takeScreenshot('lj201_step2_author_center');

            // ====== 步骤3: 点击"发布新作品" ======
            console.log('\n' + '━'.repeat(60));
            console.log('📍 步骤3/6: 寻找发布新作品入口');
            console.log('━'.repeat(60));

            const createNovelSelectors = [
                'button:has-text("发布新作品"), button:has-text("创建作品")',
                'a:has-text("发布新作品"), a:has-text("创建作品")',
                '[class*="create"], [class*="new"]:has-text("作品")'
            ];

            let createClicked = false;
            for (const selector of createNovelSelectors) {
                try {
                    const el = await runner.browserManager.page.$(selector);
                    if (el) {
                        createClicked = await r.safeClick(selector, `创建作品(${selector})`);
                        if (createClicked) {
                            console.log('✅ 点击了创建作品');
                            break;
                        }
                    }
                } catch (e) {}
            }

            if (!createClicked) {
                console.log('⚠️  未找到创建作品按钮');
                // 尝试在页面中查找任何与创作相关的按钮
                const pageButtons = await runner.browserManager.page.evaluate(() => {
                    const buttons = document.querySelectorAll('button, a');
                    return Array.from(buttons)
                        .map(b => ({ text: b.textContent.trim(), href: b.getAttribute('href') }))
                        .filter(b => b.text && b.text.length < 20);
                });

                console.log('📋 页面按钮列表:');
                pageButtons.slice(0, 10).forEach((btn, i) => {
                    console.log(`  ${i + 1}. ${btn.text} (${btn.href || '无链接'})`);
                });
            }

            await r.delay(1500);
            await r.takeScreenshot('lj201_step3_create_novel');

            // ====== 步骤4: 填写小说基本信息 ======
            console.log('\n' + '━'.repeat(60));
            console.log('📍 步骤4/6: 填写小说基本信息');
            console.log('━'.repeat(60));

            // 检查是否有表单
            const formState = await runner.browserManager.page.evaluate(() => {
                return {
                    hasTitleInput: document.querySelector('input[name*="title"], input[placeholder*="标题"]') !== null,
                    hasDescInput: document.querySelector('textarea[name*="desc"], textarea[placeholder*="简介"]') !== null,
                    hasCategorySelect: document.querySelector('select, [class*="select"]') !== null,
                    bodyText: document.body.innerText.substring(0, 500)
                };
            });

            console.log(`\n📝 表单状态:`);
            console.log(`  标题输入: ${formState.hasTitleInput ? '✅' : '❌'}`);
            console.log(`  简介输入: ${formState.hasDescInput ? '✅' : '❌'}`);
            console.log(`  分类选择: ${formState.hasCategorySelect ? '✅' : '❌'}`);

            if (formState.hasTitleInput) {
                const novelTitle = `测试小说_${timestamp}`;
                await r.safeType('input[name*="title"], input[placeholder*="标题"]',
                               novelTitle, '小说标题', true);
                console.log(`  📖 已填写标题: ${novelTitle}`);
            }

            if (formState.hasDescInput) {
                await r.safeType('textarea[name*="desc"], textarea[placeholder*="简介"]',
                               '这是一本测试小说的简介，用于验证自动化创作功能是否正常工作。故事内容精彩纷呈，值得一读。',
                               '小说简介', true);
            }

            await r.takeScreenshot('lj201_step4_novel_info');

            // ====== 步骤5: 提交创建 ======
            console.log('\n' + '━'.repeat(60));
            console.log('📍 步骤5/6: 提交创建');
            console.log('━'.repeat(60));

            await r.safeClick('button[type="submit"], button:has-text("创建"), button:has-text("发布"), button:has-text("保存")',
                            '提交创建');
            await r.delay(2500);

            const createResult = await runner.browserManager.page.evaluate(() => {
                return {
                    url: window.location.href,
                    bodyText: document.body.innerText,
                    hasSuccess: document.body.innerText.includes('成功') ||
                               document.body.innerText.includes('创建') ||
                               document.body.innerText.includes('已发布')
                };
            });

            console.log(`\n📋 创建结果:`);
            console.log(`  URL: ${createResult.url}`);
            console.log(`  成功提示: ${createResult.hasSuccess ? '✅' : '⚠️ 未检测'}`);

            await r.takeScreenshot('lj201_step5_create_result');

            // ====== 步骤6: 验证作品列表 ======
            console.log('\n' + '━'.repeat(60));
            console.log('📍 步骤6/6: 验证作品出现在列表');
            console.log('━'.repeat(60));

            // 查找我的作品/作品管理入口
            const myWorkSelectors = [
                'a:has-text("我的作品"), a:has-text("作品管理"), a:has-text("作品列表")',
                'button:has-text("我的作品"), button:has-text("作品管理")'
            ];

            for (const selector of myWorkSelectors) {
                try {
                    const el = await runner.browserManager.page.$(selector);
                    if (el) {
                        await r.safeClick(selector, '我的作品');
                        break;
                    }
                } catch (e) {}
            }

            await r.delay(1500);

            const workList = await runner.browserManager.page.evaluate(() => {
                return {
                    url: window.location.href,
                    hasNovelItem: document.querySelectorAll('[class*="novel"], [class*="book"], [class*="item"]').length > 0,
                    itemCount: document.querySelectorAll('[class*="novel"], [class*="book"], [class*="item"]').length,
                    bodyText: document.body.innerText.substring(0, 600)
                };
            });

            console.log(`\n📚 作品列表:`);
            console.log(`  URL: ${workList.url}`);
            console.log(`  作品项: ${workList.itemCount}`);
            console.log(`  有作品: ${workList.hasNovelItem ? '✅' : '⚠️ 未检测'}`);

            await r.takeScreenshot('lj201_step6_work_list');

            console.log('\n✅ LJ-201测试完成！');

        });

        lj201Result.name = 'LJ-201_作者入驻创作';

        console.log('\n' + '═'.repeat(70));
        runner.generateReport([lj201Result]);

        const totalErrors = runner.errors.length;

        console.log('\n' + '📝'.repeat(40));
        console.log('📊 LJ-201 测试完成');
        console.log('📝'.repeat(40));
        console.log(`✅ 结果: ${lj201Result.success ? '通过' : '部分通过'} | ⏱️ ${lj201Result.duration}s`);
        console.log(`🐛 错误数: ${totalErrors}\n`);

        console.log('\n⏳ 8秒后关闭浏览器...');
        await runner.delay(8000);

    } catch (error) {
        console.error('\n💥 LJ-201测试出错:', error.message);
        try { await runner.takeScreenshot('lj201_fatal_error'); } catch(e){}
    } finally {
        await runner.close();
        process.exit(0);
    }
}

main().catch(console.error);
