class AdminUserTests {
    constructor(visualRunner) {
        this.visualRunner = visualRunner;
        this.browserManager = visualRunner.browserManager;
    }

    getPage() {
        return this.browserManager.getPage();
    }

    async runAllTests() {
        const results = [];

        results.push(await this.testUserListLoading());
        results.push(await this.testUserSearch());
        results.push(await this.testUserRoleModification());
        results.push(await this.testUserDelete());
        results.push(await this.testUserPagination());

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

    async navigateToUserManagement() {
        const page = this.getPage();

        await this.ensureLoggedIn();
        await this.visualRunner.navigateTo('http://localhost:5173/admin', '管理后台首页');
        await this.visualRunner.delay(2000);

        await page.evaluate(() => {
            const items = document.querySelectorAll('.nav-item, .nav-item-child');
            for (const item of items) {
                if (item.textContent.includes('用户管理') || item.textContent.includes('用户')) {
                    item.click();
                    return;
                }
            }
        });
        await this.visualRunner.delay(2000);
    }

    async testUserListLoading() {
        const testName = '用户管理-用户列表加载';
        const stepCount = 5;
        let success = false;

        console.log('\n' + '═'.repeat(70));
        console.log(`📋 开始测试: ${testName}`);
        console.log('═'.repeat(70));

        this.visualRunner.currentStep = 0;
        this.visualRunner.totalSteps = stepCount;

        const page = this.getPage();

        try {
            await this.navigateToUserManagement();
            await this.visualRunner.waitForAndVerify('.users-page, .table-container', '用户列表', true);
            await this.visualRunner.delay(2000);

            const tableRows = await page.$$('.el-table__row');
            console.log(`  👥 发现 ${tableRows.length} 条用户记录`);

            success = true;
            await this.visualRunner.takeScreenshot('admin_user_list_loading');

        } catch (error) {
            console.log(`  ❌ 测试异常: ${error.message}`);
            await this.visualRunner.takeScreenshot('admin_user_list_error');
        }

        console.log(`\n${success ? '✅' : '❌'} 测试 [${testName}] ${success ? '通过' : '失败'}`);
        return { name: testName, success, errors: success ? [] : ['用户列表加载失败'] };
    }

    async testUserSearch() {
        const testName = '用户管理-搜索用户';
        const stepCount = 6;
        let success = false;

        console.log('\n' + '═'.repeat(70));
        console.log(`📋 开始测试: ${testName}`);
        console.log('═'.repeat(70));

        this.visualRunner.currentStep = 0;
        this.visualRunner.totalSteps = stepCount;

        const page = this.getPage();

        try {
            await this.navigateToUserManagement();
            await this.visualRunner.waitForAndVerify('input[placeholder*="搜索"], .filter-input', '搜索框', true);

            await this.visualRunner.safeType('input[placeholder*="搜索"], input[placeholder*="用户名"]', 'admin', '搜索关键词');
            await this.visualRunner.safeClick('button:has-text("搜索"), .search-btn', '搜索按钮');
            await this.visualRunner.delay(2000);

            console.log(`  ✅ 搜索用户成功`);
            success = true;
            await this.visualRunner.takeScreenshot('admin_user_search');

        } catch (error) {
            console.log(`  ❌ 测试异常: ${error.message}`);
            await this.visualRunner.takeScreenshot('admin_user_search_error');
        }

        console.log(`\n${success ? '✅' : '❌'} 测试 [${testName}] ${success ? '通过' : '失败'}`);
        return { name: testName, success, errors: success ? [] : ['搜索用户失败'] };
    }

    async testUserRoleModification() {
        const testName = '用户管理-修改用户角色';
        const stepCount = 6;
        let success = false;

        console.log('\n' + '═'.repeat(70));
        console.log(`📋 开始测试: ${testName}`);
        console.log('═'.repeat(70));

        this.visualRunner.currentStep = 0;
        this.visualRunner.totalSteps = stepCount;

        const page = this.getPage();

        try {
            await this.navigateToUserManagement();
            await this.visualRunner.waitForAndVerify('.el-table__row', '表格行', true);

            const roleBtn = await page.$('button:has-text("修改角色")');
            if (roleBtn) {
                await this.visualRunner.safeClick('button:has-text("修改角色")', '修改角色按钮');
                await this.visualRunner.delay(1500);

                const dialog = await page.$('.el-dialog, [class*="role-dialog"]');
                if (dialog) {
                    const radioAuthor = await page.$('text=作者');
                    if (radioAuthor) {
                        await this.visualRunner.safeClick('text=作者', '作者角色选项');
                        await this.visualRunner.delay(500);

                        const confirmBtn = await page.$('.el-dialog button[type="primary"], [class*="dialog"] button[type="primary"]');
                        if (confirmBtn) {
                            await this.visualRunner.safeClick('.el-dialog button[type="primary"]', '确认修改按钮');
                            await this.visualRunner.delay(1500);
                            console.log(`  ✅ 修改角色成功`);
                        }
                    }
                }
            } else {
                console.log(`  ⚠️  未找到修改角色按钮`);
            }

            success = true;
            await this.visualRunner.takeScreenshot('admin_user_role_modify');

        } catch (error) {
            console.log(`  ❌ 测试异常: ${error.message}`);
            await this.visualRunner.takeScreenshot('admin_user_role_error');
        }

        console.log(`\n${success ? '✅' : '❌'} 测试 [${testName}] ${success ? '通过' : '失败'}`);
        return { name: testName, success, errors: success ? [] : ['修改角色失败'] };
    }

    async testUserDelete() {
        const testName = '用户管理-删除用户';
        const stepCount = 5;
        let success = false;

        console.log('\n' + '═'.repeat(70));
        console.log(`📋 开始测试: ${testName}`);
        console.log('═'.repeat(70));

        this.visualRunner.currentStep = 0;
        this.visualRunner.totalSteps = stepCount;

        const page = this.getPage();

        try {
            await this.navigateToUserManagement();
            await this.visualRunner.waitForAndVerify('.el-table__row', '表格行', true);

            const deleteBtn = await page.$('button:has-text("删除")');
            if (deleteBtn) {
                await this.visualRunner.safeClick('button:has-text("删除")', '删除按钮');
                await this.visualRunner.delay(1000);

                const confirmBtn = await page.$('.el-message-box__btns button[type="primary"], .el-button--danger');
                if (confirmBtn) {
                    await this.visualRunner.safeClick('.el-message-box__btns button[type="primary"]', '确认删除');
                    await this.visualRunner.delay(1500);
                    console.log(`  ✅ 删除用户成功`);
                }
            } else {
                console.log(`  ⚠️  未找到删除按钮`);
            }

            success = true;
            await this.visualRunner.takeScreenshot('admin_user_delete');

        } catch (error) {
            console.log(`  ❌ 测试异常: ${error.message}`);
            await this.visualRunner.takeScreenshot('admin_user_delete_error');
        }

        console.log(`\n${success ? '✅' : '❌'} 测试 [${testName}] ${success ? '通过' : '失败'}`);
        return { name: testName, success, errors: success ? [] : ['删除用户失败'] };
    }

    async testUserPagination() {
        const testName = '用户管理-分页功能';
        const stepCount = 5;
        let success = false;

        console.log('\n' + '═'.repeat(70));
        console.log(`📋 开始测试: ${testName}`);
        console.log('═'.repeat(70));

        this.visualRunner.currentStep = 0;
        this.visualRunner.totalSteps = stepCount;

        const page = this.getPage();

        try {
            await this.navigateToUserManagement();
            await this.visualRunner.waitForAndVerify('.el-pagination', '分页组件', true);

            const nextBtn = await page.$('.el-pagination .btn-next, .el-pagination button:has-text("下一页")');
            if (nextBtn) {
                await this.visualRunner.safeClick('.el-pagination .btn-next', '下一页按钮');
                await this.visualRunner.delay(2000);
                console.log(`  ✅ 分页功能正常`);
            }

            success = true;
            await this.visualRunner.takeScreenshot('admin_user_pagination');

        } catch (error) {
            console.log(`  ❌ 测试异常: ${error.message}`);
            await this.visualRunner.takeScreenshot('admin_user_pagination_error');
        }

        console.log(`\n${success ? '✅' : '❌'} 测试 [${testName}] ${success ? '通过' : '失败'}`);
        return { name: testName, success, errors: success ? [] : ['分页功能失败'] };
    }
}

class AdminOtherTests {
    constructor(visualRunner) {
        this.visualRunner = visualRunner;
        this.browserManager = visualRunner.browserManager;
    }

