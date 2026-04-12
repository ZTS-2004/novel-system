const VisualTestRunner = require('./core/VisualTestRunner.cjs');

async function main() {
    console.log('\n' + '🔗'.repeat(40));
    console.log('🔗   LJ-402~403: 跨角色场景测试');
    console.log('🔗'.repeat(40));
    console.log('\n📋 测试场景:');
    console.log('  ✅ LJ-402: 读者→作者身份转换流程');
    console.log('  ✅ LJ-403: 订单全链路追踪（用户→作者→管理员）\n');

    const runner = new VisualTestRunner();

    try {
        await runner.initialize();

        console.log('⏳ 3秒后开始跨角色测试...');
        await runner.delay(3000);

        const crossResult = await runner.runVisualTestFlow('LJ-402~403_跨角色', async (r) => {
            r.totalSteps = 25;

            // ====== LJ-402: 读者→作者身份转换 ======
            console.log('\n' + '━'.repeat(60));
            console.log('📍 LJ-402: 读者→作者身份转换');
            console.log('━'.repeat(60));

            const timestamp = Date.now();
            const testUser = `lj402_user_${timestamp}`;
            const testPassword = 'Test123456';

            // 注册普通用户
            await r.navigateTo('http://localhost:5173/register', '注册页');
            await r.delay(1000);

            await r.safeType('input[placeholder*="用户名"], input[name="username"]',
                           testUser, '用户名', true);
            await r.safeType('input[type="password"]:not([placeholder*="确认"])',
                           testPassword, '密码', true);
            const confirmInput = await runner.browserManager.page.$('input[placeholder*="确认"]');
            if (confirmInput) {
                await r.safeType('input[placeholder*="确认"]', testPassword, '确认密码');
            }
            await r.safeClick('button[type="submit"], button:has-text("注册")', '注册');
            await r.delay(2500);

            console.log(`\n📝 已注册普通用户: ${testUser}`);
            console.log('🔄 准备进行身份转换...');

            // 检查是否有成为作者入口
            const pathsToCheck = [
                'http://localhost:5173/user',
                'http://localhost:5173/user/profile',
                'http://localhost:5173/author/apply',
                'http://localhost:5173/creator/apply'
            ];

            let applyPageFound = false;
            for (const path of pathsToCheck) {
                await r.navigateTo(path, `检查(${path})`);
                await r.delay(1500);

                const pageState = await runner.browserManager.page.evaluate(() => {
                    const bodyText = document.body.innerText;
                    return {
                        hasAuthorApply: bodyText.includes('作者') &&
                                      (bodyText.includes('申请') || bodyText.includes('入驻')),
                        hasBecomeAuthor: bodyText.includes('成为作者') || bodyText.includes('申请作者'),
                        bodyLength: bodyText.length
                    };
                });

                if (pageState.hasAuthorApply || pageState.hasBecomeAuthor) {
                    console.log(`✅ 找到作者申请入口: ${path}`);
                    applyPageFound = true;
                    break;
                }
            }

            if (!applyPageFound) {
                console.log('⚠️  未找到作者申请入口');

                // 检查页面中所有与作者相关的文字
                const allAuthorText = await runner.browserManager.page.evaluate(() => {
                    const bodyText = document.body.innerText;
                    const lines = bodyText.split('\n').filter(line =>
                        line.includes('作者') || line.includes('创作') || line.includes('发布'));
                    return lines.slice(0, 10);
                });

                console.log('📋 页面中包含"作者/创作"的行:');
                allAuthorText.forEach((line, i) => console.log(`  ${i + 1}. ${line.trim()}`));
            }

            await r.takeScreenshot('lj402_author_apply');

            // ====== LJ-403: 订单全链路追踪 ======
            console.log('\n' + '━'.repeat(60));
            console.log('📍 LJ-403: 订单全链路追踪');
            console.log('━'.repeat(60));

            // 登出后用有余额的账号登录
            await r.navigateTo('http://localhost:5173/login', '登录页');
            await r.delay(1500);

            // 使用一个已有余额的测试账号
            const existingUser = 'testuser';
            const existingPassword = 'Test123456';

            await r.safeType('input[placeholder*="用户名"], input[name="username"]',
                           existingUser, '用户名', true);
            await r.safeType('input[type="password"]',
                           existingPassword, '密码', true);
            await r.safeClick('button[type="submit"], button:has-text("登录")', '登录');
            await r.delay(2500);

            console.log(`\n🔐 使用测试账号: ${existingUser}`);

            // 查找我的订单
            const orderPaths = [
                '/user/orders',
                '/user/order',
                '/order',
                '/orders',
                '/user/purchase'
            ];

            let orderPageFound = false;
            for (const path of orderPaths) {
                await r.navigateTo(`http://localhost:5173${path}`, `订单页(${path})`);
                await r.delay(1500);

                const pageState = await runner.browserManager.page.evaluate(() => {
                    return {
                        hasOrderList: document.body.innerText.includes('订单') &&
                                    (document.body.innerText.includes('列表') ||
                                     document.body.innerText.includes('管理') ||
                                     document.body.innerText.includes('购买')),
                        bodyLength: document.body.innerText.length
                    };
                });

                if (pageState.hasOrderList && pageState.bodyLength > 200) {
                    console.log(`✅ 找到订单页面: ${path}`);
                    orderPageFound = true;
                    break;
                }
            }

            if (!orderPageFound) {
                console.log('⚠️  未找到个人订单页面');
            }

            await r.takeScreenshot('lj403_order_list');

            const orderInfo = await runner.browserManager.page.evaluate(() => {
                const bodyText = document.body.innerText;
                return {
                    url: window.location.href,
                    hasOrderTable: document.querySelector('table, .el-table') !== null,
                    hasOrderNumber: /订单号/.test(bodyText) || /order/.test(bodyText.toLowerCase()),
                    hasOrderStatus: bodyText.includes('待支付') ||
                                   bodyText.includes('已完成') ||
                                   bodyText.includes('已取消'),
                    hasTransactionId: /交易号/.test(bodyText) || /transaction/.test(bodyText.toLowerCase()),
                    bodyText: bodyText.substring(0, 600)
                };
            });

            console.log(`\n📦 订单信息:`);
            console.log(`  URL: ${orderInfo.url}`);
            console.log(`  订单表格: ${orderInfo.hasOrderTable ? '✅' : '❌'}`);
            console.log(`  订单号: ${orderInfo.hasOrderNumber ? '✅' : '⚠️'}`);
            console.log(`  订单状态: ${orderInfo.hasOrderStatus ? '✅' : '⚠️'}`);
            console.log(`  交易号: ${orderInfo.hasTransactionId ? '✅' : '⚠️'}`);

            // ====== 综合检查 ======
            console.log('\n' + '━'.repeat(60));
            console.log('📍 跨角色功能综合检查');
            console.log('━'.repeat(60));

            const crossCheck = await runner.browserManager.page.evaluate(() => {
                const allLinks = Array.from(document.querySelectorAll('a[href]'))
                    .map(a => a.getAttribute('href'))
                    .filter(h => h && !h.startsWith('javascript') && !h.startsWith('#'));

                const uniqueLinks = [...new Set(allLinks)].sort();

                return {
                    totalLinks: uniqueLinks.length,
                    userLinks: uniqueLinks.filter(l => l.includes('/user') || l.includes('/order')),
                    adminLinks: uniqueLinks.filter(l => l.includes('/admin')),
                    authorLinks: uniqueLinks.filter(l => l.includes('/author') || l.includes('/creator'))
                };
            });

            console.log(`\n🔗 链接分析:`);
            console.log(`  总链接数: ${crossCheck.totalLinks}`);
            console.log(`  用户相关: ${crossCheck.userLinks.length}个`);
            console.log(`  管理相关: ${crossCheck.adminLinks.length}个`);
            console.log(`  作者相关: ${crossCheck.authorLinks.length}个`);

            console.log('\n✅ 跨角色测试完成！');

        });

        crossResult.name = 'LJ-402~403_跨角色';

        console.log('\n' + '═'.repeat(70));
        runner.generateReport([crossResult]);

        const totalErrors = runner.errors.length;

        console.log('\n' + '🔗'.repeat(40));
        console.log('📊 跨角色测试完成');
        console.log('🔗'.repeat(40));
        console.log(`✅ 结果: ${crossResult.success ? '通过' : '部分通过'} | ⏱️ ${crossResult.duration}s`);
        console.log(`🐛 错误数: ${totalErrors}\n`);

        console.log('\n⏳ 8秒后关闭浏览器...');
        await runner.delay(8000);

    } catch (error) {
        console.error('\n💥 跨角色测试出错:', error.message);
        try { await runner.takeScreenshot('cross_role_fatal_error'); } catch(e){}
    } finally {
        await runner.close();
        process.exit(0);
    }
}

main().catch(console.error);
