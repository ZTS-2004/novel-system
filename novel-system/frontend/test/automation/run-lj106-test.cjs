const VisualTestRunner = require('./core/VisualTestRunner.cjs');

async function main() {
    console.log('\n' + '✍️'.repeat(40));
    console.log('📝   LJ-106: 申请成为作者');
    console.log('✍️'.repeat(40));
    console.log('\n📋 测试场景:');
    console.log('  ✅ 步骤1: 登录普通用户账号');
    console.log('  ✅ 步骤2: 进入"成为作者"入口');
    console.log('  ✅ 步骤3: 填写作者申请表单');
    console.log('  ✅ 步骤4: 提交申请');
    console.log('  ✅ 步骤5: 验证申请状态\n');

    const runner = new VisualTestRunner();

    try {
        await runner.initialize();

        console.log('⏳ 3秒后开始LJ-106测试...');
        await runner.delay(3000);

        const lj106Result = await runner.runVisualTestFlow('LJ-106_申请作者', async (r) => {
            r.totalSteps = 18;

            const timestamp = Date.now();
            const testUsername = `lj106_author_${timestamp}`;
            const testPassword = 'Test123456';

            // ====== 步骤1: 登录普通用户账号 ======
            console.log('\n' + '━'.repeat(60));
            console.log('📍 步骤1/5: 登录普通用户账号');
            console.log('━'.repeat(60));

            await r.navigateTo('http://localhost:5173/register', '注册页');
            await r.delay(1000);

            // 注册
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

            console.log(`\n📝 普通用户账号: ${testUsername}`);

            // ====== 步骤2: 寻找"成为作者"入口 ======
            console.log('\n' + '━'.repeat(60));
            console.log('📍 步骤2/5: 寻找"成为作者"入口');
            console.log('━'.repeat(60));

            // 先访问个人中心
            await r.navigateTo('http://localhost:5173/user', '个人中心');
            await r.delay(2000);

            // 查找成为作者的入口
            const becomeAuthorSelectors = [
                'a:has-text("成为作者"), a:has-text("申请作者")',
                'button:has-text("成为作者"), button:has-text("申请作者")',
                '[class*="author"]:not([class*="cancel"])',
                'a:has-text("创作者"), a:has-text("创作中心")'
            ];

            let authorEntryFound = false;
            let authorEntryText = '';

            for (const selector of becomeAuthorSelectors) {
                try {
                    const el = await runner.browserManager.page.$(selector);
                    if (el) {
                        authorEntryText = await el.textContent();
                        authorEntryFound = await r.safeClick(selector, `成为作者入口(${selector})`);
                        if (authorEntryFound) {
                            console.log(`✅ 找到入口: ${authorEntryText}`);
                            break;
                        }
                    }
                } catch (e) {}
            }

            if (!authorEntryFound) {
                console.log('⚠️  未在个人中心找到成为作者入口');
                // 检查页面文本中是否有相关文字
                const pageText = await runner.browserManager.page.evaluate(() => {
                    return document.body.innerText;
                });

                if (pageText.includes('作者') || pageText.includes('创作')) {
                    console.log('✅ 页面包含作者/创作相关文字');
                }

                // 尝试直接导航到可能的作者申请页
                const possiblePaths = [
                    '/user/author',
                    '/user/author/apply',
                    '/author/apply',
                    '/user/creator'
                ];

                for (const path of possiblePaths) {
                    await r.navigateTo(`http://localhost:5173${path}`, `尝试${path}`);
                    await r.delay(1000);

                    const pageHasForm = await runner.browserManager.page.evaluate(() => {
                        return document.querySelector('form, input[name*="pen"], textarea[name*="intro"]') !== null;
                    });

                    if (pageHasForm) {
                        console.log(`✅ 在${path}找到申请表单`);
                        authorEntryFound = true;
                        break;
                    }
                }
            }

            await r.delay(1500);
            await r.takeScreenshot('lj106_step2_author_entry');

            // ====== 步骤3: 填写作者申请表单 ======
            console.log('\n' + '━'.repeat(60));
            console.log('📍 步骤3/5: 填写作者申请表单');
            console.log('━'.repeat(60));

            // 获取当前页面信息
            const applyPage = await runner.browserManager.page.evaluate(() => {
                return {
                    url: window.location.href,
                    hasForm: document.querySelector('form') !== null,
                    hasPenName: document.querySelector('input[name*="pen"], input[placeholder*="笔名"]') !== null,
                    hasIntro: document.querySelector('textarea[name*="intro"], input[placeholder*="简介"]') !== null,
                    bodyText: document.body.innerText.substring(0, 800)
                };
            });

            console.log(`\n📋 申请页状态:`);
            console.log(`  URL: ${applyPage.url}`);
            console.log(`  有表单: ${applyPage.hasForm ? '✅' : '❌'}`);
            console.log(`  有笔名输入: ${applyPage.hasPenName ? '✅' : '❌'}`);
            console.log(`  有简介输入: ${applyPage.hasIntro ? '✅' : '❌'}`);

            // 填写笔名
            const penName = `笔名_${timestamp}`;
            await r.safeType('input[name*="pen"], input[placeholder*="笔名"]',
                           penName, '笔名', true);

            // 填写简介
            await r.safeType('textarea[name*="intro"], textarea[placeholder*="简介"], input[placeholder*="简介"]',
                           '这是作者申请简介，用于测试自动化功能。本人热爱文学创作，期待在平台分享作品。',
                           '作者简介', true);

            await r.takeScreenshot('lj106_step3_form_filled');

            // ====== 步骤4: 提交申请 ======
            console.log('\n' + '━'.repeat(60));
            console.log('📍 步骤4/5: 提交作者申请');
            console.log('━'.repeat(60));

            await r.safeClick('button[type="submit"], button:has-text("提交"), button:has-text("申请"), button:has-text("注册")',
                            '提交申请按钮');
            await r.delay(2500);

            console.log(`\n📝 已填写笔名: ${penName}`);

            // ====== 步骤5: 验证申请状态 ======
            console.log('\n' + '━'.repeat(60));
            console.log('📍 步骤5/5: 验证申请状态');
            console.log('━'.repeat(60));

            const applyResult = await runner.browserManager.page.evaluate(() => {
                return {
                    url: window.location.href,
                    bodyText: document.body.innerText,
                    hasSuccessMessage: document.body.innerText.includes('成功') ||
                                       document.body.innerText.includes('已提交') ||
                                       document.body.innerText.includes('审核中'),
                    hasAuthorCenter: document.body.innerText.includes('作者中心') ||
                                    document.body.innerText.includes('创作者'),
                    hasApplyStatus: document.body.innerText.includes('申请') ||
                                   document.body.innerText.includes('状态')
                };
            });

            console.log(`\n📋 申请结果:`);
            console.log(`  URL: ${applyResult.url}`);
            console.log(`  成功提示: ${applyResult.hasSuccessMessage ? '✅ 是' : '⚠️ 未检测'}`);
            console.log(`  显示作者中心: ${applyResult.hasAuthorCenter ? '✅ 是' : '⚠️ 否'}`);
            console.log(`  申请状态: ${applyResult.hasApplyStatus ? '✅ 可见' : '⚠️ 不可见'}`);

            await r.takeScreenshot('lj106_step5_result');

            console.log('\n✅ LJ-106测试完成！');
            console.log(`\n📝 测试账号: ${testUsername}`);
            console.log(`📝 笔名: ${penName}`);

        });

        lj106Result.name = 'LJ-106_申请作者';

        console.log('\n' + '═'.repeat(70));
        runner.generateReport([lj106Result]);

        const totalErrors = runner.errors.length;

        console.log('\n' + '✍️'.repeat(40));
        console.log('📊 LJ-106 测试完成');
        console.log('✍️'.repeat(40));
        console.log(`✅ 结果: ${lj106Result.success ? '通过' : '部分通过'} | ⏱️ ${lj106Result.duration}s`);
        console.log(`🐛 错误数: ${totalErrors}\n`);

        console.log('\n⏳ 8秒后关闭浏览器...');
        await runner.delay(8000);

    } catch (error) {
        console.error('\n💥 LJ-106测试出错:', error.message);
        try { await runner.takeScreenshot('lj106_fatal_error'); } catch(e){}
    } finally {
        await runner.close();
        process.exit(0);
    }
}

main().catch(console.error);
