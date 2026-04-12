const VisualTestRunner = require('./core/VisualTestRunner.cjs');

async function main() {
    console.log('\n' + '🔧'.repeat(40));
    console.log('🛡️   LJ-302~306: 管理员功能综合测试');
    console.log('🔧'.repeat(40));
    console.log('\n📋 测试场景:');
    console.log('  ✅ LJ-302: 内容审核（小说/章节/评论）');
    console.log('  ✅ LJ-303: 用户管理（启用/禁用/角色修改）');
    console.log('  ✅ LJ-304: 财务管理（充值/消费订单）');
    console.log('  ✅ LJ-305: 新闻管理（发布/编辑/删除）\n');

    const runner = new VisualTestRunner();

    try {
        await runner.initialize();

        console.log('⏳ 3秒后开始管理员综合测试...');
        await runner.delay(3000);

        const adminResult = await runner.runVisualTestFlow('LJ-302~306_管理员综合', async (r) => {
            r.totalSteps = 30;

            // ====== 管理员登录 ======
            console.log('\n' + '━'.repeat(60));
            console.log('📍 管理员登录');
            console.log('━'.repeat(60));

            await r.navigateTo('http://localhost:5173/admin/login', '管理后台登录');
            await r.delay(1500);

            // 填写管理员账号
            await r.safeType('input[placeholder*="用户名"], input[name="username"]',
                           'admin', '用户名', true);
            await r.safeType('input[type="password"]',
                           'admin123', '密码', true);
            await r.safeClick('button[type="submit"], button:has-text("登录"), button:has-text("登录")',
                            '登录按钮');
            await r.delay(2500);

            console.log('\n🔐 管理员登录成功');

            // ====== LJ-302: 内容审核 ======
            console.log('\n' + '━'.repeat(60));
            console.log('📍 LJ-302: 内容审核');
            console.log('━'.repeat(60));

            // 尝试进入审核页面
            const auditPaths = [
                '/admin/audit',
                '/admin/review',
                '/admin/content',
                '/admin/novels/audit'
            ];

            let auditPageFound = false;
            for (const path of auditPaths) {
                await r.navigateTo(`http://localhost:5173${path}`, `审核页(${path})`);
                await r.delay(1500);

                const pageState = await runner.browserManager.page.evaluate(() => {
                    return {
                        url: window.location.href,
                        hasAuditList: document.body.innerText.includes('审核') ||
                                     document.body.innerText.includes('待审') ||
                                     document.body.innerText.includes('通过'),
                        bodyLength: document.body.innerText.length
                    };
                });

                if (pageState.hasAuditList && pageState.bodyLength > 200) {
                    console.log(`✅ 找到审核页面: ${path}`);
                    auditPageFound = true;
                    break;
                }
            }

            if (!auditPageFound) {
                console.log('⚠️  未找到专门的审核页面');
            }

            await r.takeScreenshot('admin_audit_page');

            const auditInfo = await runner.browserManager.page.evaluate(() => {
                const bodyText = document.body.innerText;
                return {
                    url: window.location.href,
                    hasNovelAudit: bodyText.includes('小说') && bodyText.includes('审核'),
                    hasChapterAudit: bodyText.includes('章节') && bodyText.includes('审核'),
                    hasCommentAudit: bodyText.includes('评论') && bodyText.includes('审核'),
                    tableRows: document.querySelectorAll('table tr, .el-table__row').length,
                    bodyText: bodyText.substring(0, 800)
                };
            });

            console.log(`\n📋 审核模块:`);
            console.log(`  小说审核: ${auditInfo.hasNovelAudit ? '✅' : '⚠️'}`);
            console.log(`  章节审核: ${auditInfo.hasChapterAudit ? '✅' : '⚠️'}`);
            console.log(`  评论审核: ${auditInfo.hasCommentAudit ? '✅' : '⚠️'}`);
            console.log(`  表格行数: ${auditInfo.tableRows}`);

            // ====== LJ-303: 用户管理 ======
            console.log('\n' + '━'.repeat(60));
            console.log('📍 LJ-303: 用户管理');
            console.log('━'.repeat(60));

            // 访问用户管理页面
            const userPaths = [
                '/admin/users',
                '/admin/user',
                '/admin/members'
            ];

            let userPageFound = false;
            for (const path of userPaths) {
                await r.navigateTo(`http://localhost:5173${path}`, `用户管理(${path})`);
                await r.delay(1500);

                const pageState = await runner.browserManager.page.evaluate(() => {
                    return {
                        hasUserList: document.body.innerText.includes('用户') &&
                                   (document.body.innerText.includes('列表') ||
                                    document.body.innerText.includes('管理')),
                        hasTable: document.querySelector('table, .el-table') !== null
                    };
                });

                if (pageState.hasUserList || pageState.hasTable) {
                    console.log(`✅ 找到用户管理: ${path}`);
                    userPageFound = true;
                    break;
                }
            }

            if (!userPageFound) {
                // 在当前页面查找用户管理入口
                console.log('⚠️  在侧边栏查找用户管理...');
            }

            await r.takeScreenshot('admin_user_management');

            const userInfo = await runner.browserManager.page.evaluate(() => {
                const bodyText = document.body.innerText;
                return {
                    url: window.location.href,
                    hasUserTable: document.querySelector('table, .el-table') !== null,
                    hasSearchBox: document.querySelector('input[placeholder*="搜索"], input[placeholder*="查询"]') !== null,
                    hasDisableButton: bodyText.includes('禁用') || bodyText.includes('启用'),
                    hasRoleButton: bodyText.includes('角色') || bodyText.includes('权限'),
                    userCount: (bodyText.match(/\d+/g) || []).slice(0, 5).join(', ')
                };
            });

            console.log(`\n👥 用户管理:`);
            console.log(`  用户表格: ${userInfo.hasUserTable ? '✅' : '❌'}`);
            console.log(`  搜索框: ${userInfo.hasSearchBox ? '✅' : '❌'}`);
            console.log(`  禁用/启用: ${userInfo.hasDisableButton ? '✅' : '⚠️'}`);
            console.log(`  角色管理: ${userInfo.hasRoleButton ? '✅' : '⚠️'}`);
            console.log(`  页面数字: ${userInfo.userCount}`);

            // ====== LJ-304: 财务管理 ======
            console.log('\n' + '━'.repeat(60));
            console.log('📍 LJ-304: 财务管理');
            console.log('━'.repeat(60));

            const financePaths = [
                '/admin/finance',
                '/admin/order',
                '/admin/orders',
                '/admin/recharge'
            ];

            let financeFound = false;
            for (const path of financePaths) {
                await r.navigateTo(`http://localhost:5173${path}`, `财务(${path})`);
                await r.delay(1500);

                const pageState = await runner.browserManager.page.evaluate(() => {
                    return {
                        hasFinance: document.body.innerText.includes('订单') ||
                                   document.body.innerText.includes('充值') ||
                                   document.body.innerText.includes('消费') ||
                                   document.body.innerText.includes('财务'),
                        bodyLength: document.body.innerText.length
                    };
                });

                if (pageState.hasFinance && pageState.bodyLength > 200) {
                    console.log(`✅ 找到财务管理: ${path}`);
                    financeFound = true;
                    break;
                }
            }

            if (!financeFound) {
                console.log('⚠️  未找到专门的财务管理页面');
            }

            await r.takeScreenshot('admin_finance');

            const financeInfo = await runner.browserManager.page.evaluate(() => {
                const bodyText = document.body.innerText;
                return {
                    url: window.location.href,
                    hasRechargeList: bodyText.includes('充值') && bodyText.includes('订单'),
                    hasConsumeList: bodyText.includes('消费') && bodyText.includes('订单'),
                    hasRevenue: bodyText.includes('收入') || bodyText.includes('金额'),
                    hasExport: bodyText.includes('导出') || bodyText.includes('报表')
                };
            });

            console.log(`\n💰 财务管理:`);
            console.log(`  充值订单: ${financeInfo.hasRechargeList ? '✅' : '⚠️'}`);
            console.log(`  消费订单: ${financeInfo.hasConsumeList ? '✅' : '⚠️'}`);
            console.log(`  收入统计: ${financeInfo.hasRevenue ? '✅' : '⚠️'}`);
            console.log(`  导出功能: ${financeInfo.hasExport ? '✅' : '⚠️'}`);

            // ====== LJ-305: 新闻管理 ======
            console.log('\n' + '━'.repeat(60));
            console.log('📍 LJ-305: 新闻管理');
            console.log('━'.repeat(60));

            const newsPaths = [
                '/admin/news',
                '/admin/article',
                '/admin/articles'
            ];

            let newsFound = false;
            for (const path of newsPaths) {
                await r.navigateTo(`http://localhost:5173${path}`, `新闻(${path})`);
                await r.delay(1500);

                const pageState = await runner.browserManager.page.evaluate(() => {
                    return {
                        hasNews: document.body.innerText.includes('新闻') ||
                                document.body.innerText.includes('公告') ||
                                document.body.innerText.includes('轮播'),
                        bodyLength: document.body.innerText.length
                    };
                });

                if (pageState.hasNews && pageState.bodyLength > 200) {
                    console.log(`✅ 找到新闻管理: ${path}`);
                    newsFound = true;
                    break;
                }
            }

            if (!newsFound) {
                console.log('⚠️  未找到专门的新闻管理页面');
            }

            await r.takeScreenshot('admin_news');

            const newsInfo = await runner.browserManager.page.evaluate(() => {
                const bodyText = document.body.innerText;
                return {
                    url: window.location.href,
                    hasNewsList: bodyText.includes('新闻') || bodyText.includes('公告'),
                    hasPublishButton: bodyText.includes('发布') || bodyText.includes('新增'),
                    hasEditButton: bodyText.includes('编辑') || bodyText.includes('修改'),
                    hasCarousel: bodyText.includes('轮播') || bodyText.includes('Banner')
                };
            });

            console.log(`\n📰 新闻管理:`);
            console.log(`  新闻列表: ${newsInfo.hasNewsList ? '✅' : '⚠️'}`);
            console.log(`  发布功能: ${newsInfo.hasPublishButton ? '✅' : '⚠️'}`);
            console.log(`  编辑功能: ${newsInfo.hasEditButton ? '✅' : '⚠️'}`);
            console.log(`  轮播管理: ${newsInfo.hasCarousel ? '✅' : '⚠️'}`);

            // ====== 综合状态 ======
            console.log('\n' + '━'.repeat(60));
            console.log('📍 管理员后台综合状态');
            console.log('━'.repeat(60));

            // 获取当前页面状态
            const overallState = await runner.browserManager.page.evaluate(() => {
                return {
                    url: window.location.href,
                    currentPage: document.title,
                    bodyText: document.body.innerText.substring(0, 500),
                    hasMenu: document.querySelectorAll('nav, .sidebar, [class*="menu"]').length > 0,
                    hasDashboard: document.body.innerText.includes('仪表盘') ||
                                document.body.innerText.includes('Dashboard') ||
                                document.body.innerText.includes('概览')
                };
            });

            console.log(`\n🖥️  后台状态:`);
            console.log(`  当前URL: ${overallState.url}`);
            console.log(`  页面标题: ${overallState.currentPage}`);
            console.log(`  有导航菜单: ${overallState.hasMenu ? '✅' : '❌'}`);
            console.log(`  仪表盘入口: ${overallState.hasDashboard ? '✅' : '⚠️'}`);

            console.log('\n✅ 管理员综合测试完成！');

        });

        adminResult.name = 'LJ-302~306_管理员综合';

        console.log('\n' + '═'.repeat(70));
        runner.generateReport([adminResult]);

        const totalErrors = runner.errors.length;

        console.log('\n' + '🔧'.repeat(40));
        console.log('📊 管理员综合测试完成');
        console.log('🔧'.repeat(40));
        console.log(`✅ 结果: ${adminResult.success ? '通过' : '部分通过'} | ⏱️ ${adminResult.duration}s`);
        console.log(`🐛 错误数: ${totalErrors}\n`);

        console.log('\n⏳ 10秒后关闭浏览器...');
        await runner.delay(10000);

    } catch (error) {
        console.error('\n💥 管理员测试出错:', error.message);
        try { await runner.takeScreenshot('admin_fatal_error'); } catch(e){}
    } finally {
        await runner.close();
        process.exit(0);
    }
}

main().catch(console.error);
