const VisualTestRunner = require('./core/VisualTestRunner.cjs');

async function main() {
    console.log('\n' + '🔧'.repeat(40));
    console.log('🔧   快速验证测试：评论功能修复验证');
    console.log('🔧'.repeat(40));

    const runner = new VisualTestRunner();

    try {
        await runner.initialize();

        console.log('\n⏳ 3秒后开始测试...');
        await runner.delay(3000);

        const result = await runner.runVisualTestFlow('Verify_Comment_Fix', async (r) => {
            r.totalSteps = 10;

            const timestamp = Date.now();
            const testUsername = `verify_${timestamp}`;
            const testPassword = 'Test123456';

            // 步骤1: 注册
            console.log('\n步骤1: 注册新用户');
            await r.navigateTo('http://localhost:5175/register', '注册页');
            await r.delay(1500);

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

            console.log(`\n📝 已注册: ${testUsername}`);

            // 步骤2: 检查登录状态
            console.log('\n步骤2: 检查注册后的状态');
            const afterRegister = await runner.browserManager.page.evaluate(() => {
                return {
                    url: window.location.href,
                    token: localStorage.getItem('token'),
                    user: localStorage.getItem('user')
                };
            });
            console.log(`  URL: ${afterRegister.url}`);
            console.log(`  Token: ${afterRegister.token ? '✅ 存在' : '❌ 不存在'}`);
            console.log(`  User: ${afterRegister.user ? '✅ 存在' : '❌ 不存在'}`);

            // 步骤3: 手动登录（如果注册后没自动登录）
            if (!afterRegister.token) {
                console.log('\n步骤3: 注册后未自动登录，尝试手动登录');

                await r.navigateTo('http://localhost:5175/login', '登录页');
                await r.delay(1500);

                await r.safeType('input[placeholder*="用户名"], input[name="username"]',
                               testUsername, '用户名', true);
                await r.safeType('input[type="password"]',
                               testPassword, '密码', true);
                await r.safeClick('button[type="submit"], button:has-text("登录")', '登录');
                await r.delay(2500);

                console.log(`\n📝 已登录: ${testUsername}`);
            }

            // 步骤4: 再次检查登录状态
            console.log('\n步骤4: 检查登录状态');
            const loginState = await runner.browserManager.page.evaluate(() => {
                return {
                    token: localStorage.getItem('token'),
                    user: localStorage.getItem('user'),
                    userParsed: null
                };
            });
            if (loginState.user) {
                try {
                    loginState.userParsed = JSON.parse(loginState.user);
                } catch (e) {}
            }
            console.log(`  Token存在: ${loginState.token ? '✅' : '❌'}`);
            console.log(`  User存在: ${loginState.user ? '✅' : '❌'}`);
            if (loginState.userParsed) {
                console.log(`  用户名: ${loginState.userParsed.username}`);
                console.log(`  角色: ${loginState.userParsed.role}`);
            }

            // 步骤5: 进入小说详情页
            console.log('\n步骤5: 进入小说详情页');
            await r.navigateTo('http://localhost:5175/novel/1', '小说详情页');
            await r.delay(2500);

            // 步骤6: 检查页面内容
            console.log('\n步骤6: 检查页面元素');
            const pageInfo = await runner.browserManager.page.evaluate(() => {
                return {
                    url: window.location.href,
                    title: document.title,
                    bodyText: document.body.innerText.substring(0, 500),
                    hasNovelTitle: document.body.innerText.includes('斗破苍穹') ||
                                  document.body.innerText.includes('凡人修仙传') ||
                                  document.body.innerText.includes('小说'),
                    hasCommentSection: document.querySelector('.comment-section') !== null ||
                                     document.querySelector('[class*="comment"]') !== null,
                    textareaCount: document.querySelectorAll('textarea').length
                };
            });

            console.log(`  URL: ${pageInfo.url}`);
            console.log(`  有小说标题: ${pageInfo.hasNovelTitle ? '✅' : '❌'}`);
            console.log(`  有评论区域: ${pageInfo.hasCommentSection ? '✅' : '❌'}`);
            console.log(`  textarea数量: ${pageInfo.textareaCount}`);

            // 步骤7: 检查评论输入框状态
            console.log('\n步骤7: 检查评论输入框');
            const commentState = await runner.browserManager.page.evaluate(() => {
                const textarea = document.querySelector('textarea');
                if (!textarea) {
                    return { found: false };
                }
                return {
                    found: true,
                    disabled: textarea.disabled,
                    placeholder: textarea.placeholder
                };
            });

            console.log(`\n📝 评论输入框状态:`);
            console.log(`  找到: ${commentState.found ? '✅' : '❌'}`);
            if (commentState.found) {
                console.log(`  禁用: ${commentState.disabled ? '❌ 是(有问题)' : '✅ 否(正常)'}`);
                console.log(`  占位符: ${commentState.placeholder}`);
            }

            // 截图
            await r.takeScreenshot('verify_comment_fix');

            console.log('\n✅ 验证完成');

        });

        result.name = 'Verify_Comment_Fix';

        console.log('\n' + '═'.repeat(70));
        runner.generateReport([result]);

        console.log('\n' + '🔧'.repeat(40));
        console.log('📊 验证测试完成');
        console.log('🔧'.repeat(40));

        console.log('\n⏳ 5秒后关闭浏览器...');
        await runner.delay(5000);

    } catch (error) {
        console.error('\n💥 验证出错:', error.message);
    } finally {
        await runner.close();
        process.exit(0);
    }
}

main().catch(console.error);
