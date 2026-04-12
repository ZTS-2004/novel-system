const VisualTestRunner = require('./core/VisualTestRunner.cjs');
const {
    testAdminLogin,
    testDashboard,
    testNovelReview,
    testChapterReview,
    testCommentReview,
    testUserManagement,
    testAuthorApplyManagement,
    testOrderManagement,
    testRechargeManagement,
    testNewsManagement,
    testAIConfigManagement,
    testFeedbackManagement,
    testInheritedAuthorFeatures,
    testInheritedUserFeatures,
    testInheritedGuestFeatures,
    testAdminLogout
} = require('./tests/AdminPermissionTests.cjs');

async function main() {
    console.log('\n' + '🔒'.repeat(40));
    console.log('👑   管理员（ADMIN角色）完整权限UI自动化测试');
    console.log('🔒'.repeat(40));
    console.log('\n⚠️  重要提示:');
    console.log('  • 测试管理员角色的所有管理后台功能');
    console.log('  • 共16个测试模块，覆盖仪表盘/审核/用户管理/订单/新闻等');
    console.log('  • 请确保前端服务已启动 (http://localhost:5174)');
    console.log('  • 请确保后端服务已启动 (http://localhost:8107)');
    console.log('\n📋 管理员完整功能测试清单:');
    console.log('  ✅ 1. 管理员登录与身份验证');
    console.log('  ✅ 2. 管理后台仪表盘与数据概览');
    console.log('  ✅ 3. 小说审核功能（通过/拒绝）');
    console.log('  ✅ 4. 章节审核功能');
    console.log('  ✅ 5. 评论审核功能');
    console.log('  ✅ 6. 用户管理（列表/启用禁用/角色修改）');
    console.log('  ✅ 7. 作者申请管理（审批流程）');
    console.log('  ✅ 8. 订单信息管理');
    console.log('  ✅ 9. 充值订单管理');
    console.log('  ✅ 10. 新闻发布管理（CRUD）');
    console.log('  ✅ 11. AI智能配置管理');
    console.log('  ✅ 12. 用户反馈管理（处理回复）');
    console.log('  ✅ 13. 继承AUTHOR权限-创作中心');
    console.log('  ✅ 14. 继承USER权限-个人中心');
    console.log('  ✅ 15. 继承游客权限-公开页面浏览');
    console.log('  ✅ 16. 管理员退出登录\n');

    const runner = new VisualTestRunner();
    const testResults = [];

    try {
        // 初始化浏览器
        await runner.initialize();

        // 等待用户确认开始
        console.log('⏳ 3秒后开始测试...');
        await runner.delay(3000);

        // ========== 测试1: 管理员登录 ==========
        const loginResult = await runner.runVisualTestFlow('管理员登录测试', async (r) => {
            await testAdminLogin(r);
        });
        loginResult.name = '管理员登录测试';
        testResults.push(loginResult);
        await runner.delay(1000);

        // ========== 测试2: 仪表盘 ==========
        const dashboardResult = await runner.runVisualTestFlow('仪表盘测试', async (r) => {
            await testDashboard(r);
        });
        dashboardResult.name = '仪表盘测试';
        testResults.push(dashboardResult);
        await runner.delay(800);

        // ========== 测试3: 小说审核 ==========
        const novelReviewResult = await runner.runVisualTestFlow('小说审核测试', async (r) => {
            await testNovelReview(r);
        });
        novelReviewResult.name = '小说审核测试';
        testResults.push(novelReviewResult);
        await runner.delay(800);

        // ========== 测试4: 章节审核 ==========
        const chapterReviewResult = await runner.runVisualTestFlow('章节审核测试', async (r) => {
            await testChapterReview(r);
        });
        chapterReviewResult.name = '章节审核测试';
        testResults.push(chapterReviewResult);
        await runner.delay(800);

        // ========== 测试5: 评论审核 ==========
        const commentReviewResult = await runner.runVisualTestFlow('评论审核测试', async (r) => {
            await testCommentReview(r);
        });
        commentReviewResult.name = '评论审核测试';
        testResults.push(commentReviewResult);
        await runner.delay(800);

        // ========== 测试6: 用户管理 ==========
        const userMgmtResult = await runner.runVisualTestFlow('用户管理测试', async (r) => {
            await testUserManagement(r);
        });
        userMgmtResult.name = '用户管理测试';
        testResults.push(userMgmtResult);
        await runner.delay(800);

        // ========== 测试7: 作者申请管理 ==========
        const authorApplyResult = await runner.runVisualTestFlow('作者申请管理测试', async (r) => {
            await testAuthorApplyManagement(r);
        });
        authorApplyResult.name = '作者申请管理测试';
        testResults.push(authorApplyResult);
        await runner.delay(800);

        // ========== 测试8: 订单管理 ==========
        const orderResult = await runner.runVisualTestFlow('订单管理测试', async (r) => {
            await testOrderManagement(r);
        });
        orderResult.name = '订单管理测试';
        testResults.push(orderResult);
        await runner.delay(800);

        // ========== 测试9: 充值订单管理 ==========
        const rechargeResult = await runner.runVisualTestFlow('充值订单管理测试', async (r) => {
            await testRechargeManagement(r);
        });
        rechargeResult.name = '充值订单管理测试';
        testResults.push(rechargeResult);
        await runner.delay(800);

        // ========== 测试10: 新闻发布管理 ==========
        const newsResult = await runner.runVisualTestFlow('新闻发布管理测试', async (r) => {
            await testNewsManagement(r);
        });
        newsResult.name = '新闻发布管理测试';
        testResults.push(newsResult);
        await runner.delay(800);

        // ========== 测试11: AI配置管理 ==========
        const aiConfigResult = await runner.runVisualTestFlow('AI配置管理测试', async (r) => {
            await testAIConfigManagement(r);
        });
        aiConfigResult.name = 'AI配置管理测试';
        testResults.push(aiConfigResult);
        await runner.delay(800);

        // ========== 测试12: 用户反馈管理 ==========
        const feedbackResult = await runner.runVisualTestFlow('用户反馈管理测试', async (r) => {
            await testFeedbackManagement(r);
        });
        feedbackResult.name = '用户反馈管理测试';
        testResults.push(feedbackResult);
        await runner.delay(800);

        // ========== 测试13: 继承AUTHOR权限 ==========
        const authorInheritResult = await runner.runVisualTestFlow('继承AUTHOR权限测试', async (r) => {
            await testInheritedAuthorFeatures(r);
        });
        authorInheritResult.name = '继承AUTHOR权限测试';
        testResults.push(authorInheritResult);
        await runner.delay(800);

        // ========== 测试14: 继承USER权限 ==========
        const userInheritResult = await runner.runVisualTestFlow('继承USER权限测试', async (r) => {
            await testInheritedUserFeatures(r);
        });
        userInheritResult.name = '继承USER权限测试';
        testResults.push(userInheritResult);
        await runner.delay(800);

        // ========== 测试15: 继承游客权限 ==========
        const guestInheritResult = await runner.runVisualTestFlow('继承游客权限测试', async (r) => {
            await testInheritedGuestFeatures(r);
        });
        guestInheritResult.name = '继承游客权限测试';
        testResults.push(guestInheritResult);
        await runner.delay(800);

        // ========== 测试16: 退出登录 ==========
        const logoutResult = await runner.runVisualTestFlow('管理员退出登录测试', async (r) => {
            await testAdminLogout(r);
        });
        logoutResult.name = '管理员退出登录测试';
        testResults.push(logoutResult);

        // 生成最终报告
        console.log('\n' + '═'.repeat(70));
        runner.generateReport(testResults);

        // 统计结果
        const passedTests = testResults.filter(r => r.success).length;
        const failedTests = testResults.filter(r => !r.success).length;
        const totalErrors = runner.errors.length;

        console.log('\n' + '🔒'.repeat(40));
        console.log('📊 管理员（ADMIN角色）完整权限测试统计');
        console.log('🔒'.repeat(40));
        console.log(`✅ 通过测试: ${passedTests}/${testResults.length}`);
        console.log(`❌ 失败测试: ${failedTests}/${testResults.length}`);
        console.log(`🐛 捕获错误: ${totalErrors} 个`);
        console.log(`📸 保存截图: ${runner.screenshots.length} 张`);
        console.log(`📁 截图目录: test/automation/reports/visual-screenshots/`);
        console.log('');

        if (totalErrors > 0) {
            console.log('⚠️  发现问题，请查看上方错误详情和截图！');
        } else {
            console.log('🎉 所有测试通过！管理员权限功能正常！');
        }

        console.log('\n💡 提示: 可以在 reports/visual-screenshots/ 目录查看所有截图\n');

        // 保持浏览器打开5秒让用户看最终状态
        console.log('⏳ 5秒后关闭浏览器...');
        await runner.delay(5000);

    } catch (error) {
        console.error('\n❌ 测试执行出错:', error.message);
        console.error(error.stack);

        // 尝试保存错误截图
        try {
            await runner.takeScreenshot('admin_fatal_error');
        } catch (e) {}

    } finally {
        // 关闭浏览器
        await runner.close();

        // 返回退出码
        const hasFailures = testResults.some(r => !r.success);
        process.exit(hasFailures ? 1 : 0);
    }
}

// 运行主函数
main().catch(console.error);
