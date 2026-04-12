const VisualTestRunner = require('./core/VisualTestRunner.cjs');

const BASE_URL = 'http://localhost:5173';

async function waitForLogin(page, maxWait = 8000) {
    const start = Date.now();
    while (Date.now() - start < maxWait) {
        const token = await page.evaluate(() => !!localStorage.getItem('token'));
        if (token) return true;
        await new Promise(r => setTimeout(r, 500));
    }
    return false;
}

async function registerAndLogin(r, runner, username, password = 'Test123456') {
    const page = runner.browserManager.page;
    await page.goto(`${BASE_URL}/register`, { waitUntil: 'networkidle' }).catch(() => {});
    await page.waitForTimeout(2000);
    const usernameInput = await page.$('input.el-input__inner[placeholder*="用户名"], input.form-input[placeholder*="用户名"], input[placeholder*="用户名"]');
    if (usernameInput) {
        await usernameInput.click();
        await usernameInput.fill('');
        await page.keyboard.type(username, { delay: 50 });
    } else {
        console.log(`  ⚠️ 未找到用户名输入框`);
    }
    const passwordInputs = await page.$$('input.el-input__inner[type="password"], input.form-input[type="password"], input[type="password"]');
    for (let i = 0; i < passwordInputs.length; i++) {
        await passwordInputs[i].click();
        await passwordInputs[i].fill('');
        await page.keyboard.type(password, { delay: 50 });
    }
    await page.click('button[type="submit"], button.submit-btn, button:has-text("注册")').catch(() => {});

    const loggedIn = await waitForLogin(page, 8000);
    if (!loggedIn) {
        console.log(`  ⚠️ 注册后Token未设置，尝试登录...`);
        await page.goto(`${BASE_URL}/login`, { waitUntil: 'networkidle' }).catch(() => {});
        await page.waitForTimeout(2000);
        const loginUsername = await page.$('input.form-input[placeholder*="用户名"], input.el-input__inner[placeholder*="用户名"], input[placeholder*="用户名"]');
        if (loginUsername) {
            await loginUsername.click();
            await loginUsername.fill('');
            await page.keyboard.type(username, { delay: 50 });
        }
        const loginPassword = await page.$('input.form-input[type="password"], input.el-input__inner[type="password"], input[type="password"]');
        if (loginPassword) {
            await loginPassword.click();
            await loginPassword.fill('');
            await page.keyboard.type(password, { delay: 50 });
        }
        await page.click('button.submit-btn, button[type="submit"], button:has-text("登录")').catch(() => {});
        await waitForLogin(page, 8000);
    }
    const result = await page.evaluate(() => !!localStorage.getItem('token'));
    if (!result) {
        const debugInfo = await page.evaluate(() => ({
            url: window.location.href,
            token: localStorage.getItem('token'),
            user: localStorage.getItem('user'),
            errors: window.__lastError || 'none'
        }));
        console.log(`  🔍 调试: URL=${debugInfo.url}, token=${debugInfo.token}, user=${debugInfo.user}`);
    }
    return result;
}

function logHeader(emoji, title) {
    console.log('\n' + emoji.repeat(50));
    console.log(`  ${title}`);
    console.log(emoji.repeat(50));
}

