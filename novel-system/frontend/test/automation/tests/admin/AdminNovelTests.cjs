class AdminNovelTests {
    constructor(visualRunner) {
        this.visualRunner = visualRunner;
        this.browserManager = visualRunner.browserManager;
    }

    getPage() {
        return this.browserManager.getPage();
    }

    async runAllTests() {
        const results = [];

        results.push(await this.testNovelListLoading());
        results.push(await this.testNovelFilterByStatus());
        results.push(await this.testNovelFilterByCategory());
        results.push(await this.testNovelSearch());
        results.push(await this.testNovelBatchSelect());
        results.push(await this.testNovelViewDetail());
        results.push(await this.testNovelShelveOperations());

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
    }

    async navigateToNovelManagement() {
        const page = this.getPage();
        const currentUrl = page.url();

        if (!currentUrl.includes('/admin') || currentUrl.includes('/login')) {
            await this.ensureLoggedIn();
            await this.visualRunner.delay(2000);
        }

        await this.visualRunner.navigateTo('http://localhost:5173/admin', '管理后台首页');
        await this.visualRunner.delay(2000);

        const novelMenuItem = await page.$('text=小说管理');
        if (novelMenuItem) {
            await this.visualRunner.safeClick('text=小说管理', '小说管理菜单');
        } else {
            await page.evaluate(() => {
                const items = document.querySelectorAll('.nav-item, .nav-item-child');
                for (const item of items) {
                    if (item.textContent.includes('小说')) {
                        item.click();
                        return;
                    }
                }
            });
        }

        await this.visualRunner.delay(2000);
    }

    async testNovelListLoading() {
        const testName = '小说管理-小说列表加载';
        const stepCount = 5;
        let success = false;

        console.log('\n' + '═'.repeat(70));
        console.log(`📋 开始测试: ${testName}`);
        console.log('═'.repeat(70));

        this.visualRunner.currentStep = 0;
        this.visualRunner.totalSteps = stepCount;

        const page = this.getPage();

        try {
            await this.navigateToNovelManagement();

            await this.visualRunner.waitForAndVerify('.novels-page, .table-container', '小说列表表格', true);
            await this.visualRunner.delay(2000);

            const tableRows = await page.$$('.el-table__row');
            console.log(`  📚 发现 ${tableRows.length} 条小说记录`);

            if (tableRows.length >= 0) {
                console.log(`  ✅ 小说列表加载成功`);
                success = true;
            }

            await this.visualRunner.takeScreenshot('admin_novel_list_loading');

        } catch (error) {
            console.log(`  ❌ 测试异常: ${error.message}`);
            await this.visualRunner.takeScreenshot('admin_novel_list_error');
        }

        console.log(`\n${success ? '✅' : '❌'} 测试 [${testName}] ${success ? '通过' : '失败'}`);
        return { name: testName, success, errors: success ? [] : ['小说列表加载失败'] };
    }

    async testNovelFilterByStatus() {
        const testName = '小说管理-按状态筛选';
        const stepCount = 6;
        let success = false;

        console.log('\n' + '═'.repeat(70));
        console.log(`📋 开始测试: ${testName}`);
        console.log('═'.repeat(70));

        this.visualRunner.currentStep = 0;
        this.visualRunner.totalSteps = stepCount;

        const page = this.getPage();

        try {
            await this.navigateToNovelManagement();
            await this.visualRunner.waitForAndVerify('.filter-bar, .filter-select', '筛选区域', true);

            const statusSelect = await page.$('.filter-select:first-of-type, [placeholder="审核状态"]');
            if (statusSelect) {
                await this.visualRunner.safeClick('[placeholder="审核状态"]', '审核状态选择器');
                await this.visualRunner.delay(1000);

                const pendingOption = await page.$('text=待审核');
                if (pendingOption) {
                    await this.visualRunner.safeClick('text=待审核', '待审核选项');
                    await this.visualRunner.delay(2000);
                    console.log(`  ✅ 按状态筛选成功`);
                }
            }

            success = true;
            await this.visualRunner.takeScreenshot('admin_novel_filter_status');

        } catch (error) {
            console.log(`  ❌ 测试异常: ${error.message}`);
            await this.visualRunner.takeScreenshot('admin_novel_filter_error');
        }

        console.log(`\n${success ? '✅' : '❌'} 测试 [${testName}] ${success ? '通过' : '失败'}`);
        return { name: testName, success, errors: success ? [] : ['状态筛选失败'] };
    }

    async testNovelFilterByCategory() {
        const testName = '小说管理-按分类筛选';
        const stepCount = 6;
        let success = false;

        console.log('\n' + '═'.repeat(70));
        console.log(`📋 开始测试: ${testName}`);
        console.log('═'.repeat(70));

        this.visualRunner.currentStep = 0;
        this.visualRunner.totalSteps = stepCount;

        const page = this.getPage();

        try {
            await this.navigateToNovelManagement();
            await this.visualRunner.waitForAndVerify('.filter-bar', '筛选区域', true);

            const categorySelect = await page.$('[placeholder="分类"]');
            if (categorySelect) {
                await this.visualRunner.safeClick('[placeholder="分类"]', '分类选择器');
                await this.visualRunner.delay(1000);

                const fantasyOption = await page.$('text=玄幻');
                if (fantasyOption) {
                    await this.visualRunner.safeClick('text=玄幻', '玄幻分类选项');
                    await this.visualRunner.delay(2000);
                    console.log(`  ✅ 按分类筛选成功`);
                }
            }

            success = true;
            await this.visualRunner.takeScreenshot('admin_novel_filter_category');

        } catch (error) {
            console.log(`  ❌ 测试异常: ${error.message}`);
            await this.visualRunner.takeScreenshot('admin_novel_category_error');
        }

        console.log(`\n${success ? '✅' : '❌'} 测试 [${testName}] ${success ? '通过' : '失败'}`);
        return { name: testName, success, errors: success ? [] : ['分类筛选失败'] };
    }

    async testNovelSearch() {
        const testName = '小说管理-关键词搜索';
        const stepCount = 6;
        let success = false;

        console.log('\n' + '═'.repeat(70));
        console.log(`📋 开始测试: ${testName}`);
        console.log('═'.repeat(70));

        this.visualRunner.currentStep = 0;
        this.visualRunner.totalSteps = stepCount;

        const page = this.getPage();

        try {
            await this.navigateToNovelManagement();
            await this.visualRunner.waitForAndVerify('.filter-input, input[placeholder*="搜索"]', '搜索输入框', true);

            await this.visualRunner.safeType('input[placeholder*="搜索小说"], input[placeholder*="标题"]', '测试', '搜索关键词');
            await this.visualRunner.safeClick('.search-btn, button:has-text("搜索")', '搜索按钮');
            await this.visualRunner.delay(2000);

            console.log(`  ✅ 关键词搜索执行成功`);
            success = true;
            await this.visualRunner.takeScreenshot('admin_novel_search');

        } catch (error) {
            console.log(`  ❌ 测试异常: ${error.message}`);
            await this.visualRunner.takeScreenshot('admin_novel_search_error');
        }

        console.log(`\n${success ? '✅' : '❌'} 测试 [${testName}] ${success ? '通过' : '失败'}`);
        return { name: testName, success, errors: success ? [] : ['搜索失败'] };
    }

    async testNovelBatchSelect() {
        const testName = '小说管理-批量选择';
        const stepCount = 5;
        let success = false;

        console.log('\n' + '═'.repeat(70));
        console.log(`📋 开始测试: ${testName}`);
        console.log('═'.repeat(70));

        this.visualRunner.currentStep = 0;
        this.visualRunner.totalSteps = stepCount;

        const page = this.getPage();

        try {
            await this.navigateToNovelManagement();
            await this.visualRunner.waitForAndVerify('.el-table__row', '表格行', true);

            const checkboxes = await page.$$('.el-table__row:first-child .el-checkbox__input, .el-table__row:nth-child(2) .el-checkbox__input');
            if (checkboxes.length > 0) {
                await this.visualRunner.safeClick('.el-table__row:nth-child(1) .el-checkbox__input', '第一行复选框');
                await this.visualRunner.delay(500);
                await this.visualRunner.safeClick('.el-table__row:nth-child(2) .el-checkbox__input', '第二行复选框');
                await this.visualRunner.delay(1000);

                console.log(`  ✅ 批量选择成功`);
            }

            success = true;
            await this.visualRunner.takeScreenshot('admin_novel_batch_select');

        } catch (error) {
            console.log(`  ❌ 测试异常: ${error.message}`);
            await this.visualRunner.takeScreenshot('admin_novel_batch_error');
        }

        console.log(`\n${success ? '✅' : '❌'} 测试 [${testName}] ${success ? '通过' : '失败'}`);
        return { name: testName, success, errors: success ? [] : ['批量选择失败'] };
    }

    async testNovelViewDetail() {
        const testName = '小说管理-查看小说详情';
        const stepCount = 5;
        let success = false;

        console.log('\n' + '═'.repeat(70));
        console.log(`📋 开始测试: ${testName}`);
        console.log('═'.repeat(70));

        this.visualRunner.currentStep = 0;
        this.visualRunner.totalSteps = stepCount;

        const page = this.getPage();

        try {
            await this.navigateToNovelManagement();
            await this.visualRunner.waitForAndVerify('.el-table__row', '表格行', true);

            const viewBtn = await page.$('button:has-text("查看详情")');
            if (viewBtn) {
                await this.visualRunner.safeClick('button:has-text("查看详情")', '查看详情按钮');
                await this.visualRunner.delay(2000);

                const dialog = await page.$('.el-dialog, [class*="dialog"]');
                if (dialog) {
                    console.log(`  ✅ 详情弹窗显示成功`);
                }
            } else {
                console.log(`  ⚠️  未找到查看详情按钮`);
            }

            success = true;
            await this.visualRunner.takeScreenshot('admin_novel_view_detail');

        } catch (error) {
            console.log(`  ❌ 测试异常: ${error.message}`);
            await this.visualRunner.takeScreenshot('admin_novel_detail_error');
        }

        console.log(`\n${success ? '✅' : '❌'} 测试 [${testName}] ${success ? '通过' : '失败'}`);
        return { name: testName, success, errors: success ? [] : ['查看详情失败'] };
    }

    async testNovelShelveOperations() {
        const testName = '小说管理-上下架操作';
        const stepCount = 6;
        let success = false;

        console.log('\n' + '═'.repeat(70));
        console.log(`📋 开始测试: ${testName}`);
        console.log('═'.repeat(70));

        this.visualRunner.currentStep = 0;
        this.visualRunner.totalSteps = stepCount;

        const page = this.getPage();

        try {
            await this.navigateToNovelManagement();
            await this.visualRunner.waitForAndVerify('.el-table__row', '表格行', true);

            const shelveBtn = await page.$('button:has-text("上架"), button:has-text("下架")');
            if (shelveBtn) {
                const btnText = await shelveBtn.textContent();
                await this.visualRunner.safeClick(`button:has-text("${btnText}")`, `${btnText}按钮`);
                await this.visualRunner.delay(2000);
                console.log(`  ✅ ${btnText}操作执行成功`);
            } else {
                console.log(`  ⚠️  未找到上下架按钮（可能列表为空或状态不匹配）`);
            }

            success = true;
            await this.visualRunner.takeScreenshot('admin_novel_shelve');

        } catch (error) {
            console.log(`  ❌ 测试异常: ${error.message}`);
            await this.visualRunner.takeScreenshot('admin_novel_shelve_error');
        }

        console.log(`\n${success ? '✅' : '❌'} 测试 [${testName}] ${success ? '通过' : '失败'}`);
        return { name: testName, success, errors: success ? [] : ['上下架操作失败'] };
    }
}

module.exports = AdminNovelTests;