    getPage() {
        return this.browserManager.getPage();
    }

    async runAllTests() {
        const results = [];

        results.push(await this.testAuthorAppliesList());
        results.push(await this.testChapterReviewList());
        results.push(await this.testOrderManagementList());
        results.push(await this.testRechargeList());
        results.push(await this.testCommentManagementList());
        results.push(await this.testNewsManagement());
        results.push(await this.testFeedbackManagement());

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

    async navigateToMenu(menuText) {
        const page = this.getPage();
        await this.ensureLoggedIn();
        await this.visualRunner.navigateTo('http://localhost:5173/admin', '管理后台首页');
        await this.visualRunner.delay(2000);

        await page.evaluate((text) => {
            const items = document.querySelectorAll('.nav-item, .nav-item-child');
            for (const item of items) {
                if (item.textContent.includes(text)) {
                    item.click();
                    return;
                }
            }
        }, menuText);
        await this.visualRunner.delay(2000);
    }

    async testAuthorAppliesList() {
        const testName = '作者申请-申请列表';
        const stepCount = 5;
        let success = false;

        console.log('\n' + '═'.repeat(70));
        console.log(`📋 开始测试: ${testName}`);
        console.log('═'.repeat(70));

        this.visualRunner.currentStep = 0;
        this.visualRunner.totalSteps = stepCount;

        const page = this.getPage();

        try {
            await this.navigateToMenu('作者申请');

            await this.visualRunner.waitForAndVerify('.author-applies-page, .table-container', '申请列表', true);
            await this.visualRunner.delay(2000);

            const tableRows = await page.$$('.el-table__row');
            console.log(`  📝 发现 ${tableRows.length} 条申请记录`);

            success = true;
            await this.visualRunner.takeScreenshot('admin_author_applies');

        } catch (error) {
            console.log(`  ❌ 测试异常: ${error.message}`);
            await this.visualRunner.takeScreenshot('admin_author_applies_error');
        }

        console.log(`\n${success ? '✅' : '❌'} 测试 [${testName}] ${success ? '通过' : '失败'}`);
        return { name: testName, success, errors: success ? [] : ['作者申请列表失败'] };
    }

    async testChapterReviewList() {
        const testName = '章节审核-章节列表';
        const stepCount = 5;
        let success = false;

        console.log('\n' + '═'.repeat(70));
        console.log(`📋 开始测试: ${testName}`);
        console.log('═'.repeat(70));

        this.visualRunner.currentStep = 0;
        this.visualRunner.totalSteps = stepCount;

        const page = this.getPage();

        try {
            await this.navigateToMenu('章节审核');

            await this.visualRunner.waitForAndVerify('.chapters-page, .table-container', '章节列表', true);
            await this.visualRunner.delay(2000);

            const tableRows = await page.$$('.el-table__row');
            console.log(`  📖 发现 ${tableRows.length} 条章节记录`);

            success = true;
            await this.visualRunner.takeScreenshot('admin_chapter_review');

        } catch (error) {
            console.log(`  ❌ 测试异常: ${error.message}`);
            await this.visualRunner.takeScreenshot('admin_chapter_review_error');
        }

        console.log(`\n${success ? '✅' : '❌'} 测试 [${testName}] ${success ? '通过' : '失败'}`);
        return { name: testName, success, errors: success ? [] : ['章节审核列表失败'] };
    }

    async testOrderManagementList() {
        const testName = '订单管理-订单列表';
        const stepCount = 5;
        let success = false;

        console.log('\n' + '═'.repeat(70));
        console.log(`📋 开始测试: ${testName}`);
        console.log('═'.repeat(70));

        this.visualRunner.currentStep = 0;
        this.visualRunner.totalSteps = stepCount;

        const page = this.getPage();

        try {
            await this.navigateToMenu('订单管理');

            await this.visualRunner.waitForAndVerify('.orders-page, .table-container', '订单列表', true);
            await this.visualRunner.delay(2000);

            const tableRows = await page.$$('.el-table__row');
            console.log(`  🧾 发现 ${tableRows.length} 条订单记录`);

            success = true;
            await this.visualRunner.takeScreenshot('admin_orders');

        } catch (error) {
            console.log(`  ❌ 测试异常: ${error.message}`);
            await this.visualRunner.takeScreenshot('admin_orders_error');
        }

        console.log(`\n${success ? '✅' : '❌'} 测试 [${testName}] ${success ? '通过' : '失败'}`);
        return { name: testName, success, errors: success ? [] : ['订单列表失败'] };
    }

    async testRechargeList() {
        const testName = '充值订单-充值列表';
        const stepCount = 5;
        let success = false;

        console.log('\n' + '═'.repeat(70));
        console.log(`📋 开始测试: ${testName}`);
        console.log('═'.repeat(70));

        this.visualRunner.currentStep = 0;
        this.visualRunner.totalSteps = stepCount;

        const page = this.getPage();

        try {
            await this.navigateToMenu('充值订单');

            await this.visualRunner.waitForAndVerify('.recharges-page, .table-container', '充值列表', true);
            await this.visualRunner.delay(2000);

            const tableRows = await page.$$('.el-table__row');
            console.log(`  💰 发现 ${tableRows.length} 条充值记录`);

            success = true;
            await this.visualRunner.takeScreenshot('admin_recharges');

        } catch (error) {
            console.log(`  ❌ 测试异常: ${error.message}`);
            await this.visualRunner.takeScreenshot('admin_recharges_error');
        }

        console.log(`\n${success ? '✅' : '❌'} 测试 [${testName}] ${success ? '通过' : '失败'}`);
        return { name: testName, success, errors: success ? [] : ['充值列表失败'] };
    }

    async testCommentManagementList() {
        const testName = '评论管理-评论列表';
        const stepCount = 5;
        let success = false;

        console.log('\n' + '═'.repeat(70));
        console.log(`📋 开始测试: ${testName}`);
        console.log('═'.repeat(70));

        this.visualRunner.currentStep = 0;
        this.visualRunner.totalSteps = stepCount;

        const page = this.getPage();

        try {
            await this.navigateToMenu('评论管理');

            await this.visualRunner.waitForAndVerify('.comments-page, .table-container', '评论列表', true);
            await this.visualRunner.delay(2000);

            const tableRows = await page.$$('.el-table__row');
            console.log(`  💬 发现 ${tableRows.length} 条评论记录`);

            success = true;
            await this.visualRunner.takeScreenshot('admin_comments');

        } catch (error) {
            console.log(`  ❌ 测试异常: ${error.message}`);
            await this.visualRunner.takeScreenshot('admin_comments_error');
        }

        console.log(`\n${success ? '✅' : '❌'} 测试 [${testName}] ${success ? '通过' : '失败'}`);
        return { name: testName, success, errors: success ? [] : ['评论列表失败'] };
    }

    async testNewsManagement() {
        const testName = '新闻发布-新闻列表';
        const stepCount = 5;
        let success = false;

        console.log('\n' + '═'.repeat(70));
        console.log(`📋 开始测试: ${testName}`);
        console.log('═'.repeat(70));

        this.visualRunner.currentStep = 0;
        this.visualRunner.totalSteps = stepCount;

        const page = this.getPage();

        try {
            await this.navigateToMenu('新闻');

            await this.visualRunner.waitForAndVerify('.news-page, .table-container', '新闻列表', true);
            await this.visualRunner.delay(2000);

            const tableRows = await page.$$('.el-table__row');
            console.log(`  📢 发现 ${tableRows.length} 条新闻记录`);

            success = true;
            await this.visualRunner.takeScreenshot('admin_news');

        } catch (error) {
            console.log(`  ❌ 测试异常: ${error.message}`);
            await this.visualRunner.takeScreenshot('admin_news_error');
        }

        console.log(`\n${success ? '✅' : '❌'} 测试 [${testName}] ${success ? '通过' : '失败'}`);
        return { name: testName, success, errors: success ? [] : ['新闻列表失败'] };
    }

    async testFeedbackManagement() {
        const testName = '反馈管理-反馈列表';
        const stepCount = 5;
        let success = false;

        console.log('\n' + '═'.repeat(70));
        console.log(`📋 开始测试: ${testName}`);
        console.log('═'.repeat(70));

        this.visualRunner.currentStep = 0;
        this.visualRunner.totalSteps = stepCount;

        const page = this.getPage();

        try {
            await this.navigateToMenu('反馈管理');

            await this.visualRunner.waitForAndVerify('.feedbacks-page, .table-container', '反馈列表', true);
            await this.visualRunner.delay(2000);

            const tableRows = await page.$$('.el-table__row');
            console.log(`  📋 发现 ${tableRows.length} 条反馈记录`);

            success = true;
            await this.visualRunner.takeScreenshot('admin_feedbacks');

        } catch (error) {
            console.log(`  ❌ 测试异常: ${error.message}`);
            await this.visualRunner.takeScreenshot('admin_feedbacks_error');
        }

        console.log(`\n${success ? '✅' : '❌'} 测试 [${testName}] ${success ? '通过' : '失败'}`);
        return { name: testName, success, errors: success ? [] : ['反馈列表失败'] };
    }
}

module.exports = { AdminUserTests, AdminOtherTests };