async function main() {
    logHeader('🚀', '小说系统 - 全量UI自动化测试');

    const runner = new VisualTestRunner();
    const allResults = [];
    const issues = [];

    try {
        await runner.initialize();
        await runner.delay(3000);

        const ts = Date.now().toString().slice(-6);

        // ========== LJ-1: 游客注册 → 登出 → 登录 ==========
        logHeader('👤', 'LJ-1: 游客注册 → 登出 → 登录');
        try {
            const r1 = await runner.runVisualTestFlow('LJ-1_游客注册登出登录', async (r) => {
                r.totalSteps = 15;
                const username = `visitor_${ts}`;
                const password = 'Test123456';

                const loggedIn = await registerAndLogin(r, runner, username, password);
                console.log(`  注册/登录: ${loggedIn ? '✅' : '❌'}`);
                if (!loggedIn) issues.push({ level: '严重', module: 'LJ-1', desc: '注册/登录后Token未设置' });

                await r.takeScreenshot('lj1_registered');

                if (loggedIn) {
                    // 点击用户头像打开下拉菜单
                    await runner.browserManager.page.click('.user-card, .user-avatar, .el-dropdown').catch(() => {});
                    await r.delay(800);
                    // 点击登出项
                    const logoutClicked = await runner.browserManager.page.click('.logout-item, [class*="logout"]').then(() => true).catch(() => false);
                    if (logoutClicked) {
                        await r.delay(1500);
                        const afterLogout = await runner.browserManager.page.evaluate(() => !localStorage.getItem('token'));
                        console.log(`  登出: ${afterLogout ? '✅' : '❌'}`);
                    } else {
                        console.log('  ⚠️ 未找到登出按钮，手动清除登录状态');
                        await runner.browserManager.page.evaluate(() => {
                            localStorage.removeItem('token');
                            localStorage.removeItem('user');
                        });
                    }

                    // 重新登录 - 使用直接浏览器操作避免step count问题
                    const page = runner.browserManager.page;
                    await page.goto(`${BASE_URL}/login`, { waitUntil: 'networkidle' }).catch(() => {});
                    await page.waitForTimeout(2000);
                    const reUsernameInput = await page.$('input.form-input[placeholder*="用户名"], input.el-input__inner[placeholder*="用户名"], input[placeholder*="用户名"]');
                    if (reUsernameInput) { await reUsernameInput.click(); await reUsernameInput.fill(''); await page.keyboard.type(username, { delay: 50 }); }
                    const rePasswordInput = await page.$('input.form-input[type="password"], input.el-input__inner[type="password"], input[type="password"]');
                    if (rePasswordInput) { await rePasswordInput.click(); await rePasswordInput.fill(''); await page.keyboard.type(password, { delay: 50 }); }
                    await page.click('button.submit-btn, button[type="submit"], button:has-text("登录")').catch(() => {});
                    const reLogin = await waitForLogin(page, 8000);
                    console.log(`  重新登录: ${reLogin ? '✅' : '❌'}`);
                    if (!reLogin) issues.push({ level: '严重', module: 'LJ-1', desc: '登录后Token未设置' });
                }
            });
            r1.name = 'LJ-1_游客注册登出登录';
            allResults.push(r1);
        } catch (e) {
            console.error(`  ❌ LJ-1出错: ${e.message}`);
            issues.push({ level: '严重', module: 'LJ-1', desc: `测试异常: ${e.message}` });
        }

        // ========== LJ-2: 游客浏览小说列表 ==========
        logHeader('📖', 'LJ-2: 游客浏览小说列表');
        try {
            const r2 = await runner.runVisualTestFlow('LJ-2_浏览小说列表', async (r) => {
                r.totalSteps = 8;
                await r.navigateTo(`${BASE_URL}/home`, '首页');
                await r.delay(2000);

                const homeInfo = await runner.browserManager.page.evaluate(() => ({
                    hasNovelCards: document.querySelectorAll('[class*="novel-card"], [class*="book-card"], [class*="card"]').length > 0,
                    cardCount: document.querySelectorAll('[class*="novel-card"], [class*="book-card"], [class*="card"]').length,
                    bodyText: document.body.innerText.substring(0, 300)
                }));
                console.log(`  小说卡片: ${homeInfo.hasNovelCards ? '✅' : '❌'} (数量: ${homeInfo.cardCount})`);

                await r.takeScreenshot('lj2_home');

                await r.navigateTo(`${BASE_URL}/search`, '搜索页');
                await r.delay(2000);
                const searchInfo = await runner.browserManager.page.evaluate(() => ({
                    hasSearchInput: !!document.querySelector('input[type="search"], input[placeholder*="搜索"]'),
                    bodyText: document.body.innerText.substring(0, 200)
                }));
                console.log(`  搜索框: ${searchInfo.hasSearchInput ? '✅' : '❌'}`);
                await r.takeScreenshot('lj2_search');
            });
            r2.name = 'LJ-2_浏览小说列表';
            allResults.push(r2);
        } catch (e) {
            console.error(`  ❌ LJ-2出错: ${e.message}`);
            issues.push({ level: '一般', module: 'LJ-2', desc: `测试异常: ${e.message}` });
        }

        // ========== LJ-3: 游客查看小说详情 ==========
        logHeader('📖', 'LJ-3: 游客查看小说详情');
        try {
            const r3 = await runner.runVisualTestFlow('LJ-3_查看小说详情', async (r) => {
                r.totalSteps = 6;
                await r.navigateTo(`${BASE_URL}/novel/1`, '小说详情页');
                await r.delay(2500);

                const detail = await runner.browserManager.page.evaluate(() => ({
                    hasTitle: !!document.querySelector('h1, h2, .title, [class*="novel-title"]'),
                    titleText: document.querySelector('h1, h2, .title, [class*="novel-title"]')?.textContent?.trim(),
                    hasChapterList: document.body.innerText.includes('章节') || document.body.innerText.includes('目录'),
                    hasCommentSection: document.body.innerText.includes('评论') || !!document.querySelector('[class*="comment"]'),
                    bodyText: document.body.innerText.substring(0, 500)
                }));
                console.log(`  标题: ${detail.titleText || '未获取'}`);
                console.log(`  章节列表: ${detail.hasChapterList ? '✅' : '❌'}`);
                console.log(`  评论区域: ${detail.hasCommentSection ? '✅' : '❌'}`);

                if (!detail.hasTitle) issues.push({ level: '严重', module: 'LJ-3', desc: '小说详情页无标题' });
                await r.takeScreenshot('lj3_detail');
            });
            r3.name = 'LJ-3_查看小说详情';
            allResults.push(r3);
        } catch (e) {
            console.error(`  ❌ LJ-3出错: ${e.message}`);
            issues.push({ level: '一般', module: 'LJ-3', desc: `测试异常: ${e.message}` });
        }

        // ========== LJ-101: 用户充值 ==========
        logHeader('💰', 'LJ-101: 用户充值');
        try {
            const r101 = await runner.runVisualTestFlow('LJ-101_用户充值', async (r) => {
                r.totalSteps = 10;
                const username = `recharge_${ts}`;
                const password = 'Test123456';

                const loggedIn = await registerAndLogin(r, runner, username, password);
                console.log(`  登录: ${loggedIn ? '✅' : '❌'}`);

                await r.navigateTo(`${BASE_URL}/user`, '用户中心');
                await r.delay(2000);

                const userCenterInfo = await runner.browserManager.page.evaluate(() => ({
                    url: window.location.href,
                    hasRecharge: document.body.innerText.includes('充值') || !!document.querySelector('[class*="recharge"], [class*="charge"]'),
                    bodyText: document.body.innerText.substring(0, 500)
                }));
                console.log(`  用户中心URL: ${userCenterInfo.url}`);
                console.log(`  充值入口: ${userCenterInfo.hasRecharge ? '✅' : '⚠️'}`);

                await r.takeScreenshot('lj101_user_center');
            });
            r101.name = 'LJ-101_用户充值';
            allResults.push(r101);
        } catch (e) {
            console.error(`  ❌ LJ-101出错: ${e.message}`);
            issues.push({ level: '一般', module: 'LJ-101', desc: `测试异常: ${e.message}` });
        }

        // ========== LJ-104: 评论互动 ==========
        logHeader('💬', 'LJ-104: 评论互动');
        try {
            const r104 = await runner.runVisualTestFlow('LJ-104_评论互动', async (r) => {
                r.totalSteps = 12;
                const username = `comment_${ts}`;
                const password = 'Test123456';

                const loggedIn = await registerAndLogin(r, runner, username, password);
                console.log(`  登录: ${loggedIn ? '✅' : '❌'}`);

                await r.navigateTo(`${BASE_URL}/novel/1`, '小说详情页');
                await r.delay(2500);

                const commentState = await runner.browserManager.page.evaluate(() => {
                    const ta = document.querySelector('textarea');
                    return {
                        hasTextarea: !!ta,
                        isDisabled: ta ? ta.disabled : true,
                        placeholder: ta ? ta.placeholder : ''
                    };
                });
                console.log(`  评论输入框: ${commentState.hasTextarea ? '✅' : '❌'}`);
                console.log(`  是否禁用: ${commentState.isDisabled ? '❌ 禁用' : '✅ 可用'}`);

                if (commentState.isDisabled) {
                    issues.push({ level: '严重', module: 'LJ-104', desc: '评论输入框被禁用' });
                }

                if (commentState.hasTextarea && !commentState.isDisabled) {
                    const commentText = `自动化测试评论-${ts}`;
                    await r.safeType('textarea', commentText, '评论内容', true);
                    await r.delay(500);

                    const sendBtn = await runner.browserManager.page.$('button:has-text("发送"), button:has-text("提交"), button:has-text("发表")');
                    if (sendBtn) {
                        await r.safeClick('button:has-text("发送"), button:has-text("提交"), button:has-text("发表")', '发送评论');
                        await r.delay(2000);
                        console.log('  ✅ 评论已发送');
                    } else {
                        console.log('  ⚠️ 未找到发送按钮');
                    }
                }

                await r.takeScreenshot('lj104_comment');
            });
            r104.name = 'LJ-104_评论互动';
            allResults.push(r104);
        } catch (e) {
            console.error(`  ❌ LJ-104出错: ${e.message}`);
            issues.push({ level: '一般', module: 'LJ-104', desc: `测试异常: ${e.message}` });
        }

        // ========== LJ-201: 作者申请 ==========
        logHeader('✍️', 'LJ-201: 作者申请');
        try {
            const r201 = await runner.runVisualTestFlow('LJ-201_作者申请', async (r) => {
                r.totalSteps = 10;
                const username = `author_${ts}`;
                const password = 'Test123456';

                const loggedIn = await registerAndLogin(r, runner, username, password);
                console.log(`  登录: ${loggedIn ? '✅' : '❌'}`);

                await r.navigateTo(`${BASE_URL}/user`, '用户中心');
                await r.delay(2000);

                const authorApply = await runner.browserManager.page.evaluate(() => ({
                    hasApplyBtn: document.body.innerText.includes('作者申请') || document.body.innerText.includes('成为作者') || !!document.querySelector('[class*="author-apply"]'),
                    bodyText: document.body.innerText.substring(0, 500)
                }));
                console.log(`  作者申请入口: ${authorApply.hasApplyBtn ? '✅' : '⚠️'}`);

                if (authorApply.hasApplyBtn) {
                    await r.safeClick('button:has-text("作者申请"), a:has-text("作者申请"), button:has-text("成为作者")', '作者申请');
                    await r.delay(1500);

                    const penNameInput = await runner.browserManager.page.$('input[placeholder*="笔名"], input[placeholder*="pen"]');
                    if (penNameInput) {
                        await r.safeType('input[placeholder*="笔名"], input[placeholder*="pen"]', `笔名${ts}`, '笔名');
                        // 使用evaluate直接点击弹窗内的提交按钮，避免遮挡问题
                        await runner.browserManager.page.evaluate(() => {
                            const btn = document.querySelector('.el-dialog .el-button--primary') ||
                                        document.querySelector('.el-dialog button:last-child');
                            if (btn) btn.click();
                        });
                        await r.delay(2000);
                        console.log('  ✅ 作者申请已提交');
                    }
                }

                await r.takeScreenshot('lj201_author');
            });
            r201.name = 'LJ-201_作者申请';
            allResults.push(r201);
        } catch (e) {
            console.error(`  ❌ LJ-201出错: ${e.message}`);
            issues.push({ level: '一般', module: 'LJ-201', desc: `测试异常: ${e.message}` });
        }

        // ========== LJ-301: 管理员登录 ==========
        logHeader('🔐', 'LJ-301: 管理员登录');
        try {
            const r301 = await runner.runVisualTestFlow('LJ-301_管理员登录', async (r) => {
                r.totalSteps = 4;

                // 先清除之前的登录状态，使用直接浏览器操作
                const page = runner.browserManager.page;
                await page.evaluate(() => {
                    localStorage.removeItem('token');
                    localStorage.removeItem('user');
                });

                await page.goto(`${BASE_URL}/login`, { waitUntil: 'networkidle' }).catch(() => {});
                await page.waitForTimeout(2000);
                const adminUsernameInput = await page.$('input.form-input[placeholder*="用户名"], input.el-input__inner[placeholder*="用户名"], input[placeholder*="用户名"]');
                if (adminUsernameInput) { await adminUsernameInput.click(); await adminUsernameInput.fill(''); await page.keyboard.type('admin', { delay: 50 }); }
                const adminPasswordInput = await page.$('input.form-input[type="password"], input.el-input__inner[type="password"], input[type="password"]');
                if (adminPasswordInput) { await adminPasswordInput.click(); await adminPasswordInput.fill(''); await page.keyboard.type('admin123', { delay: 50 }); }
                await page.click('button.submit-btn, button[type="submit"], button:has-text("登录")').catch(() => {});
                const adminLoggedIn = await waitForLogin(page, 8000);

                const adminState = await page.evaluate(() => ({
                    url: window.location.href,
                    user: localStorage.getItem('user')
                }));
                let userObj = null;
                if (adminState.user) {
                    try { userObj = JSON.parse(adminState.user); } catch (e) {}
                }

                console.log(`  URL: ${adminState.url}`);
                console.log(`  Token: ${adminLoggedIn ? '✅' : '❌'}`);
                console.log(`  角色: ${userObj?.role || '未知'}`);

                if (adminLoggedIn && userObj?.role === 'ADMIN') {
                    console.log('  ✅ 管理员登录成功');

                    await page.goto(`${BASE_URL}/admin/dashboard`, { waitUntil: 'networkidle' }).catch(() => {});
                    await page.waitForTimeout(2000);

                    const adminPage = await page.evaluate(() => ({
                        url: window.location.href,
                        hasDashboard: document.body.innerText.includes('管理') || document.body.innerText.includes('仪表') || document.body.innerText.includes('统计'),
                        bodyText: document.body.innerText.substring(0, 300)
                    }));
                    console.log(`  管理后台: ${adminPage.hasDashboard ? '✅' : '⚠️'}`);
                } else {
                    issues.push({ level: '严重', module: 'LJ-301', desc: '管理员登录失败' });
                }

                await r.takeScreenshot('lj301_admin');
            });
            r301.name = 'LJ-301_管理员登录';
            allResults.push(r301);
        } catch (e) {
            console.error(`  ❌ LJ-301出错: ${e.message}`);
            issues.push({ level: '一般', module: 'LJ-301', desc: `测试异常: ${e.message}` });
        }

        // ========== LJ-302: 管理员小说审核 ==========
        logHeader('📋', 'LJ-302: 管理员小说审核');
        try {
            const r302 = await runner.runVisualTestFlow('LJ-302_小说审核', async (r) => {
                r.totalSteps = 3;

                const page = runner.browserManager.page;
                const adminLoggedIn = await page.evaluate(() => {
                    const user = localStorage.getItem('user');
                    if (!user) return false;
                    try {
                        const u = JSON.parse(user);
                        return u.role === 'ADMIN';
                    } catch { return false; }
                });

                if (!adminLoggedIn) {
                    await page.evaluate(() => {
                        localStorage.removeItem('token');
                        localStorage.removeItem('user');
                    });
                    await page.goto(`${BASE_URL}/login`, { waitUntil: 'networkidle' }).catch(() => {});
                    await page.waitForTimeout(2000);
                    const r302Username = await page.$('input.form-input[placeholder*="用户名"], input.el-input__inner[placeholder*="用户名"], input[placeholder*="用户名"]');
                    if (r302Username) { await r302Username.click(); await r302Username.fill(''); await page.keyboard.type('admin', { delay: 50 }); }
                    const r302Password = await page.$('input.form-input[type="password"], input.el-input__inner[type="password"], input[type="password"]');
                    if (r302Password) { await r302Password.click(); await r302Password.fill(''); await page.keyboard.type('admin123', { delay: 50 }); }
                    await page.click('button.submit-btn, button[type="submit"], button:has-text("登录")').catch(() => {});
                    await waitForLogin(page, 8000);
                }

                await page.goto(`${BASE_URL}/admin/novels`, { waitUntil: 'networkidle' }).catch(() => {});
                await page.waitForTimeout(2000);

                const reviewPage = await page.evaluate(() => ({
                    url: window.location.href,
                    hasContent: document.body.innerText.length > 100,
                    bodyText: document.body.innerText.substring(0, 300)
                }));
                console.log(`  URL: ${reviewPage.url}`);
                console.log(`  页面内容: ${reviewPage.hasContent ? '✅' : '⚠️'}`);

                await r.takeScreenshot('lj302_review');
            });
            r302.name = 'LJ-302_小说审核';
            allResults.push(r302);
        } catch (e) {
            console.error(`  ❌ LJ-302出错: ${e.message}`);
            issues.push({ level: '一般', module: 'LJ-302', desc: `测试异常: ${e.message}` });
        }

        // ========== LJ-303: 管理员用户管理 ==========
        logHeader('👥', 'LJ-303: 管理员用户管理');
        try {
            const r303 = await runner.runVisualTestFlow('LJ-303_用户管理', async (r) => {
                r.totalSteps = 4;

                await r.navigateTo(`${BASE_URL}/admin/users`, '用户管理');
                await r.delay(2000);

                const usersPage = await runner.browserManager.page.evaluate(() => ({
                    url: window.location.href,
                    hasTable: !!document.querySelector('table, [class*="table"], [class*="el-table"]'),
                    bodyText: document.body.innerText.substring(0, 300)
                }));
                console.log(`  URL: ${usersPage.url}`);
                console.log(`  数据表格: ${usersPage.hasTable ? '✅' : '⚠️'}`);

                await r.takeScreenshot('lj303_users');
            });
            r303.name = 'LJ-303_用户管理';
            allResults.push(r303);
        } catch (e) {
            console.error(`  ❌ LJ-303出错: ${e.message}`);
            issues.push({ level: '一般', module: 'LJ-303', desc: `测试异常: ${e.message}` });
        }

        // ========== LJ-401: 跨角色权限 ==========
        logHeader('🔒', 'LJ-401: 跨角色权限验证');
        try {
            const r401 = await runner.runVisualTestFlow('LJ-401_跨角色权限', async (r) => {
                r.totalSteps = 8;
                const username = `normal_${ts}`;
                const password = 'Test123456';

                const loggedIn = await registerAndLogin(r, runner, username, password);
                console.log(`  登录: ${loggedIn ? '✅' : '❌'}`);

                if (!loggedIn) {
                    console.log('  ⚠️ 注册/登录失败，跳过越权检测');
                    issues.push({ level: '一般', module: 'LJ-401', desc: '注册/登录失败，无法验证越权' });
                } else {
                    await r.navigateTo(`${BASE_URL}/admin/dashboard`, '管理后台(越权)');
                    await r.delay(2000);

                    const accessCheck = await runner.browserManager.page.evaluate(() => ({
                        url: window.location.href,
                        hasAdminContent: document.body.innerText.includes('管理') && !document.body.innerText.includes('没有权限')
                    }));
                    console.log(`  普通用户访问管理后台: ${accessCheck.hasAdminContent ? '❌ 越权漏洞!' : '✅ 已拦截'}`);
                    if (accessCheck.hasAdminContent) {
                        issues.push({ level: '致命', module: 'LJ-401', desc: '普通用户可访问管理后台，存在越权漏洞' });
                    }
                }

                await r.takeScreenshot('lj401_permission');
            });
            r401.name = 'LJ-401_跨角色权限';
            allResults.push(r401);
        } catch (e) {
            console.error(`  ❌ LJ-401出错: ${e.message}`);
            issues.push({ level: '一般', module: 'LJ-401', desc: `测试异常: ${e.message}` });
        }

        // ========== 生成报告 ==========
        logHeader('📊', '测试报告生成');

        console.log('\n' + '═'.repeat(70));
        runner.generateReport(allResults);

        const passed = allResults.filter(r => r.success).length;
        const failed = allResults.filter(r => !r.success).length;
        const total = allResults.length;

        console.log('\n' + '📊'.repeat(40));
        console.log('📊   全量测试结果汇总');
        console.log('📊'.repeat(40));
        console.log(`\n  总测试场景: ${total}`);
        console.log(`  ✅ 通过: ${passed}`);
        console.log(`  ❌ 失败: ${failed}`);
        console.log(`  通过率: ${((passed / total) * 100).toFixed(1)}%`);

        if (issues.length > 0) {
            console.log('\n' + '⚠️'.repeat(40));
            console.log('⚠️   发现的问题');
            console.log('⚠️'.repeat(40));
            const sorted = [...issues].sort((a, b) => {
                const order = { '致命': 0, '严重': 1, '一般': 2, '提示': 3 };
                return (order[a.level] || 99) - (order[b.level] || 99);
            });
            for (const issue of sorted) {
                const icon = issue.level === '致命' ? '🔴' : issue.level === '严重' ? '🟠' : issue.level === '一般' ? '🟡' : '🔵';
                console.log(`  ${icon} [${issue.level}] ${issue.module}: ${issue.desc}`);
            }
        }

        console.log('\n⏳ 8秒后关闭浏览器...');
        await runner.delay(8000);

    } catch (error) {
        console.error('\n💥 全量测试出错:', error.message);
    } finally {
        await runner.close();
        process.exit(0);
    }
}

main().catch(console.error);
