const VisualTestRunner = require('./core/VisualTestRunner.cjs');
const AdminLoginTests = require('./tests/admin/AdminLoginTests.cjs');
const AdminDashboardTests = require('./tests/admin/AdminDashboardTests.cjs');
const AdminNovelTests = require('./tests/admin/AdminNovelTests.cjs');
const { AdminUserTests, AdminOtherTests } = require('./tests/admin/AdminUserAndOtherTests.cjs');

class AdminTestRunner {
    constructor() {
        this.visualRunner = new VisualTestRunner();
        this.testResults = [];
    }

    async initialize() {
        console.log('\n' + '🎬'.repeat(35));
        console.log('🎯   墨韵书阁 - 后台管理系统 UI自动化测试');
        console.log('🎬'.repeat(35));

        await this.visualRunner.initialize();
    }

    async runAllTests() {
        const allResults = [];

        console.log('\n\n');
        console.log('═'.repeat(70));
        console.log('📋 测试模块：管理员登录模块');
        console.log('═'.repeat(70));

        const loginTests = new AdminLoginTests(this.visualRunner);
        const loginResults = await loginTests.runAllTests();
        allResults.push(...loginResults);

        console.log('\n\n');
        console.log('═'.repeat(70));
        console.log('📋 测试模块：数据看板模块');
        console.log('═'.repeat(70));

        const dashboardTests = new AdminDashboardTests(this.visualRunner);
        const dashboardResults = await dashboardTests.runAllTests();
        allResults.push(...dashboardResults);

        console.log('\n\n');
        console.log('═'.repeat(70));
        console.log('📋 测试模块：小说管理模块');
        console.log('═'.repeat(70));

        const novelTests = new AdminNovelTests(this.visualRunner);
        const novelResults = await novelTests.runAllTests();
        allResults.push(...novelResults);

        console.log('\n\n');
        console.log('═'.repeat(70));
        console.log('📋 测试模块：用户管理模块');
        console.log('═'.repeat(70));

        const userTests = new AdminUserTests(this.visualRunner);
        const userResults = await userTests.runAllTests();
        allResults.push(...userResults);

        console.log('\n\n');
        console.log('═'.repeat(70));
        console.log('📋 测试模块：其他管理模块');
        console.log('═'.repeat(70));

        const otherTests = new AdminOtherTests(this.visualRunner);
        const otherResults = await otherTests.runAllTests();
        allResults.push(...otherResults);

        return allResults;
    }

    generateReport(testResults) {
        const passedCount = testResults.filter(r => r.success).length;
        const failedCount = testResults.filter(r => !r.success).length;
        const totalCount = testResults.length;

        console.log('\n\n');
        console.log('╔══════════════════════════════════════════════════════════════════════╗');
        console.log('║                    后台管理系统 - UI自动化测试报告                      ║');
        console.log('╠══════════════════════════════════════════════════════════════════════╣');
        console.log(`║  📊 测试统计：`.padEnd(68) + '║');
        console.log(`║     总测试数: ${totalCount}`.padEnd(68) + '║');
        console.log(`║     ✅ 通过: ${passedCount}`.padEnd(68) + '║');
        console.log(`║     ❌ 失败: ${failedCount}`.padEnd(68) + '║');
        console.log(`║     通过率: ${((passedCount / totalCount) * 100).toFixed(1)}%`.padEnd(68) + '║');
        console.log('╠══════════════════════════════════════════════════════════════════════╣');
        console.log('║  📋 测试结果明细：'.padEnd(68) + '║');

        testResults.forEach((result, index) => {
            const status = result.success ? '✅' : '❌';
            const line = `║  ${index + 1}. ${status} ${result.name}`.padEnd(68) + '║';
            console.log(line);
        });

        const failedResults = testResults.filter(r => !r.success);
        if (failedResults.length > 0) {
            console.log('╠══════════════════════════════════════════════════════════════════════╣');
            console.log('║  ❌ 失败详情：'.padEnd(68) + '║');
            failedResults.forEach((result, index) => {
                const line = `║  ${index + 1}. ${result.name}`.padEnd(68) + '║';
                console.log(line);
                result.errors.forEach(error => {
                    console.log(`║     - ${error}`.padEnd(68) + '║');
                });
            });
        }

        console.log('╚══════════════════════════════════════════════════════════════════════╝');

        return {
            total: totalCount,
            passed: passedCount,
            failed: failedCount,
            passRate: ((passedCount / totalCount) * 100).toFixed(1) + '%',
            results: testResults
        };
    }

    async close() {
        await this.visualRunner.close();
    }
}

async function main() {
    const runner = new AdminTestRunner();

    try {
        await runner.initialize();

        const testResults = await runner.runAllTests();

        runner.generateReport(testResults);

    } catch (error) {
        console.error('❌ 测试执行失败:', error);
    } finally {
        await runner.close();
        console.log('\n👋 测试完成，浏览器已关闭');
        process.exit(0);
    }
}

if (require.main === module) {
    main();
}

module.exports = AdminTestRunner;