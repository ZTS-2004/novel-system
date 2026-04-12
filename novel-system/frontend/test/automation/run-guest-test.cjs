const VisualTestRunner = require('./core/VisualTestRunner.cjs');
const {
    testHomePageGuest,
    testSearchGuest,
    testNovelDetailGuest,
    testRankPageGuest,
    testLoginPageGuest,
    testRestrictedPagesGuest,
    testNewsGuest
} = require('./tests/GuestPermissionTests.cjs');

async function main() {
    console.log('\n' + '🔓'.repeat(40));
    console.log('🔐   游客权限UI自动化测试');
    console.log('🔓'.repeat(40));
    console.log('\n⚠️  重要提示:');
    console.log('  • 测试游客（未登录）用户可以访问的功能');
    console.log('  • 会测试访问受限制页面时的行为');
    console.log('  • 每个操作之间有延迟，方便观察');
    console.log('  • 请确保前端服务已启动 (http://localhost:5173)');
    console.log('  • 请确保后端服务已启动 (http://localhost:8106)');
    console.log('\n📋 游客可测试的功能:');
    console.log('  ✅ 首页浏览（轮播图、分类导航）');
    console.log('  ✅ 搜索小说');
    console.log('  ✅ 查看小说详情（部分内容受限）');
    console.log('  ✅ 浏览排行榜');
    console.log('  ✅ 访问登录/注册页面');
    console.log('  ✅ 尝试访问受限制页面\n');

    const runner = new VisualTestRunner();
    const testResults = [];

    try {
        // 初始化浏览器
        await runner.initialize();

        // 等待用户确认开始
        console.log('⏳ 3秒后开始测试...');
        await runner.delay(3000);

        // ========== 测试1: 首页浏览 ==========
        const homeResult = await runner.runVisualTestFlow('首页浏览测试', async (r) => {
            await testHomePageGuest(r);
        });
        homeResult.name = '首页浏览测试';
        testResults.push(homeResult);
        await runner.delay(800);

        // ========== 测试2: 小说搜索 ==========
        const searchResult = await runner.runVisualTestFlow('小说搜索测试', async (r) => {
            await testSearchGuest(r);
        });
        searchResult.name = '小说搜索测试';
        testResults.push(searchResult);
        await runner.delay(800);

        // ========== 测试3: 小说详情页 ==========
        const novelResult = await runner.runVisualTestFlow('小说详情页测试', async (r) => {
            await testNovelDetailGuest(r);
        });
        novelResult.name = '小说详情页测试';
        testResults.push(novelResult);
        await runner.delay(800);

        // ========== 测试4: 排行榜浏览 ==========
        const rankResult = await runner.runVisualTestFlow('排行榜浏览测试', async (r) => {
            await testRankPageGuest(r);
        });
        rankResult.name = '排行榜浏览测试';
        testResults.push(rankResult);
        await runner.delay(800);

        // ========== 测试5: 登录页访问 ==========
        const loginResult = await runner.runVisualTestFlow('登录页访问测试', async (r) => {
            await testLoginPageGuest(r);
        });
        loginResult.name = '登录页访问测试';
        testResults.push(loginResult);
        await runner.delay(800);

        // ========== 测试6: 受限制页面访问 ==========
        const restrictedResult = await runner.runVisualTestFlow('受限制页面访问测试', async (r) => {
            await testRestrictedPagesGuest(r);
        });
        restrictedResult.name = '受限制页面访问测试';
        testResults.push(restrictedResult);
        await runner.delay(800);

        // ========== 测试7: 新闻公告浏览 ==========
        const newsResult = await runner.runVisualTestFlow('新闻公告浏览测试', async (r) => {
            await testNewsGuest(r);
        });
        newsResult.name = '新闻公告浏览测试';
        testResults.push(newsResult);

        // 生成最终报告
        console.log('\n' + '═'.repeat(70));
        runner.generateReport(testResults);

        // 统计结果
        const passedTests = testResults.filter(r => r.success).length;
        const failedTests = testResults.filter(r => !r.success).length;
        const totalErrors = runner.errors.length;

        console.log('\n' + '🔓'.repeat(40));
        console.log('📊 游客权限测试完成统计');
        console.log('🔓'.repeat(40));
        console.log(`✅ 通过测试: ${passedTests}/${testResults.length}`);
        console.log(`❌ 失败测试: ${failedTests}/${testResults.length}`);
        console.log(`🐛 捕获错误: ${totalErrors} 个`);
        console.log(`📸 保存截图: ${runner.screenshots.length} 张`);
        console.log(`📁 截图目录: test/automation/reports/visual-screenshots/`);
        console.log('');

        if (totalErrors > 0) {
            console.log('⚠️  发现问题，请查看上方错误详情和截图！');
        } else {
            console.log('🎉 所有测试通过！游客权限功能正常！');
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
