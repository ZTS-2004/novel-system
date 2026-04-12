const VisualTestRunner = require('./core/VisualTestRunner.cjs');
const {
    testAuthorLogin,
    testAuthorCenter,
    testMyNovels,
    testCreateNovel,
    testChapterManagement,
    testPublishControl,
    testAuthorStats,
    testAuthorIncome,
    testInheritedFeatures_Novels,
    testInheritedFeatures_UserCenter,
    testRestrictedAccess_Admin,
    testCommentAndInteraction,
    testLogout
} = require('./tests/AuthorPermissionTests.cjs');

async function main() {
    console.log('\n' + '✍️'.repeat(40));
    console.log('🔐   作者（AUTHOR角色）完整权限UI自动化测试');
    console.log('✍️'.repeat(40));
    console.log('\n⚠️  重要提示:');
    console.log('  • 测试作者角色的所有创作管理功能');
    console.log('  • 共13个测试模块，覆盖创作全流程');
    console.log('  • 请确保前端服务已启动 (http://localhost:5174)');
    console.log('  • 请确保后端服务已启动 (http://localhost:8107)');
    console.log('\n📋 作者完整功能测试清单:');
    console.log('  ✅ 1. 作者登录与身份验证');
    console.log('  ✅ 2. 作者中心访问与概览');
    console.log('  ✅ 3. 我的作品列表管理');
    console.log('  ✅ 4. 创建新小说（表单填写）');
    console.log('  ✅ 5. 章节管理功能');
    console.log('  ✅ 6. 发布控制（上架/下架）');
    console.log('  ✅ 7. 创作数据统计');
    console.log('  ✅ 8. 收入管理与提现');
    console.log('  ✅ 9. 继承功能-小说浏览（公开+USER权限）');
    console.log('  ✅ 10. 继承功能-个人中心（USER权限）');
    console.log('  ✅ 11. 受限页面验证-管理后台');
    console.log('  ✅ 12. 评论与互动功能（USER权限继承）');
    console.log('  ✅ 13. 退出登录\n');

    const runner = new VisualTestRunner();
    const testResults = [];

    try {
        // 初始化浏览器
        await runner.initialize();

        // 等待用户确认开始
        console.log('⏳ 3秒后开始测试...');
        await runner.delay(3000);

        // ========== 测试1: 作者登录 ==========
        const loginResult = await runner.runVisualTestFlow('作者登录测试', async (r) => {
            await testAuthorLogin(r);
        });
        loginResult.name = '作者登录测试';
        testResults.push(loginResult);
        await runner.delay(1000);

        // ========== 测试2: 作者中心 ==========
        const centerResult = await runner.runVisualTestFlow('作者中心测试', async (r) => {
            await testAuthorCenter(r);
        });
        centerResult.name = '作者中心测试';
        testResults.push(centerResult);
        await runner.delay(800);

        // ========== 测试3: 我的作品列表 ==========
        const novelsResult = await runner.runVisualTestFlow('我的作品列表测试', async (r) => {
            await testMyNovels(r);
        });
        novelsResult.name = '我的作品列表测试';
        testResults.push(novelsResult);
        await runner.delay(800);

        // ========== 测试4: 创建新小说 ==========
        const createResult = await runner.runVisualTestFlow('创建新小说测试', async (r) => {
            await testCreateNovel(r);
        });
        createResult.name = '创建新小说测试';
        testResults.push(createResult);
        await runner.delay(800);

        // ========== 测试5: 章节管理 ==========
        const chapterResult = await runner.runVisualTestFlow('章节管理测试', async (r) => {
            await testChapterManagement(r);
        });
        chapterResult.name = '章节管理测试';
        testResults.push(chapterResult);
        await runner.delay(800);

        // ========== 测试6: 发布控制 ==========
        const publishResult = await runner.runVisualTestFlow('发布控制测试', async (r) => {
            await testPublishControl(r);
        });
        publishResult.name = '发布控制测试';
        testResults.push(publishResult);
        await runner.delay(800);

        // ========== 测试7: 数据统计 ==========
        const statsResult = await runner.runVisualTestFlow('数据统计测试', async (r) => {
            await testAuthorStats(r);
        });
        statsResult.name = '数据统计测试';
        testResults.push(statsResult);
        await runner.delay(800);

        // ========== 测试8: 收入管理 ==========
        const incomeResult = await runner.runVisualTestFlow('收入管理测试', async (r) => {
            await testAuthorIncome(r);
        });
        incomeResult.name = '收入管理测试';
        testResults.push(incomeResult);
        await runner.delay(800);

        // ========== 测试9: 继承功能-小说浏览 ==========
        const novelBrowseResult = await runner.runVisualTestFlow('继承功能-小说浏览测试', async (r) => {
            await testInheritedFeatures_Novels(r);
        });
        novelBrowseResult.name = '继承功能-小说浏览测试';
        testResults.push(novelBrowseResult);
        await runner.delay(800);

        // ========== 测试10: 继承功能-个人中心 ==========
        const userCenterResult = await runner.runVisualTestFlow('继承功能-个人中心测试', async (r) => {
            await testInheritedFeatures_UserCenter(r);
        });
        userCenterResult.name = '继承功能-个人中心测试';
        testResults.push(userCenterResult);
        await runner.delay(800);

        // ========== 测试11: 受限页面-管理后台 ==========
        const restrictedResult = await runner.runVisualTestFlow('受限页面-管理后台测试', async (r) => {
            await testRestrictedAccess_Admin(r);
        });
        restrictedResult.name = '受限页面-管理后台测试';
        testResults.push(restrictedResult);
        await runner.delay(800);

        // ========== 测试12: 评论与互动 ==========
        const commentResult = await runner.runVisualTestFlow('评论与互动功能测试', async (r) => {
            await testCommentAndInteraction(r);
        });
        commentResult.name = '评论与互动功能测试';
        testResults.push(commentResult);
        await runner.delay(800);

        // ========== 测试13: 退出登录 ==========
        const logoutResult = await runner.runVisualTestFlow('退出登录测试', async (r) => {
            await testLogout(r);
        });
        logoutResult.name = '退出登录测试';
        testResults.push(logoutResult);

        // 生成最终报告
        console.log('\n' + '═'.repeat(70));
        runner.generateReport(testResults);

        // 统计结果
        const passedTests = testResults.filter(r => r.success).length;
        const failedTests = testResults.filter(r => !r.success).length;
        const totalErrors = runner.errors.length;

        console.log('\n' + '✍️'.repeat(40));
        console.log('📊 作者（AUTHOR角色）完整权限测试统计');
        console.log('✍️'.repeat(40));
        console.log(`✅ 通过测试: ${passedTests}/${testResults.length}`);
        console.log(`❌ 失败测试: ${failedTests}/${testResults.length}`);
        console.log(`🐛 捕获错误: ${totalErrors} 个`);
        console.log(`📸 保存截图: ${runner.screenshots.length} 张`);
        console.log(`📁 截图目录: test/automation/reports/visual-screenshots/`);
        console.log('');

        if (totalErrors > 0) {
            console.log('⚠️  发现问题，请查看上方错误详情和截图！');
        } else {
            console.log('🎉 所有测试通过！作者权限功能正常！');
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
            await runner.takeScreenshot('fatal_error');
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
