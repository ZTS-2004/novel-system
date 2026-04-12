const VisualTestRunner = require('./core/VisualTestRunner.cjs');
const {
    testLoginFlow,
    testHomePageFlow,
    testSearchFlow,
    testNovelDetailFlow,
    testUserCenterFlow
} = require('./tests/VisualFlowTests.cjs');

async function main() {
    console.log('\n' + '🎮'.repeat(40));
    console.log('🎯   小说系统 - 可视化UI自动化测试');
    console.log('🎮'.repeat(40));
    console.log('\n⚠️  重要提示:');
    console.log('  • 测试将在可视化模式下运行（能看到浏览器操作）');
    console.log('  • 每个操作之间有延迟，方便观察');
    console.log('  • 所有错误都会被记录并截图');
    console.log('  • 请确保前端服务已启动 (http://localhost:5173)');
    console.log('  • 请确保后端服务已启动 (http://localhost:8106)\n');
    
    const runner = new VisualTestRunner();
    const testResults = [];
    
    try {
        // 初始化浏览器
        await runner.initialize();
        
        // 等待用户确认开始
        console.log('⏳ 3秒后开始测试...\n');
        await runner.delay(3000);
        
        // ========== 测试1: 登录流程 ==========
        const loginResult = await runner.runVisualTestFlow('登录功能测试', async (r) => {
            await testLoginFlow(r);
        });
        loginResult.name = '登录功能测试';
        testResults.push(loginResult);
        
        if (!loginResult.success) {
            console.log('\n⚠️  登录测试失败，后续测试可能受影响，但继续执行...');
        }
        
        // 等待一下
        await runner.delay(1000);
        
        // ========== 测试2: 首页功能 ==========
        const homeResult = await runner.runVisualTestFlow('首页功能测试', async (r) => {
            await testHomePageFlow(r);
        });
        homeResult.name = '首页功能测试';
        testResults.push(homeResult);
        
        await runner.delay(1000);
        
        // ========== 测试3: 搜索功能 ==========
        const searchResult = await runner.runVisualTestFlow('搜索功能测试', async (r) => {
            await testSearchFlow(r);
        });
        searchResult.name = '搜索功能测试';
        testResults.push(searchResult);
        
        await runner.delay(1000);
        
        // ========== 测试4: 小说详情页 ==========
        const detailResult = await runner.runVisualTestFlow('小说详情页测试', async (r) => {
            await testNovelDetailFlow(r);
        });
        detailResult.name = '小说详情页测试';
        testResults.push(detailResult);
        
        await runner.delay(1000);
        
        // ========== 测试5: 用户中心（如果已登录）==========
        try {
            const userResult = await runner.runVisualTestFlow('用户中心测试', async (r) => {
                await testUserCenterFlow(r);
            });
            userResult.name = '用户中心测试';
            testResults.push(userResult);
        } catch (e) {
            console.log('\n⚠️  用户中心测试跳过（可能未登录）');
            testResults.push({
                name: '用户中心测试',
                success: false,
                duration: 0,
                errors: [{ message: '跳过：可能未登录' }]
            });
        }
        
        // 生成最终报告
        console.log('\n' + '═'.repeat(70));
        runner.generateReport(testResults);
        
        // 统计结果
        const passedTests = testResults.filter(r => r.success).length;
        const failedTests = testResults.filter(r => !r.success).length;
        const totalErrors = runner.errors.length;
        
        console.log('\n' + '🎬'.repeat(40));
        console.log('📊 测试完成统计');
        console.log('🎬'.repeat(40));
        console.log(`✅ 通过测试: ${passedTests}/${testResults.length}`);
        console.log(`❌ 失败测试: ${failedTests}/${testResults.length}`);
        console.log(`🐛 捕获错误: ${totalErrors} 个`);
        console.log(`📸 保存截图: ${runner.screenshots.length} 张`);
        console.log(`📁 截图目录: test/automation/reports/visual-screenshots/`);
        
        if (totalErrors > 0) {
            console.log('\n⚠️  发现问题，请查看上方错误详情和截图！');
        } else {
            console.log('\n🎉 所有测试通过，系统运行正常！');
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
