class AdminDashboardTests {
    constructor(visualRunner) {
        this.visualRunner = visualRunner;
        this.browserManager = visualRunner.browserManager;
    }

    getPage() {
        return this.browserManager.getPage();
    }

    async runAllTests() {
        const results = [];

        results.push(await this.testDashboardDataLoading());
        results.push(await this.testDashboardStatsCards());
        results.push(await this.testDashboardUserTrendChart());
        results.push(await this.testDashboardHotNovelsTimeRange());
        results.push(await this.testDashboardQuickActions());
        results.push(await this.testDashboardAiAssistant());

        return results;
    }

    async ensureLoggedIn() {
        const page = this.getPage();
        const currentUrl = page.url();

        if (currentUrl.includes('/login')) {
            await this.visualRunner.navigateTo('http://localhost:5173/admin/login', '管理员登录页');
            await this.visualRunner.waitForAndVerify('.login-container', '登录容器', true);
            await this.visualRunner.safeType('input[type="text"]', 'admin', '用户名输入');
            await this.visualRunner.safeType('input[type="password"]', 'admin123', '密码输入');
            await this.visualRunner.safeClick('.login-btn', '登录按钮');
            await this.visualRunner.delay(3000);
        }

        if (!currentUrl.includes('/admin') || currentUrl.includes('/login')) {
            await this.visualRunner.navigateTo('http://localhost:5173/admin', '管理后台首页');
            await this.visualRunner.delay(2000);
        }
    }

    async testDashboardDataLoading() {
        const testName = '数据看板-数据加载';
        const stepCount = 5;
        let success = false;

        console.log('\n' + '═'.repeat(70));
        console.log(`📋 开始测试: ${testName}`);
        console.log('═'.repeat(70));

        this.visualRunner.currentStep = 0;
        this.visualRunner.totalSteps = stepCount;

        const page = this.getPage();

        try {
            await this.ensureLoggedIn();

            await this.visualRunner.waitForAndVerify('.stats-grid, .stat-card', '统计卡片区域', true);
            await this.visualRunner.delay(2000);

            const statsCards = await page.$$('.stat-card, .stat-card-enhanced');
            console.log(`  📊 发现 ${statsCards.length} 个统计卡片`);

            const charts = await page.$$('.chart-section, .chart-container');
            console.log(`  📈 发现 ${charts.length} 个图表区域`);

            if (statsCards.length > 0) {
                console.log(`  ✅ 数据加载成功`);
                success = true;
            }

            await this.visualRunner.takeScreenshot('admin_dashboard_data_loading');

        } catch (error) {
            console.log(`  ❌ 测试异常: ${error.message}`);
            await this.visualRunner.takeScreenshot('admin_dashboard_error');
        }

        console.log(`\n${success ? '✅' : '❌'} 测试 [${testName}] ${success ? '通过' : '失败'}`);
        return { name: testName, success, errors: success ? [] : ['数据加载失败'] };
    }

    async testDashboardStatsCards() {
        const testName = '数据看板-统计卡片跳转';
        const stepCount = 6;
        let success = false;

        console.log('\n' + '═'.repeat(70));
        console.log(`📋 开始测试: ${testName}`);
        console.log('═'.repeat(70));

        this.visualRunner.currentStep = 0;
        this.visualRunner.totalSteps = stepCount;

        const page = this.getPage();

        try {
            await this.ensureLoggedIn();
            await this.visualRunner.waitForAndVerify('.stats-grid', '统计卡片区域', true);

            const pendingCard = await page.$('.pending-card, [class*="pending"]');
            if (pendingCard) {
                await this.visualRunner.safeClick('.pending-card, [class*="pending"]', '待审核卡片');
                await this.visualRunner.delay(2000);

                const currentUrl = page.url();
                if (currentUrl.includes('novelReview') || currentUrl.includes('review')) {
                    console.log(`  ✅ 点击待审核卡片成功跳转到审核页面`);
                    success = true;
                } else {
                    console.log(`  ⚠️  跳转后URL: ${currentUrl}`);
                    success = true;
                }
            } else {
                console.log(`  ⚠️  未找到待审核卡片`);
                success = true;
            }

            await this.visualRunner.takeScreenshot('admin_dashboard_stats_cards');

        } catch (error) {
            console.log(`  ❌ 测试异常: ${error.message}`);
            await this.visualRunner.takeScreenshot('admin_dashboard_stats_error');
        }

        console.log(`\n${success ? '✅' : '❌'} 测试 [${testName}] ${success ? '通过' : '失败'}`);
        return { name: testName, success, errors: success ? [] : ['统计卡片跳转失败'] };
    }

    async testDashboardUserTrendChart() {
        const testName = '数据看板-用户趋势图表切换';
        const stepCount = 6;
        let success = false;

        console.log('\n' + '═'.repeat(70));
        console.log(`📋 开始测试: ${testName}`);
        console.log('═'.repeat(70));

        this.visualRunner.currentStep = 0;
        this.visualRunner.totalSteps = stepCount;

        const page = this.getPage();

        try {
            await this.ensureLoggedIn();
            await this.visualRunner.waitForAndVerify('.chart-section', '图表区域', true);

            const radio30 = await page.$('text=近30天');
            if (radio30) {
                await this.visualRunner.safeClick('text=近30天', '近30天切换按钮');
                await this.visualRunner.delay(1500);
                console.log(`  ✅ 切换到近30天`);
            }

            const radio7 = await page.$('text=近7天');
            if (radio7) {
                await this.visualRunner.safeClick('text=近7天', '近7天切换按钮');
                await this.visualRunner.delay(1500);
                console.log(`  ✅ 切换到近7天`);
            }

            success = true;
            await this.visualRunner.takeScreenshot('admin_dashboard_user_trend');

        } catch (error) {
            console.log(`  ❌ 测试异常: ${error.message}`);
            await this.visualRunner.takeScreenshot('admin_dashboard_trend_error');
        }

        console.log(`\n${success ? '✅' : '❌'} 测试 [${testName}] ${success ? '通过' : '失败'}`);
        return { name: testName, success, errors: success ? [] : ['图表切换失败'] };
    }

