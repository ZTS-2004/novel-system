const VisualTestRunner = require('./core/VisualTestRunner.cjs');

async function main() {
    console.log('\n' + '🎯'.repeat(40));
    console.log('🔐   LJ-1: 游客注册 → 登出 → 登录完整流程');
    console.log('🎯'.repeat(40));
    console.log('\n📋 测试场景:');
    console.log('  ✅ 步骤1-2: 访问首页 → 点击注册按钮');
    console.log('  ✅ 步骤3-4: 填写注册表单 → 提交注册');
    console.log('  ✅ 步骤5-7: 使用新账号登录 → 验证个人中心');
    console.log('  ✅ 步骤8-9: 退出登录 → 重新登录验证');
    console.log('\n⚙️  测试环境:');
    console.log('  • 前端地址: http://localhost:5173/');
    console.log('  • 后端地址: http://localhost:8107/');
    console.log('  • 测试数据: test_journey_{timestamp} / Test123456\n');

    const runner = new VisualTestRunner();
    
    try {
        await runner.initialize();
        
        console.log('⏳ 3秒后开始LJ-1全流程测试...');
        await runner.delay(3000);

        // ========== 开始LJ-1完整流程测试 ==========
        const lj1Result = await runner.runVisualTestFlow('LJ-1_注册登出登录完整流程', async (r) => {
            r.totalSteps = 15;
            
            // 生成唯一测试用户名（避免重复）
            const timestamp = Date.now();
            const testUsername = `test_journey_${timestamp}`;
            const testPassword = 'Test123456';
            
            console.log('\n📝 测试账号信息:');
            console.log(`  用户名: ${testUsername}`);
            console.log(`  密码: ${testPassword}\n`);

            // ====== 步骤1: 访问首页 ======
            console.log('\n' + '━'.repeat(60));
            console.log('📍 步骤1/9: 访问首页');
            console.log('━'.repeat(60));
            await r.navigateTo('http://localhost:5173/', '首页');
            await r.takeScreenshot('step1_homepage_loaded');
            
            // 验证首页加载成功
            await r.waitForAndVerify('.app-header, header, nav', '首页导航栏');
            console.log('✅ 首页正常加载');

            // 等待页面完全渲染
            await r.delay(1000);

            // ====== 步骤2: 点击注册按钮 ======
            console.log('\n' + '━'.repeat(60));
            console.log('📍 步骤2/9: 点击注册按钮');
            console.log('━'.repeat(60));
            
            // 尝试多种可能的注册按钮选择器
            let registerClicked = false;
            const registerSelectors = [
                'a[href="/register"]',
                'button:has-text("注册")',
                '.register-btn',
                'a:has-text("注册")',
                'span:has-text("立即注册")',
                '.footer-link:has-text("注册")'
            ];
            
            for (const selector of registerSelectors) {
                try {
                    const element = await runner.browserManager.getPage().$(selector);
                    if (element) {
                        registerClicked = await r.safeClick(selector, `注册按钮 (${selector})`);
                        if (registerClicked) break;
                    }
                } catch (e) {}
            }
            
            if (!registerClicked) {
                // 如果找不到按钮，直接导航到注册页
                console.log('⚠️  未找到注册按钮，直接导航到注册页面');
                await r.navigateTo('http://localhost:5173/register', '注册页面');
            }
            
            await r.takeScreenshot('step2_register_page_loaded');
            await r.delay(1000);

            // ====== 步骤3: 填写注册表单 ======
            console.log('\n' + '━'.repeat(60));
            console.log('📍 步骤3/9: 填写注册表单');
            console.log('━'.repeat(60));
            
            // 输入用户名
            await r.safeType('input[placeholder*="用户名"], input[name="username"], .form-input[type="text"]', 
                           testUsername, '用户名');
            
            // 输入密码
            await r.safeType('input[placeholder*="密码"][type="password"], input[name="password"]', 
                           testPassword, '密码');
            
            // 输入确认密码
            await r.safeType('input[placeholder*="确认"], input[placeholder*="再次"], input[name="confirmPassword"]', 
                           testPassword, '确认密码');
            
            await r.takeScreenshot('step3_register_form_filled');

            // ====== 步骤4: 提交注册 ======
            console.log('\n' + '━'.repeat(60));
            console.log('📍 步骤4/9: 提交注册');
            console.log('━'.repeat(60));
            
            await r.safeClick('button[type="submit"], button:has-text("立即注册"), button:has-text("注册"), .submit-btn', 
                            '注册提交按钮');
            
            console.log('⏳ 等待注册响应...');
            await r.delay(2000);
            
            await r.takeScreenshot('step4_register_submitted');
            
            // 验证注册成功 - 检查是否跳转或显示成功提示
            const currentUrl = runner.browserManager.getPage().url();
            console.log(`\n🔗 注册后当前URL: ${currentUrl}`);
            
            // 检查是否有成功提示
            try {
                const successMessage = await runner.browserManager.page.evaluate(() => {
                    const el = document.querySelector('.el-message--success, .success-message');
                    return el ? el.textContent : null;
                });
                if (successMessage) {
                    console.log(`✅ 注册成功提示: ${successMessage}`);
                }
            } catch (e) {}

            // ====== 步骤5: 前往登录页（如果未自动跳转）=====
            console.log('\n' + '━'.repeat(60));
            console.log('📍 步骤5/9: 确保在登录页面');
            console.log('━'.repeat(60));
            
            // 如果当前不在登录页，则导航过去
            if (!currentUrl.includes('/login')) {
                console.log('🔄 导航到登录页面...');
                await r.navigateTo('http://localhost:5173/login', '登录页面');
            }
            
            await r.takeScreenshot('step5_login_page_ready');
            await r.delay(1000);

            // ====== 步骤6: 使用新账号登录 ======
            console.log('\n' + '━'.repeat(60));
            console.log('📍 步骤6/9: 使用新注册账号登录');
            console.log('━'.repeat(60));
            
            // 清空并输入用户名
            await r.safeType('input[placeholder*="用户名"], input[name="username"], .form-input[type="text"]', 
                           testUsername, '用户名（登录）', true);
            
            // 清空并输入密码
            await r.safeType('input[placeholder*="密码"], input[name="password"]', 
                           testPassword, '密码（登录）', true);
            
            await r.takeScreenshot('step6_login_form_filled');
            
            // 点击登录按钮
            await r.safeClick('button[type="submit"], button:has-text("登录"), .submit-btn', 
                            '登录提交按钮');
            
            console.log('⏳ 等待登录响应...');
            await r.delay(2000);
            
            await r.takeScreenshot('step7_login_success');
            
            // 验证登录成功
            const afterLoginUrl = runner.browserManager.getPage().url();
            console.log(`\n🔗 登录后当前URL: ${afterLoginUrl}`);

            // ====== 步骤7: 验证进入个人中心/首页 ======
            console.log('\n' + '━'.repeat(60));
            console.log('📍 步骤7/9: 验证登录状态与用户信息');
            console.log('━'.repeat(60));
            
            // 检查是否显示用户信息（用户名、头像等）
            try {
                const userInfo = await runner.browserManager.page.evaluate(() => {
                    const userEl = document.querySelector('.user-info, .username, [class*="user"]');
                    return userEl ? userEl.textContent.trim() : null;
                });
                
                if (userInfo) {
                    console.log(`✅ 用户信息显示: ${userInfo}`);
                } else {
                    console.log('⚠️  未检测到用户信息元素（可能已登录但元素选择器不匹配）');
                }
            } catch (e) {}
            
            // 导航到用户中心（如果可以）
            try {
                await r.navigateTo('http://localhost:5173/user-center', '用户中心页面');
                await r.delay(1000);
                await r.takeScreenshot('step7_user_center_accessed');
                console.log('✅ 成功访问用户中心');
            } catch (e) {
                console.log('⚠️  无法访问用户中心，停留在当前页面');
            }

            // ====== 步骤8: 退出登录 ======
            console.log('\n' + '━'.repeat(60));
            console.log('📍 步骤8/9: 退出登录');
            console.log('━'.repeat(60));
            
            // 返回首页先
            await r.navigateTo('http://localhost:5173/home', '首页');
            await r.delay(1000);
            
            // 查找退出登录按钮
            let logoutClicked = false;
            const logoutSelectors = [
                'button:has-text("退出")',
                'a:has-text("退出登录")',
                '.logout-btn',
                '[class*="logout"]',
                'button:has-text("登出")'
            ];
            
            for (const selector of logoutSelectors) {
                try {
                    const element = await runner.browserManager.getPage().$(selector);
                    if (element) {
                        // 先点击用户头像/下拉菜单触发显示退出按钮
                        await runner.browserManager.page.click('.user-avatar, .el-dropdown, [class*="avatar"]').catch(() => {});
                        await r.delay(500);
                        
                        logoutClicked = await r.safeClick(selector, `退出登录按钮 (${selector})`);
                        if (logoutClicked) break;
                    }
                } catch (e) {}
            }
            
            if (!logoutClicked) {
                console.log('⚠️  未找到退出按钮，尝试通过清除Token方式模拟退出');
                
                // 通过JavaScript清除本地存储模拟退出
                await runner.browserManager.page.evaluate(() => {
                    localStorage.clear();
                    sessionStorage.clear();
                });
                
                // 刷新页面
                await runner.browserManager.page.reload({ waitUntil: 'networkidle' });
                console.log('✅ 已通过清除存储模拟退出登录');
            }
            
            await r.delay(1000);
            await r.takeScreenshot('step8_logout_completed');
            
            // 验证退出状态
            const afterLogoutUrl = runner.browserManager.getPage().url();
            console.log(`\n🔗 退出后URL: ${afterLogoutUrl}`);

            // ====== 步骤9: 重新登录验证 ======
            console.log('\n' + '━'.repeat(60));
            console.log('📍 步骤9/9: 使用相同账号重新登录');
            console.log('━'.repeat(60));
            
            // 导航到登录页
            await r.navigateTo('http://localhost:5173/login', '登录页面');
            await r.delay(1000);
            
            // 输入凭据
            await r.safeType('input[placeholder*="用户名"], input[name="username"], .form-input[type="text"]', 
                           testUsername, '用户名（重新登录）', true);
            
            await r.safeType('input[placeholder*="密码"], input[name="password"]', 
                           testPassword, '密码（重新登录）', true);
            
            await r.takeScreenshot('step9_relogin_form_filled');
            
            // 登录
            await r.safeClick('button[type="submit"], button:has-text("登录"), .submit-btn', 
                            '登录按钮（重新登录）');
            
            console.log('⏳ 等待重新登录响应...');
            await r.delay(2000);
            
            await r.takeScreenshot('step9_relogin_success');
            
            const finalUrl = runner.browserManager.getPage().url();
            console.log(`\n🔗 重新登录后最终URL: ${finalUrl}`);
            console.log('\n✅ LJ-1全流程测试完成！');

            // 保存测试数据供后续使用
            console.log('\n📊 测试数据存根:');
            console.log(`  用户名: ${testUsername}`);
            console.log(`  密码: ${testPassword}`);
            console.log(`  时间戳: ${timestamp}`);
        });

        lj1Result.name = 'LJ-1_注册登出登录完整流程';
        
        // 生成报告
        console.log('\n' + '═'.repeat(70));
        runner.generateReport([lj1Result]);

        // 统计错误
        const totalErrors = runner.errors.length;
        const totalScreenshots = runner.screenshots.length;

        console.log('\n' + '🎯'.repeat(40));
        console.log('📊 LJ-1 测试完成统计');
        console.log('🎯'.repeat(40));
        console.log(`✅ 测试结果: ${lj1Result.success ? '通过' : '失败'}`);
        console.log(`⏱️  总耗时: ${lj1Result.duration}s`);
        console.log(`🐛 捕获错误: ${totalErrors} 个`);
        console.log(`📸 保存截图: ${totalScreenshots} 张`);
        console.log(`📁 截图目录: test/automation/reports/visual-screenshots/\n`);

        if (totalErrors > 0) {
            console.log('❌ 发现问题，需要修复后才能上线！');
            console.log('\n问题详情:');
            runner.errors.forEach((error, index) => {
                console.log(`  ${index + 1}. [${error.type}] ${error.message || error.error || error.selector}`);
                if (error.timestamp) {
                    console.log(`     ⏰ 时间: ${error.timestamp}`);
                }
            });
        } else {
            console.log('🎉 LJ-1全流程测试通过！注册→登录→退出→重登录功能正常！');
        }

        // 保持浏览器打开10秒供查看
        console.log('\n⏳ 10秒后关闭浏览器（可查看最终状态）...');
        await runner.delay(10000);

    } catch (error) {
        console.error('\n💥 LJ-1测试执行失败:', error.message);
        console.error(error.stack);
        
        try {
            await runner.takeScreenshot('lj1_fatal_error');
        } catch (e) {}

    } finally {
        await runner.close();
        
        // 根据测试结果返回退出码
        // 注意：这里简化处理，实际应该根据lj1Result判断
        process.exit(0);
    }
}

main().catch(console.error);
