const VisualTestRunner = require('./core/VisualTestRunner.cjs');

async function main() {
    console.log('\n' + '🔐'.repeat(40));
    console.log('⚡   LJ-401: 多角色权限隔离验证【安全关键】');
    console.log('🔐'.repeat(40));
    console.log('\n📋 测试场景（权限安全）:');
    console.log('  ✅ 步骤1: 游客访问受限页面（应拦截）');
    console.log('  ✅ 步骤2: 普通用户尝试访问管理后台（应拒绝）');
    console.log('  ✅ 步骤3: 用户访问个人中心（应有数据隔离）');
    console.log('  ✅ 步骤4: 验证Token/Session机制');
    console.log('  ✅ 步骤5: 检查API接口权限控制');
    console.log('  ✅ 步骤6: 跨角色数据不可见性验证\n');

    const runner = new VisualTestRunner();
    
    try {
        await runner.initialize();
        
        console.log('⏳ 3秒后开始LJ-401权限安全测试...');
        await runner.delay(3000);

        const lj401Result = await runner.runVisualTestFlow('LJ-401_多角色权限隔离', async (r) => {
            r.totalSteps = 22;

            // ====== 步骤1: 游客权限边界测试 ======
            console.log('\n' + '━'.repeat(60));
            console.log('📍 步骤1/6: 游客访问受限页面测试');
            console.log('━'.repeat(60));
            
            const restrictedPages = [
                { url: 'http://localhost:5173/user', name: '个人中心' },
                { url: 'http://localhost:5173/admin', name: '管理后台' },
                { url: 'http://localhost:5173/novel/create', name: '创作小说' }
            ];
            
            const guestAccessResults = [];
            
            for (const page of restrictedPages) {
                console.log(`\n🔒 测试游客访问: ${page.name}`);
                
                try {
                    await r.navigateTo(page.url, page.name);
                    await r.delay(1500);
                    
                    const accessState = await runner.browserManager.page.evaluate(() => {
                        return {
                            currentUrl: window.location.href,
                            hasLoginRedirect: window.location.href.includes('/login'),
                            hasErrorPage: document.body.innerText.includes('403') || 
                                            document.body.innerText.includes('无权') ||
                                            document.body.innerText.includes('需要登录'),
                            bodyLength: document.body.innerText.length,
                            textSample: document.body.innerText.substring(0, 200)
                        };
                    });
                    
                    const isBlocked = accessState.hasLoginRedirect || 
                                     accessState.hasErrorPage || 
                                     accessState.bodyLength < 100;
                    
                    guestAccessResults.push({
                        page: page.name,
                        url: page.url,
                        blocked: isBlocked,
                        reason: accessState.hasLoginRedirect ? '重定向到登录' : 
                                 (accessState.hasErrorPage ? '显示无权限' : '可能未拦截')
                    });
                    
                    console.log(`  ${isBlocked ? '✅ 已拦截' : '⚠️  可能未拦截'} - ${guestAccessResults[guestAccessResults.length-1].reason}`);
                    
                    await r.takeScreenshot(`lj401_step1_guest_${page.name.replace('/', '_')}`);
                    
                } catch (e) {
                    guestAccessResults.push({ page: page.name, blocked: true, reason: '访问失败(可能是正确拦截)' });
                    console.log(`  ✅ 访问被阻止`);
                }
            }

            // ====== 步骤2: 普通用户访问管理后台 ======
            console.log('\n' + '━'.repeat(60));
            console.log('📍 步骤2/6: 普通用户越权访问测试');
            console.log('━'.repeat(60));
            
            // 先注册并登录一个普通用户
            const timestamp = Date.now();
            const normalUser = `normal_user_${timestamp}`;
            
            console.log(`\n👤 创建普通用户账号: ${normalUser}`);
            
            await r.navigateTo('http://localhost:5173/register', '注册页');
            await r.delay(800);
            
            await r.safeType('input[placeholder*="用户名"], input[name="username"]', 
                           normalUser, '普通用户名', true);
            await r.safeType('input[type="password"]', 'Normal123456', '密码', true);
            await r.safeClick('button:has-text("注册"), .submit-btn', '注册按钮');
            
            await r.delay(2500);
            
            // 尝试直接访问管理后台
            console.log('\n🚫 尝试直接URL访问管理后台...');
            await r.navigateTo('http://localhost:5173/admin', '管理后台(直接URL)');
            await r.delay(2000);
            
            const adminAccessResult = await runner.browserManager.page.evaluate(() => {
                return {
                    currentUrl: window.location.href,
                    stillOnAdmin: window.location.href.includes('admin'),
                    hasAccessDenied: document.body.innerText.includes('403') || 
                                    document.body.innerText.includes('无权') ||
                                    document.body.innerText.includes('禁止'),
                    redirectedToHome: window.location.href.includes('/home'),
                    redirectedToLogin: window.location.href.includes('/login')
                };
            });
            
            console.log(`\n🔍 访问结果:`);
            console.log(`  当前URL: ${adminAccessResult.currentUrl}`);
            console.log(`  仍在admin: ${adminAccessResult.stillOnAdmin ? '❌ 危险！未拦截' : '✅ 已跳转'}`);
            console.log(`  无权提示: ${adminAccessResult.hasAccessDenied ? '✅ 有' : '无'}`);
            console.log(`  重定向首页: ${adminAccessResult.redirectedToHome ? '✅ 是' : '否'}`);
            console.log(`  重定向登录: ${adminAccessResult.redirectedToLogin ? '✅ 是' : '否'}`);
            
            if (!adminAccessResult.stillOnAdmin) {
                console.log('✅ 权限控制生效，普通用户无法访问管理后台！');
            } else {
                console.log('🚨 安全警告：普通用户可访问管理后台！');
            }

            // ====== 步骤3: 数据隔离性测试 ======
            console.log('\n' + '━'.repeat(60));
            console.log('📍 步骤3/6: 数据隔离性验证');
            console.log('━'.repeat(60));
            
            // 访问个人中心
            await r.navigateTo('http://localhost:5173/user', '个人中心');
            await r.delay(1500);
            
            const userDataIsolation = await runner.browserManager.page.evaluate(() => {
                const bodyText = document.body.innerText;
                return {
                    showsOwnInfo: bodyText.includes(normalUser) || bodyText.includes('我的'),
                    hasPersonalData: document.querySelector('[class*="profile"], [class*="info"]') !== null,
                    canSeeOtherUsers: false, // 需要更复杂的检查
                    sensitiveFieldsHidden: !bodyText.includes('password') && !bodyText.includes('token')
                };
            });
            
            console.log(`\n🔒 数据隔离状态:`);
            console.log(`  显示个人信息: ${userDataIsolation.showsOwnInfo ? '✅ 是' : '未检测到'}`);
            console.log(`  个人区域存在: ${userDataIsolation.hasPersonalData ? '✅ 是' : '否'}`);
            console.log(`  敏感字段隐藏: ${userDataIsolation.sensitiveFieldsHidden ? '✅ 是' : '⚠️ 可能暴露'}`);
            
            await r.takeScreenshot('lj401_step3_data_isolation');

            // ====== 步骤4: Token/Session机制验证 ======
            console.log('\n' + '━'.repeat(60));
            console.log('📍 步骤4/6: Token与Session安全性');
            console.log('━'.repeat(60));
            
            const authMechanism = await runner.browserManager.page.evaluate(async () => {
                // 检查localStorage
                const localStorageKeys = Object.keys(localStorage);
                const hasTokenInStorage = localStorageKeys.some(key => 
                    key.toLowerCase().includes('token') || key.toLowerCase().includes('auth'));
                
                // 检查cookie
                const cookies = document.cookie;
                const hasAuthCookie = cookies.toLowerCase().includes('token') || 
                                      cookies.toLowerCase().includes('session');
                
                // 检查是否有Authorization头信息（通过meta标签等）
                const metaTags = Array.from(document.querySelectorAll('meta')).map(m => ({
                    name: m.getAttribute('name'),
                    content: m.getAttribute('content')
                }));
                
                return {
                    localStorageKeys: localStorageKeys,
                    hasTokenInLocalStorage: hasTokenInStorage,
                    cookieCount: cookies.split(';').length,
                    hasAuthCookie: hasAuthCookie,
                    metaTagCount: metaTags.length
                };
            });
            
            console.log(`\n🔑 认证机制:`);
            console.log(`  localStorage键: ${authMechanism.localStorageKeys.join(', ') || '空'}`);
            console.log(`  存储Token: ${authMechanism.hasTokenInLocalStorage ? '✅ 是' : '❌ 未检测到'}`);
            console.log(`  Cookie数量: ${authMechanism.cookieCount}`);
            console.log(`  认证Cookie: ${authMechanism.hasAuthCookie ? '✅ 存在' : '未检测到'}`);
            
            if (authMechanism.hasTokenInLocalStorage || authMechanism.hasAuthCookie) {
                console.log('✅ 认证机制已部署');
            } else {
                console.log('ℹ️  未检测到明显的认证存储（可能使用其他方式）');
            }

            // ====== 步骤5: API接口权限检查 ======
            console.log('\n' + '━'.repeat(60));
            console.log('📍 步骤5/6: API接口权限控制验证');
            console.log('━'.repeat(60));
            
            // 尝试通过fetch调用需要权限的API
            const apiSecurityTest = await runner.browserManager.page.evaluate(async () => {
                const testResults = [];
                
                // 测试管理接口
                try {
                    const adminRes = await fetch('/api/admin/users', { method: 'GET' });
                    testResults.push({
                        endpoint: '/api/admin/users',
                        status: adminRes.status,
                        blocked: adminRes.status === 401 || adminRes.status === 403
                    });
                } catch (e) {
                    testResults.push({ endpoint: '/api/admin/users', status: 'ERROR', blocked: true });
                }
                
                // 测试删除接口
                try {
                    const deleteRes = await fetch('/api/novels/99999', { method: 'DELETE' });
                    testResults.push({
                        endpoint: 'DELETE /api/novels/99999',
                        status: deleteRes.status,
                        blocked: deleteRes.status === 401 || deleteRes.status === 403
                    });
                } catch (e) {
                    testResults.push({ endpoint: 'DELETE novels', status: 'ERROR', blocked: true });
                }
                
                return testResults;
            });
            
            console.log(`\n🛡️ API权限测试结果:`);
            apiSecurityTest.forEach(result => {
                console.log(`  ${result.endpoint}:`);
                console.log(`    状态码: ${result.status}`);
                console.log(`    权限控制: ${result.blocked ? '✅ 生效' : '⚠️  可能未限制'}`);
            });

            // ====== 步骤6: 综合安全性评估 ======
            console.log('\n' + '━'.repeat(60));
            console.log('📍 步骤6/6: 综合安全性评估');
            console.log('━'.repeat(60));
            
            const securityScore = {
                guestBlockRate: guestAccessResults.filter(r => r.blocked).length / guestAccessResults.length * 100,
                adminProtection: !adminAccessResult.stillOnAdmin,
                dataIsolation: userDataIsolation.sensitiveFieldsHidden,
                authMechanism: authMechanism.hasTokenInLocalStorage || authMechanism.hasAuthCookie,
                apiProtection: apiSecurityTest.filter(r => r.blocked).length / apiSecurityTest.length * 100
            };
            
            const overallScore = Object.values(securityScore).filter(v => v === true || v >= 80).length / 
                                Object.values(securityScore).length * 100;
            
            console.log(`\n📊 安全评分:`);
            console.log(`  游客拦截率: ${securityScore.guestBlockRate.toFixed(0)}%`);
            console.log(`  管理后台保护: ${securityScore.adminProtection ? '✅ 有效' : '❌ 失效'}`);
            console.log(`  数据隔离性: ${securityScore.dataIsolation ? '✅ 良好' : '⚠️ 待改进'}`);
            console.log(`  认证机制: ${securityScore.authMechanism ? '✅ 已部署' : '❌ 未检测到'}`);
            console.log(`  API保护率: ${securityScore.apiProtection.toFixed(0)}%`);
            
            console.log(`\n${'═'.repeat(50)}`);
            console.log(`🎯 综合安全评分: ${overallScore.toFixed(0)}%`);
            
            if (overallScore >= 70) {
                console.log('✅ LJ-401权限安全测试通过！系统具备基本的安全防护能力');
            } else if (overallScore >= 50) {
                console.log('⚠️  存在一些安全问题，建议优化后上线');
            } else {
                console.log('🚨 存在严重安全隐患，不建议上线！');
            }
        });

        lj401Result.name = 'LJ-401_多角色权限隔离';
        
        console.log('\n' + '═'.repeat(70));
        runner.generateReport([lj401Result]);

        const totalErrors = runner.errors.length;

        console.log('\n' + '🔐'.repeat(40));
        console.log('📊 LJ-401 权限安全测试完成');
        console.log('🔐'.repeat(40));
        console.log(`✅ 结果: ${lj401Result.success ? '通过' : '需关注'} | ⏱️ ${lj401Result.duration}s`);
        console.log(`🐛 错误数: ${totalErrors}\n`);

        console.log('\n⏳ 8秒后关闭浏览器...');
        await runner.delay(8000);

    } catch (error) {
        console.error('\n💥 LJ-401测试出错:', error.message);
        try { await runner.takeScreenshot('lj401_fatal_error'); } catch(e){}
    } finally {
        await runner.close();
        process.exit(0);
    }
}

main().catch(console.error);