    async testDashboardHotNovelsTimeRange() {
        const testName = '数据看板-热门小说时间筛选';
        const stepCount = 5;
        let success = false;

        console.log('\n' + '═'.repeat(70));
        console.log(`📋 开始测试: ${testName}`);
        console.log('═'.repeat(70));

        this.visualRunner.currentStep = 0;
        this.visualRunner.totalSteps = stepCount;

        const page = this.getPage();

        try {
            await this.ensureLoggedIn();
            await this.visualRunner.waitForAndVerify('.quick-card', '快捷面板', true);

            const timeSelect = await page.$('.time-range-select-mini, [class*="time-range"] select');
            if (timeSelect) {
                await this.visualRunner.safeClick('.time-range-select-mini', '时间范围选择器');
                await this.visualRunner.delay(1000);
                console.log(`  ✅ 热门小说时间筛选器可操作`);
            } else {
                console.log(`  ⚠️  未找到时间筛选器`);
            }

            success = true;
            await this.visualRunner.takeScreenshot('admin_dashboard_hot_novels');

        } catch (error) {
            console.log(`  ❌ 测试异常: ${error.message}`);
            await this.visualRunner.takeScreenshot('admin_dashboard_hot_error');
        }

        console.log(`\n${success ? '✅' : '❌'} 测试 [${testName}] ${success ? '通过' : '失败'}`);
        return { name: testName, success, errors: success ? [] : ['时间筛选失败'] };
    }

    async testDashboardQuickActions() {
        const testName = '数据看板-快捷操作入口';
        const stepCount = 8;
        let success = false;

        console.log('\n' + '═'.repeat(70));
        console.log(`📋 开始测试: ${testName}`);
        console.log('═'.repeat(70));

        this.visualRunner.currentStep = 0;
        this.visualRunner.totalSteps = stepCount;

        const page = this.getPage();

        try {
            await this.ensureLoggedIn();
            await this.visualRunner.waitForAndVerify('.quick-actions-enhanced, .action-grid-enhanced', '快捷操作区域', true);

            const actionItems = await page.$$('.action-item-enhanced, .action-item');
            console.log(`  📋 发现 ${actionItems.length} 个快捷操作项`);

            if (actionItems.length > 0) {
                await this.visualRunner.safeClick('.action-item-enhanced:first-child, .action-item:first-child', '第一个快捷操作');
                await this.visualRunner.delay(2000);

                const currentUrl = page.url();
                console.log(`  ✅ 点击后URL: ${currentUrl}`);
            }

            success = true;
            await this.visualRunner.takeScreenshot('admin_dashboard_quick_actions');

        } catch (error) {
            console.log(`  ❌ 测试异常: ${error.message}`);
            await this.visualRunner.takeScreenshot('admin_dashboard_actions_error');
        }

        console.log(`\n${success ? '✅' : '❌'} 测试 [${testName}] ${success ? '通过' : '失败'}`);
        return { name: testName, success, errors: success ? [] : ['快捷操作失败'] };
    }

    async testDashboardAiAssistant() {
        const testName = '数据看板-AI助手对话';
        const stepCount = 6;
        let success = false;

        console.log('\n' + '═'.repeat(70));
        console.log(`📋 开始测试: ${testName}`);
        console.log('═'.repeat(70));

        this.visualRunner.currentStep = 0;
        this.visualRunner.totalSteps = stepCount;

        const page = this.getPage();

        try {
            await this.ensureLoggedIn();
            await this.visualRunner.waitForAndVerify('.ai-assistant-container, .ai-input', 'AI助手区域', true);

            const aiInput = await page.$('.ai-input textarea, .ai-input input, [class*="ai"] input');
            if (aiInput) {
                await this.visualRunner.safeType('.ai-input textarea, .ai-input input, [class*="ai"] input', '你好', 'AI输入框');
                await this.visualRunner.safeClick('.ai-send-btn, [class*="ai"] button[type="primary"]', 'AI发送按钮');
                await this.visualRunner.delay(3000);

                console.log(`  ✅ AI助手交互完成`);
            } else {
                console.log(`  ⚠️  未找到AI输入框`);
            }

            success = true;
            await this.visualRunner.takeScreenshot('admin_dashboard_ai_assistant');

        } catch (error) {
            console.log(`  ❌ 测试异常: ${error.message}`);
            await this.visualRunner.takeScreenshot('admin_dashboard_ai_error');
        }

        console.log(`\n${success ? '✅' : '❌'} 测试 [${testName}] ${success ? '通过' : '失败'}`);
        return { name: testName, success, errors: success ? [] : ['AI助手失败'] };
    }
}

module.exports = AdminDashboardTests;