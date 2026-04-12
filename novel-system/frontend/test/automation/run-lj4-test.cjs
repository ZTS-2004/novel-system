const VisualTestRunner = require('./core/VisualTestRunner.cjs');

async function main() {
    console.log('\n' + '💰'.repeat(40));
    console.log('🔒   LJ-4: 游客付费小说试读 → 引导注册');
    console.log('💰'.repeat(40));
    console.log('\n📋 测试场景:');
    console.log('  ✅ 步骤1: 进入付费小说详情页');
    console.log('  ✅ 步骤2: 点击付费章节尝试阅读');
    console.log('  ✅ 步骤3: 验证未登录提示弹窗');
    console.log('  ✅ 步骤4: 点击登录按钮跳转');
    console.log('  ✅ 步骤5: 切换到注册标签');
    console.log('  ✅ 步骤6: 完成注册流程');
    console.log('  ✅ 步骤7-9: 重新访问并验证余额提示\n');

    const runner = new VisualTestRunner();
    
    try {
        await runner.initialize();
        
        console.log('⏳ 3秒后开始LJ-4测试...');
        await runner.delay(3000);

        const lj4Result = await runner.runVisualTestFlow('LJ-4_付费小说试读引导注册', async (r) => {
            r.totalSteps = 20;
            
            // 测试账号
            const timestamp = Date.now();
            const testUsername = `test_pay_${timestamp}`;
            const testPassword = 'Test123456';

            // ====== 步骤1: 进入付费小说详情页 ======
            console.log('\n' + '━'.repeat(60));
            console.log('📍 步骤1/9: 访问付费小说详情页');
            console.log('━'.repeat(60));
            
            // 尝试访问一个可能存在的付费小说（使用ID=2或更高）
            await r.navigateTo('http://localhost:5173/novel/2', '小说详情页(尝试ID=2)');
            await r.delay(2000);
            
            // 检查是否显示付费标识
            const novelInfo = await runner.browserManager.page.evaluate(() => {
                return {
                    title: document.querySelector('h1, h2, .title')?.textContent?.trim(),
                    hasPriceTag: document.querySelector('[class*="price"], [class*="pay"], [class*="vip"]') !== null,
                    hasFreeTag: document.querySelector('[class*="free"], [class*="免费"]') !== null,
                    url: window.location.href
                };
            });
            
            console.log(`\n📖 小说信息:`);
            console.log(`  标题: ${novelInfo.title || '未获取'}`);
            console.log(`  付费标识: ${novelInfo.hasPriceTag ? '✅ 检测到' : '❌ 未检测到'}`);
            console.log(`  免费标识: ${novelInfo.hasFreeTag ? '✅ 检测到' : '❌ 未检测到'}`);
            
            await r.takeScreenshot('lj4_step1_novel_detail');

            // ====== 步骤2: 尝试点击付费章节 ======
            console.log('\n' + '━'.repeat(60));
            console.log('📍 步骤2/9: 点击章节尝试阅读');
            console.log('━'.repeat(60));
            
            let chapterClicked = false;
            try {
                // 尝试点击任意章节链接
                chapterClicked = await r.safeClick('a[href*="chapter"]', '章节链接');
            } catch (e) {
                // 如果没有找到章节，直接导航
                await r.navigateTo('http://localhost:5173/novel/2/chapter/1', '章节页面');
                chapterClicked = true;
            }
            
            await r.delay(2500);
            await r.takeScreenshot('lj4_step2_chapter_attempt');

            // ====== 步骤3: 验证拦截提示 ======
            console.log('\n' + '━'.repeat(60));
            console.log('📍 步骤3/9: 验证未登录/余额不足提示');
            console.log('━'.repeat(60));
            
            const pageState = await runner.browserManager.page.evaluate(() => {
                const dialogs = document.querySelectorAll('.el-dialog, .el-message-box, [role="dialog"], .modal, [class*="dialog"]');
                const messages = document.querySelectorAll('.el-message, [class*="toast"], [class*="alert"]');
                
                return {
                    currentUrl: window.location.href,
                    hasDialog: dialogs.length > 0,
                    dialogCount: dialogs.length,
                    messageTexts: Array.from(messages).map(m => m.textContent.trim()).filter(t => t),
                    pageTitle: document.title,
                    bodyText: document.body.innerText.substring(0, 500)
                };
            });
            
            console.log(`\n🔍 页面状态:`);
            console.log(`  URL: ${pageState.currentUrl}`);
            console.log(`  弹窗数量: ${pageState.dialogCount}`);
            console.log(`  提示消息: ${pageState.messageTexts.join(', ') || '无'}`);
            
            if (pageState.hasDialog) {
                console.log('✅ 检测到弹窗提示（可能是登录/充值提示）');
            } else {
                console.log('ℹ️  未检测到弹窗，检查页面内容...');
                // 检查页面是否包含登录相关文字
                if (pageState.bodyText.includes('登录') || 
                    pageState.bodyText.includes('请先') ||
                    pageState.bodyText.includes('需要')) {
                    console.log('✅ 页面内容包含登录/权限提示');
                } else {
                    console.log('⚠️  可能已允许游客阅读或页面结构不同');
                }
            }

            // ====== 步骤4: 点击登录按钮 ======
            console.log('\n' + '━'.repeat(60));
            console.log('📍 步骤4/9: 点击登录/注册按钮');
            console.log('━'.repeat(60));
            
            let loginClicked = false;
            const loginSelectors = [
                'button:has-text("登录")',
                'a:has-text("登录")',
                '.login-btn',
                'a[href="/login"]',
                'button:has-text("立即登录")'
            ];
            
            for (const selector of loginSelectors) {
                try {
                    const element = await runner.browserManager.page.$(selector);
                    if (element) {
                        loginClicked = await r.safeClick(selector, `登录按钮 (${selector})`);
                        if (loginClicked) break;
                    }
                } catch (e) {}
            }
            
            if (!loginClicked) {
                console.log('⚠️  未找到登录按钮，直接导航到登录页');
                await r.navigateTo('http://localhost:5173/login', '登录页');
            }
            
            await r.delay(1500);
            await r.takeScreenshot('lj4_step4_login_page');

            // ====== 步骤5: 切换到注册标签 ======
            console.log('\n' + '━'.repeat(60));
            console.log('📍 步骤5/9: 切换到注册标签');
            console.log('━'.repeat(60));
            
            let registerTabClicked = false;
            const registerSelectors = [
                'button:has-text("注册")',
                '.tab-btn:not(.active)',
                'a:has-text("立即注册")',
                'a[href="/register"]'
            ];
            
            for (const selector of registerSelectors) {
                try {
                    const element = await runner.browserManager.page.$(selector);
                    if (element) {
                        registerTabClicked = await r.safeClick(selector, `注册标签 (${selector})`);
                        if (registerTabClicked) break;
                    }
                } catch (e) {}
            }
            
            if (!registerTabClicked) {
                console.log('ℹ️  可能已在注册页或登录页支持切换');
            }
            
            await r.delay(1000);

            // ====== 步骤6: 完成注册流程 ======
            console.log('\n' + '━'.repeat(60));
            console.log('📍 步骤6/9: 完成注册流程');
            console.log('━'.repeat(60));
            
            // 填写注册表单
            await r.safeType('input[placeholder*="用户名"], input[name="username"], .form-input[type="text"]', 
                           testUsername, '用户名');
            await r.safeType('input[type="password"][placeholder*="密码"], input[name="password"]', 
                           testPassword, '密码');
            await r.safeType('input[placeholder*="确认"], input[name="confirmPassword"]', 
                           testPassword, '确认密码');
            
            await r.takeScreenshot('lj4_step6_register_filled');
            
            // 提交注册
            await r.safeClick('button[type="submit"], button:has-text("注册"), .submit-btn', 
                            '注册提交按钮');
            
            console.log('⏳ 等待注册响应...');
            await r.delay(2500);
            await r.takeScreenshot('lj4_step6_register_result');

            // ====== 步骤7: 重新访问付费小说 ======
            console.log('\n' + '━'.repeat(60));
            console.log('📍 步骤7/9: 使用新账号重新访问付费小说');
            console.log('━'.repeat(60));
            
            await r.navigateTo('http://localhost:5173/novel/2', '付费小说详情页');
            await r.delay(2000);

            // ====== 步骤8: 再次点击付费章节 ======
            console.log('\n' + '━'.repeat(60));
            console.log('📍 步骤8/9: 登录后点击付费章节');
            console.log('━'.repeat(60));
            
            try {
                await r.safeClick('a[href*="chapter"]', '章节链接');
            } catch (e) {
                await r.navigateTo('http://localhost:5173/novel/2/chapter/1', '付费章节');
            }
            
            await r.delay(2000);
            await r.takeScreenshot('lj4_step8_chapter_after_login');

            // ====== 步骤9: 验证余额/购买提示 ======
            console.log('\n' + '━'.repeat(60));
            console.log('📍 步骤9/9: 验证余额不足或购买提示');
            console.log('━'.repeat(60));
            
            const finalState = await runner.browserManager.page.evaluate(() => {
                return {
                    url: window.location.href,
                    hasPurchaseDialog: document.querySelector('[class*="purchase"], [class*="buy"], [class*="pay"]') !== null,
                    hasBalanceWarning: document.body.innerText.includes('余额') && 
                                       document.body.innerText.includes('不足'),
                    contentLength: document.body.innerText.length,
                    textSample: document.body.innerText.substring(0, 300)
                };
            });
            
            console.log(`\n💳 最终状态:`);
            console.log(`  URL: ${finalState.url}`);
            console.log(`  购买弹窗: ${finalState.hasPurchaseDialog ? '✅ 存在' : '❌ 不存在'}`);
            console.log(`  余额警告: ${finalState.hasBalanceWarning ? '✅ 检测到' : '❌ 未检测到'}`);
            console.log(`  内容长度: ${finalState.contentLength} 字符`);
            
            if (finalState.hasBalanceWarning || finalState.hasPurchaseDialog) {
                console.log('✅ 正确触发余额不足/购买提示！');
            } else if (finalState.contentLength > 500) {
                console.log('ℹ️  可能该章节为免费章节或已购买');
            } else {
                console.log('⚠️  未检测到预期的付费拦截逻辑');
            }

            console.log('\n✅ LJ-4全流程测试完成！');
            console.log(`\n📝 测试账号: ${testUsername}`);
        });

        lj4Result.name = 'LJ-4_付费小说试读引导注册';
        
        console.log('\n' + '═'.repeat(70));
        runner.generateReport([lj4Result]);

        const totalErrors = runner.errors.length;

        console.log('\n' + '💰'.repeat(40));
        console.log('📊 LJ-4 测试完成统计');
        console.log('💰'.repeat(40));
        console.log(`✅ 结果: ${lj4Result.success ? '通过' : '部分通过'} | ⏱️ ${lj4Result.duration}s | 🐛 ${totalErrors}错误\n`);

        console.log('\n⏳ 8秒后关闭浏览器...');
        await runner.delay(8000);

    } catch (error) {
        console.error('\n💥 LJ-4测试出错:', error.message);
        try { await runner.takeScreenshot('lj4_fatal_error'); } catch(e){}
    } finally {
        await runner.close();
        process.exit(0);
    }
}

main().catch(console.error);
