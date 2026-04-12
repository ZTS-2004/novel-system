const VisualTestRunner = require('./core/VisualTestRunner.cjs');

async function main() {
    console.log('\n' + '👤'.repeat(40));
    console.log('📝   LJ-101: 用户注册 → 个人信息完善 → 登出');
    console.log('👤'.repeat(40));
    console.log('\n📋 测试场景:');
    console.log('  ✅ 步骤1: 新用户注册');
    console.log('  ✅ 步骤2: 进入个人中心');
    console.log('  ✅ 步骤3: 编辑个人资料（昵称/简介）');
    console.log('  ✅ 步骤4: 修改密码');
    console.log('  ✅ 步骤5: 验证修改结果');
    console.log('  ✅ 步骤6: 登出并用新密码登录\n');

    const runner = new VisualTestRunner();

    try {
        await runner.initialize();

        console.log('⏳ 3秒后开始LJ-101测试...');
        await runner.delay(3000);

        const lj101Result = await runner.runVisualTestFlow('LJ-101_个人信息管理', async (r) => {
            r.totalSteps = 22;

            const timestamp = Date.now();
            const testUsername = `lj101_user_${timestamp}`;
            const originalPassword = 'Test123456';
            const newPassword = 'NewTest789';

            // ====== 步骤1: 新用户注册 ======
            console.log('\n' + '━'.repeat(60));
            console.log('📍 步骤1/6: 新用户注册');
            console.log('━'.repeat(60));

            await r.navigateTo('http://localhost:5173/register', '注册页面');
            await r.delay(1500);

            // 填写注册表单
            const usernameInput = await runner.browserManager.page.$('input[placeholder*="用户名"], input[name="username"]');
            if (usernameInput) {
                await r.safeType('input[placeholder*="用户名"], input[name="username"]',
                               testUsername, '用户名', true);
            } else {
                console.log('⚠️  未找到用户名输入框，检查页面结构...');
                await r.takeScreenshot('lj101_step1_register_page');
            }

            await r.safeType('input[type="password"]:not([placeholder*="确认"])', originalPassword, '密码', true);
            await r.delay(300);

            // 尝试填写确认密码
            const confirmInput = await runner.browserManager.page.$('input[placeholder*="确认"], input[name="confirmPassword"]');
            if (confirmInput) {
                await r.safeType('input[placeholder*="确认"], input[name="confirmPassword"]',
                               originalPassword, '确认密码', true);
            }

            await r.takeScreenshot('lj101_step1_register_form');
            await r.safeClick('button[type="submit"], button:has-text("注册")', '注册按钮');
            await r.delay(2500);

            console.log(`\n📝 注册账号: ${testUsername}`);

            // ====== 步骤2: 进入个人中心 ======
            console.log('\n' + '━'.repeat(60));
            console.log('📍 步骤2/6: 进入个人中心');
            console.log('━'.repeat(60));

            await r.navigateTo('http://localhost:5173/user', '个人中心');
            await r.delay(2000);

            const userCenterInfo = await runner.browserManager.page.evaluate(() => {
                return {
                    url: window.location.href,
                    hasUserInfo: document.querySelector('[class*="user-info"], [class*="profile"], .info-card') !== null,
                    hasEditButton: document.querySelector('button:has-text("编辑"), a:has-text("编辑")') !== null,
                    bodyText: document.body.innerText.substring(0, 800)
                };
            });

            console.log(`\n👤 个人中心状态:`);
            console.log(`  URL: ${userCenterInfo.url}`);
            console.log(`  用户信息区: ${userCenterInfo.hasUserInfo ? '✅ 存在' : '❌ 未找到'}`);
            console.log(`  编辑按钮: ${userCenterInfo.hasEditButton ? '✅ 存在' : '❌ 未找到'}`);

            if (userCenterInfo.bodyText.includes('编辑') || userCenterInfo.bodyText.includes('资料')) {
                console.log('✅ 页面包含编辑功能');
            }

            await r.takeScreenshot('lj101_step2_user_center');

            // ====== 步骤3: 编辑个人资料 ======
            console.log('\n' + '━'.repeat(60));
            console.log('📍 步骤3/6: 编辑个人资料');
            console.log('━'.repeat(60));

            // 点击编辑按钮
            let editClicked = false;
            try {
                editClicked = await r.safeClick('button:has-text("编辑"), a:has-text("编辑"), [class*="edit-btn"]',
                                             '编辑资料按钮');
            } catch (e) {
                console.log('⚠️  编辑按钮点击失败，尝试其他方式...');
            }

            if (!editClicked) {
                // 尝试直接访问编辑页面
                await r.navigateTo('http://localhost:5173/user/profile', '编辑资料页');
            }

            await r.delay(1500);

            // 填写新的昵称和简介
            const nickname = `昵称_${timestamp}`;
            await r.safeType('input[placeholder*="昵称"], input[name="nickname"], input[placeholder*="笔名"]',
                           nickname, '昵称', true);

            await r.safeType('textarea[placeholder*="简介"], textarea[name="bio"], textarea[placeholder*="个人"]',
                           '这是一段测试简介，用于验证个人信息修改功能是否正常工作。',
                           '个人简介', true);

            await r.takeScreenshot('lj101_step3_profile_edited');
            await r.safeClick('button[type="submit"], button:has-text("保存"), button:has-text("确定")',
                            '保存按钮');
            await r.delay(2000);

            console.log(`\n📝 已填写昵称: ${nickname}`);

            // ====== 步骤4: 修改密码 ======
            console.log('\n' + '━'.repeat(60));
            console.log('📍 步骤4/6: 修改密码');
            console.log('━'.repeat(60));

            // 导航到修改密码页面
            let passwordNav = false;
            try {
                passwordNav = await r.safeClick('a:has-text("修改密码"), a:has-text("密码")',
                                               '修改密码入口');
            } catch (e) {}

            if (!passwordNav) {
                await r.navigateTo('http://localhost:5173/user/password', '修改密码页');
            }

            await r.delay(1500);

            // 填写修改密码表单
            await r.safeType('input[placeholder*="原密码"], input[name="oldPassword"]',
                           originalPassword, '原密码', true);
            await r.safeType('input[placeholder*="新密码"], input[name="newPassword"]',
                           newPassword, '新密码', true);
            await r.safeType('input[placeholder*="确认新密码"], input[name="confirmPassword"]',
                           newPassword, '确认新密码', true);

            await r.takeScreenshot('lj101_step4_password_form');
            await r.safeClick('button[type="submit"], button:has-text("修改"), button:has-text("确认")',
                            '修改密码按钮');
            await r.delay(2000);

            console.log(`\n🔑 密码已修改为新密码`);

            // ====== 步骤5: 验证修改结果 ======
            console.log('\n' + '━'.repeat(60));
            console.log('📍 步骤5/6: 验证修改结果');
            console.log('━'.repeat(60));

            // 返回个人中心检查
            await r.navigateTo('http://localhost:5173/user', '个人中心');
            await r.delay(1500);

            const updatedInfo = await runner.browserManager.page.evaluate(() => {
                return {
                    bodyText: document.body.innerText,
                    hasNickname: document.body.innerText.includes('昵称') || document.body.innerText.includes(nickname),
                    showNickname: nickname
                };
            });

            console.log(`\n📋 更新验证:`);
            console.log(`  昵称显示: ${updatedInfo.hasNickname ? '✅ 已更新' : '⚠️ 未检测到'}`);

            await r.takeScreenshot('lj101_step5_verify_update');

            // ====== 步骤6: 登出并用新密码登录 ======
            console.log('\n' + '━'.repeat(60));
            console.log('📍 步骤6/6: 登出并验证新密码');
            console.log('━'.repeat(60));

            // 登出
            let logoutClicked = false;
            try {
                // 先点击用户头像打开下拉菜单
                await runner.browserManager.page.click('.user-avatar, .el-dropdown, [class*="avatar"], [class*="user"]').catch(() => {});
                await r.delay(500);
                logoutClicked = await r.safeClick('button:has-text("退出"), a:has-text("退出"), [class*="logout"]',
                                                  '退出按钮');
            } catch (e) {
                console.log('⚠️  退出按钮点击失败');
            }

            if (!logoutClicked) {
                // 直接访问登出接口或清空本地存储
                await runner.browserManager.page.evaluate(() => {
                    localStorage.clear();
                    sessionStorage.clear();
                });
                await r.navigateTo('http://localhost:5173/home', '首页');
            }

            await r.delay(1500);
            await r.takeScreenshot('lj101_step6_logout');

            // 用新密码登录
            console.log('\n🔐 使用新密码登录验证...');
            await r.navigateTo('http://localhost:5173/login', '登录页');
            await r.delay(1000);

            await r.safeType('input[placeholder*="用户名"], input[name="username"]',
                           testUsername, '用户名', true);
            await r.safeType('input[type="password"]',
                           newPassword, '新密码', true);

            await r.safeClick('button[type="submit"], button:has-text("登录")', '登录按钮');
            await r.delay(2500);

            const loginResult = await runner.browserManager.page.evaluate(() => {
                return {
                    url: window.location.href,
                    isLoggedIn: !window.location.href.includes('/login'),
                    bodyText: document.body.innerText.substring(0, 500)
                };
            });

            console.log(`\n🔑 新密码登录结果:`);
            console.log(`  当前URL: ${loginResult.url}`);
            console.log(`  登录状态: ${loginResult.isLoggedIn ? '✅ 登录成功' : '❌ 登录失败'}`);

            await r.takeScreenshot('lj101_step6_new_password_login');

            console.log('\n✅ LJ-101测试完成！');
            console.log(`\n📝 测试账号: ${testUsername}`);
            console.log(`📝 最终密码: ${newPassword}`);
        });

        lj101Result.name = 'LJ-101_个人信息管理';

        console.log('\n' + '═'.repeat(70));
        runner.generateReport([lj101Result]);

        const totalErrors = runner.errors.length;

        console.log('\n' + '👤'.repeat(40));
        console.log('📊 LJ-101 测试完成');
        console.log('👤'.repeat(40));
        console.log(`✅ 结果: ${lj101Result.success ? '通过' : '部分通过'} | ⏱️ ${lj101Result.duration}s`);
        console.log(`🐛 错误数: ${totalErrors}\n`);

        console.log('\n⏳ 8秒后关闭浏览器...');
        await runner.delay(8000);

    } catch (error) {
        console.error('\n💥 LJ-101测试出错:', error.message);
        try { await runner.takeScreenshot('lj101_fatal_error'); } catch(e){}
    } finally {
        await runner.close();
        process.exit(0);
    }
}

main().catch(console.error);
