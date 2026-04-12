const VisualTestRunner = require('./core/VisualTestRunner.cjs');
const {
    testRegister,
    testLogin,
    testUserCenter,
    testUserProfile,
    testLogout,
    testNovelReading,
    testComment,
    testFavorite,
    testRecharge,
    testSearch,
    testRankPages,
    testRestrictedAccess
} = require('./tests/UserPermissionTests.cjs');

async function main() {
    console.log('\n' + '👤'.repeat(40));
    console.log('🔐   普通用户完整权限UI自动化测试');
    console.log('👤'.repeat(40));
    console.log('\n⚠️  重要提示:');
    console.log('  • 测试普通用户（已登录）的所有功能');
    console.log('  • 共12个测试模块，覆盖所有用户功能');
    console.log('  • 请确保前端服务已启动 (http://localhost:5174)');
    console.log('  • 请确保后端服务已启动 (http://localhost:8107)');
    console.log('\n📋 普通用户完整功能测试清单:');
    console.log('  ✅ 1. 注册功能');
    console.log('  ✅ 2. 登录功能（普通用户身份验证）');
    console.log('  ✅ 3. 用户中心（多Tab切换）');
    console.log('  ✅ 4. 个人信息与设置');
    console.log('  ✅ 5. 小说阅读功能');
    console.log('  ✅ 6. 评论系统功能');
    console.log('  ✅ 7. 收藏/书架功能');
    console.log('  ✅ 8. 充值功能');
    console.log('  ✅ 9. 搜索功能');
    console.log('  ✅ 10. 排行榜浏览');
    console.log('  ✅ 11. 受限页面访问验证（作者中心/管理后台）');
    console.log('  ✅ 12. 退出登录\n');

    const runner = new VisualTestRunner();
    const testResults = [];

    try {
        // 初始化浏览器
        await runner.initialize();

        // 等待用户确认开始
        console.log('⏳ 3秒后开始测试...');
        await runner.delay(3000);

        // ========== 测试1: 注册功能 ==========
        const registerResult = await runner.runVisualTestFlow('注册功能测试', async (r) => {
            await testRegister(r);
        });
        registerResult.name = '注册功能测试';
        testResults.push(registerResult);
        await runner.delay(1000);

        // ========== 测试2: 登录 ==========
        const loginResult = await runner.runVisualTestFlow('登录功能测试', async (r) => {
            await testLogin(r);
        });
        loginResult.name = '登录功能测试';
        testResults.push(loginResult);
        await runner.delay(1000);

        // ========== 测试3: 用户中心 ==========
        const userCenterResult = await runner.runVisualTestFlow('用户中心测试', async (r) => {
            await testUserCenter(r);
        });
        userCenterResult.name = '用户中心测试';
        testResults.push(userCenterResult);
        await runner.delay(800);

        // ========== 测试4: 个人信息与设置 ==========
        const profileResult = await runner.runVisualTestFlow('个人信息与设置测试', async (r) => {
            await testUserProfile(r);
        });
        profileResult.name = '个人信息与设置测试';
        testResults.push(profileResult);
        await runner.delay(800);

        // ========== 测试5: 小说阅读 ==========
        const readingResult = await runner.runVisualTestFlow('小说阅读测试', async (r) => {
            await testNovelReading(r);
        });
        readingResult.name = '小说阅读测试';
        testResults.push(readingResult);
        await runner.delay(800);

        // ========== 测试6: 评论功能 ==========
        const commentResult = await runner.runVisualTestFlow('评论功能测试', async (r) => {
            await testComment(r);
        });
        commentResult.name = '评论功能测试';
        testResults.push(commentResult);
        await runner.delay(800);

        // ========== 测试7: 收藏功能 ==========
        const favoriteResult = await runner.runVisualTestFlow('收藏功能测试', async (r) => {
            await testFavorite(r);
        });
        favoriteResult.name = '收藏功能测试';
        testResults.push(favoriteResult);
        await runner.delay(800);

        // ========== 测试8: 充值功能 ==========
        const rechargeResult = await runner.runVisualTestFlow('充值功能测试', async (r) => {
            await testRecharge(r);
        });
        rechargeResult.name = '充值功能测试';
        testResults.push(rechargeResult);
        await runner.delay(800);

        // ========== 测试9: 搜索功能 ==========
        const searchResult = await runner.runVisualTestFlow('搜索功能测试', async (r) => {
            await testSearch(r);
        });
        searchResult.name = '搜索功能测试';
        testResults.push(searchResult);
        await runner.delay(800);

        // ========== 测试10: 排行榜浏览 ==========
        const rankResult = await runner.runVisualTestFlow('排行榜浏览测试', async (r) => {
            await testRankPages(r);
        });
        rankResult.name = '排行榜浏览测试';
        testResults.push(rankResult);
        await runner.delay(800);

        // ========== 测试11: 受限页面访问 ==========
        const restrictedResult = await runner.runVisualTestFlow('受限页面访问测试', async (r) => {
            await testRestrictedAccess(r);
        });
        restrictedResult.name = '受限页面访问测试';
        testResults.push(restrictedResult);
        await runner.delay(800);

        // ========== 测试12: 退出登录 ==========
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

        console.log('\n' + '👤'.repeat(40));
        console.log('📊 普通用户完整权限测试统计');
        console.log('👤'.repeat(40));
        console.log(`✅ 通过测试: ${passedTests}/${testResults.length}`);
        console.log(`❌ 失败测试: ${failedTests}/${testResults.length}`);
        console.log(`🐛 捕获错误: ${totalErrors} 个`);
        console.log(`📸 保存截图: ${runner.screenshots.length} 张`);
        console.log(`📁 截图目录: test/automation/reports/visual-screenshots/`);
        console.log('');

        if (totalErrors > 0) {
            console.log('⚠️  发现问题，请查看上方错误详情和截图！');
        } else {
            console.log('🎉 所有测试通过！普通用户权限功能正常！');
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
