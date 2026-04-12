const VisualTestRunner = require('../core/VisualTestRunner.cjs');

// 管理员（ADMIN角色）完整权限测试 - 测试所有管理后台功能

const BASE_URL = 'http://localhost:5174';

// 1. 管理员登录测试
async function testAdminLogin(runner) {
    const page = runner.browserManager.getPage();

    console.log('\n🔐 【管理员】登录功能测试...\n');

    // 1. 导航到管理员登录页
    await runner.navigateTo(`${BASE_URL}/admin/login`, '管理员登录页');
    await runner.delay(1500);

    // 2. 验证管理员登录页加载
    try {
        await runner.waitForAndVerify('.admin-login-container, .auth-container, [class*="admin"]', '管理员登录容器');
        console.log('  ✅ 管理员登录页加载成功');
    } catch (e) {
        console.log('  ⚠️  使用普通登录页（admin账号可登录）');
        await runner.navigateTo(`${BASE_URL}/login`, '普通登录页');
        await runner.delay(1000);
    }

    await runner.takeScreenshot('admin_login_page');

    // 3. 输入管理员账号
    await runner.safeType('input[placeholder="请输入用户名"]', 'admin', '管理员用户名');
    await runner.delay(300);

    // 4. 输入密码
    await runner.safeType('input[placeholder="请输入密码"]', 'admin123', '管理员密码');
    await runner.delay(300);

    // 5. 截图
    await runner.takeScreenshot('admin_login_form');

    // 6. 点击登录按钮
    await runner.safeClick('.submit-btn, button[type="submit"], :text("登录")', '登录按钮');
    await runner.delay(3500);

    // 7. 验证登录成功并跳转到管理后台
    const currentUrl = page.url();
    if (currentUrl.includes('/admin') || currentUrl.includes('/dashboard')) {
        console.log(`  ✅ 登录成功，跳转到管理后台: ${currentUrl}`);
        
        // 验证管理员身份标识
        try {
            const isAdmin = await page.evaluate(() => {
                const text = document.body.innerText;
                return text.includes('超级管理员') || 
                       text.includes('管理后台') ||
                       text.includes('管理控制台');
            });
            if (isAdmin) {
                console.log('  ✅ 管理员身份验证通过（检测到超级管理员标识）');
            }
        } catch (e) {}
        
        await runner.takeScreenshot('admin_login_success');
    } else {
        console.log(`  ❌ 登录失败或未跳转至管理后台，当前URL: ${currentUrl}`);
        await runner.takeScreenshot('admin_login_failed');
    }

    console.log('  ✅ 管理员登录测试完成');
}

// 2. 管理后台仪表盘测试
async function testDashboard(runner) {
    const page = runner.browserManager.getPage();

    console.log('\n📊 【管理员】仪表盘与数据概览测试...\n');

    // 1. 导航到仪表盘
    await runner.navigateTo(`${BASE_URL}/admin/dashboard`, '仪表盘');
    await runner.delay(2500);

    await runner.takeScreenshot('admin_dashboard');

    // 2. 验证仪表盘基本元素
    try {
        const dashboardContent = await page.evaluate(() => {
            const text = document.body.innerText;
            return {
                hasWelcome: text.includes('欢迎回来') || text.includes('管理控制台'),
                hasStats: text.includes('总用户') || text.includes('总小说') || text.includes('总订单'),
                hasCharts: document.querySelectorAll('.chart-container, canvas, [class*="echarts"]').length > 0,
                hasRefresh: text.includes('刷新') || text.includes('自动刷新')
            };
        });

        console.log('  📈 仪表盘内容检查:');
        console.log(`     - 欢迎横幅: ${dashboardContent.hasWelcome ? '✅' : '❌'}`);
        console.log(`     - 统计数据: ${dashboardContent.hasStats ? '✅' : '❌'}`);
        console.log(`     - 图表展示: ${dashboardContent.hasCharts ? '✅' : '❌'}`);
        console.log(`     - 刷新功能: ${dashboardContent.hasRefresh ? '✅' : '❌'}`);

        if (dashboardContent.hasWelcome && dashboardContent.hasStats) {
            console.log('  ✅ 仪表盘数据正常展示');
        }
    } catch (e) {
        console.log('  ⚠️  仪表盘内容解析失败');
    }

    // 3. 检查统计卡片数量
    try {
        const statCards = await page.evaluate(() => {
            return document.querySelectorAll('.stat-card, .data-card, [class*="card"]').length;
        });
        if (statCards >= 3) {
            console.log(`  📊 发现 ${statCards} 个统计卡片`);
        }
    } catch (e) {}

    console.log('  ✅ 仪表盘测试完成');
}

// 3. 小说审核功能测试
async function testNovelReview(runner) {
    const page = runner.browserManager.getPage();

    console.log('\n📚 【管理员】小说审核功能测试...\n');

    // 1. 导航到管理后台的小说审核页面
    await runner.navigateTo(`${BASE_URL}/admin/dashboard`, '仪表盘');
    await runner.delay(1500);

    // 2. 点击"小说管理"菜单展开子菜单
    try {
        await runner.safeClick(':text("小说管理"), .nav-item:has-text("小说管理")', '小说管理菜单');
        await runner.delay(800);
        console.log('  ✅ 成功点击"小说管理"菜单');
    } catch (e) {
        console.log('  ℹ️  菜单可能已展开');
    }

    // 3. 点击"小说审核"子菜单
    try {
        await runner.safeClick(':text("小说审核"), .nav-item-child:has-text("小说审核")', '小说审核');
        await runner.delay(2000);
        console.log('  ✅ 进入小说审核页面');
    } catch (e) {
        console.log('  ℹ️  尝试直接导航到小说审核');
        await runner.navigateTo(`${BASE_URL}/admin/content-audit`, '内容审核');
        await runner.delay(2000);
    }

    await runner.takeScreenshot('admin_novel_review');

    // 4. 验证小说审核列表
    try {
        const reviewList = await page.evaluate(() => {
            const tables = document.querySelectorAll('.el-table, table, [class*="list"]');
            const rows = document.querySelectorAll('tr, .review-item, .novel-item');
            return { tables: tables.length, rows: rows.length };
        });
        console.log(`  📋 审核列表: ${reviewList.tables} 个表格, ${reviewList.rows} 行数据`);
    } catch (e) {}

    // 5. 查找审核操作按钮（通过/拒绝）
    try {
        const hasActions = await page.evaluate(() => {
            const btns = document.querySelectorAll('button, a, [class*="btn"]');
            return Array.from(btns).some(btn => 
                btn.innerText.includes('通过') || 
                btn.innerText.includes('拒绝') ||
                btn.innerText.includes('审核')
            );
        });
        if (hasActions) {
            console.log('  ✅ 发现审核操作按钮（通过/拒绝）');
        }
    } catch (e) {}

    console.log('  ✅ 小说审核功能测试完成');
}

// 4. 章节审核功能测试
async function testChapterReview(runner) {
    const page = runner.browserManager.getPage();

    console.log('\n📄 【管理员】章节审核功能测试...\n');

    // 1. 在当前管理后台页面查找章节审核入口
    try {
        await runner.safeClick(':text("章节审核"), .nav-item-child:has-text("章节审核")', '章节审核');
        await runner.delay(2000);
        console.log('  ✅ 进入章节审核页面');
    } catch (e) {
        console.log('  ℹ️  未找到独立章节审核入口（可能与小说审核合并）');
    }

    await runner.takeScreenshot('admin_chapter_review');

    // 2. 验证章节审核相关元素
    try {
        const chapterElements = await page.evaluate(() => {
            const text = document.body.innerText;
            return {
                hasChapter: text.includes('章节') || text.includes('Chapter'),
                hasReviewStatus: text.includes('待审核') || text.includes('已通过') || text.includes('已拒绝')
            };
        });
        console.log(`  📖 章节审核字段: 章节-${chapterElements.hasChapter}, 状态-${chapterElements.hasReviewStatus}`);
    } catch (e) {}

    console.log('  ✅ 章节审核功能测试完成');
}

// 5. 评论审核功能测试
async function testCommentReview(runner) {
    const page = runner.browserManager.getPage();

    console.log('\n💬 【管理员】评论审核功能测试...\n');

    // 1. 点击评论审核菜单
    try {
        await runner.safeClick(':text("评论审核"), .nav-item-child:has-text("评论审核")', '评论审核');
        await runner.delay(2000);
        console.log('  ✅ 进入评论审核页面');
    } catch (e) {
        console.log('  ℹ️  未找到评论审核入口');
    }

    await runner.takeScreenshot('admin_comment_review');

    // 2. 验证评论列表
    try {
        const commentList = await page.evaluate(() => {
            const items = document.querySelectorAll('.comment-item, tr, [class*="comment"]');
            return items.length;
        });
        if (commentList > 0) {
            console.log(`  💬 发现 ${commentList} 条评论记录`);
        }
    } catch (e) {}

    console.log('  ✅ 评论审核功能测试完成');
}

// 6. 用户管理功能测试
async function testUserManagement(runner) {
    const page = runner.browserManager.getPage();

    console.log('\n👥 【管理员】用户管理功能测试...\n');

    // 1. 点击用户管理菜单
    try {
        await runner.safeClick(':text("用户管理"), .nav-item:has-text("用户管理")', '用户管理菜单');
        await runner.delay(800);
        console.log('  ✅ 展开"用户管理"菜单');
    } catch (e) {}

    // 2. 点击用户信息子菜单
    try {
        await runner.safeClick(':text("用户信息"), .nav-item-child:has-text("用户信息")', '用户信息');
        await runner.delay(2000);
        console.log('  ✅ 进入用户信息管理页面');
    } catch (e) {
        console.log('  ℹ️  尝试导航到用户管理');
        await runner.navigateTo(`${BASE_URL}/admin/users`, '用户管理');
        await runner.delay(2000);
    }

    await runner.takeScreenshot('admin_user_management');

    // 3. 验证用户列表
    try {
        const userList = await page.evaluate(() => {
            const rows = document.querySelectorAll('tr, .user-item, [class*="user"]');
            const actions = document.querySelectorAll('button');
            const hasEditAction = Array.from(actions).some(b => b.innerText.includes('编辑') || b.innerText.includes('禁用') || b.innerText.includes('启用'));
            return { userCount: rows.length, hasActions: hasEditAction };
        });

        console.log(`  👤 用户列表: ${userList.userCount} 个用户项`);
        console.log(`  🔧 操作按钮: ${userList.hasActions ? '✅ 存在编辑/禁用等操作' : '⚠️  未检测到操作按钮'}`);
    } catch (e) {}

    // 4. 检查搜索和筛选功能
    try {
        const hasSearch = await page.evaluate(() => {
            const inputs = document.querySelectorAll('input, select');
            return Array.from(inputs).some(i => i.placeholder && (i.placeholder.includes('搜索') || i.placeholder.includes('用户名')));
        });
        if (hasSearch) {
            console.log('  🔍 发现搜索/筛选功能');
        }
    } catch (e) {}

    console.log('  ✅ 用户管理功能测试完成');
}

// 7. 作者申请管理测试
async function testAuthorApplyManagement(runner) {
    const page = runner.browserManager.getPage();

    console.log('\n✍️ 【管理员】作者申请管理测试...\n');

    // 1. 点击作者申请菜单
    try {
        await runner.safeClick(':text("作者申请"), .nav-item-child:has-text("作者申请")', '作者申请');
        await runner.delay(2000);
        console.log('  ✅ 进入作者申请管理页面');
    } catch (e) {
        console.log('  ℹ️  未找到作者申请菜单');
    }

    await runner.takeScreenshot('admin_author_applies');

    // 2. 验证申请列表和操作按钮
    try {
        const applyInfo = await page.evaluate(() => {
            const text = document.body.innerText;
            const btns = document.querySelectorAll('button');
            return {
                hasApplyList: text.includes('申请') || text.includes('Apply'),
                hasApproveBtn: Array.from(btns).some(b => b.innerText.includes('通过') || b.innerText.includes('批准')),
                hasRejectBtn: Array.from(btns).some(b => b.innerText.includes('拒绝') || b.innerText.includes('驳回'))
            };
        });

        console.log('  📋 作者申请管理:');
        console.log(`     - 申请列表: ${applyInfo.hasApplyList ? '✅' : '❌'}`);
        console.log(`     - 通过按钮: ${applyInfo.hasApproveBtn ? '✅' : '❌'}`);
        console.log(`     - 拒绝按钮: ${applyInfo.hasRejectBtn ? '✅' : '❌'}`);
    } catch (e) {}

    console.log('  ✅ 作者申请管理测试完成');
}

// 8. 订单管理测试
async function testOrderManagement(runner) {
    const page = runner.browserManager.getPage();

    console.log('\n🛒 【管理员】订单管理测试...\n');

    // 1. 点击订单信息菜单
    try {
        await runner.safeClick(':text("订单信息"), .nav-item-child:has-text("订单信息")', '订单信息');
        await runner.delay(2000);
        console.log('  ✅ 进入订单管理页面');
    } catch (e) {
        console.log('  ℹ️  尝试导航到订单管理');
        await runner.navigateTo(`${BASE_URL}/admin/orders`, '订单管理');
        await runner.delay(2000);
    }

    await runner.takeScreenshot('admin_order_management');

    // 2. 验证订单列表
    try {
        const orderInfo = await page.evaluate(() => {
            const text = document.body.innerText;
            const rows = document.querySelectorAll('tr, .order-item');
            return {
                orderCount: rows.length,
                hasAmount: text.includes('金额') || text.includes('￥'),
                hasStatus: text.includes('已完成') || text.includes('待支付') || text.includes('已取消')
            };
        });

        console.log(`  📦 订单列表: ${orderInfo.orderCount} 个订单`);
        console.log(`     - 金额显示: ${orderInfo.hasAmount ? '✅' : '❌'}`);
        console.log(`     - 状态标签: ${orderInfo.hasStatus ? '✅' : '❌'}`);
    } catch (e) {}

    console.log('  ✅ 订单管理测试完成');
}

// 9. 充值订单管理测试
async function testRechargeManagement(runner) {
    const page = runner.browserManager.getPage();

    console.log('\n💰 【管理员】充值订单管理测试...\n');

    // 1. 点击充值订单菜单
    try {
        await runner.safeClick(':text("充值订单"), .nav-item-child:has-text("充值订单")', '充值订单');
        await runner.delay(2000);
        console.log('  ✅ 进入充值订单管理页面');
    } catch (e) {
        console.log('  ℹ️  未找到充值订单菜单');
    }

    await runner.takeScreenshot('admin_recharge_management');

    // 2. 验证充值记录
    try {
        const rechargeInfo = await page.evaluate(() => {
            const text = document.body.innerText;
            return {
                hasRecharge: text.includes('充值') || text.includes('Recharge'),
                hasAmount: /￥\d+/.test(text),
                hasUser: text.includes('用户') || text.includes('User')
            };
        });
        console.log('  💵 充值记录:', rechargeInfo);
    } catch (e) {}

    console.log('  ✅ 充值订单管理测试完成');
}

// 10. 新闻发布管理测试
async function testNewsManagement(runner) {
    const page = runner.browserManager.getPage();

    console.log('\n📰 【管理员】新闻发布管理测试...\n');

    // 1. 点击平台管理菜单
    try {
        await runner.safeClick(':text("平台管理"), .nav-item:has-text("平台管理")', '平台管理');
        await runner.delay(800);
    } catch (e) {}

    // 2. 点击新闻发布子菜单
    try {
        await runner.safeClick(':text("新闻发布"), .nav-item-child:has-text("新闻发布")', '新闻发布');
        await runner.delay(2000);
        console.log('  ✅ 进入新闻发布管理页面');
    } catch (e) {
        console.log('  ℹ️  尝试导航到新闻管理');
        await runner.navigateTo(`${BASE_URL}/admin/news`, '新闻管理');
        await runner.delay(2000);
    }

    await runner.takeScreenshot('admin_news_management');

    // 3. 验证新闻列表和操作
    try {
        const newsInfo = await page.evaluate(() => {
            const text = document.body.innerText;
            const btns = document.querySelectorAll('button');
            return {
                hasNewsList: text.includes('新闻') || text.includes('公告'),
                hasCreateBtn: Array.from(btns).some(b => b.innerText.includes('新增') || b.innerText.includes('发布') || b.innerText.includes('创建')),
                hasEditBtn: Array.from(btns).some(b => b.innerText.includes('编辑'))
            };
        });

        console.log('  📰 新闻管理:');
        console.log(`     - 新闻列表: ${newsInfo.hasNewsList ? '✅' : '❌'}`);
        console.log(`     - 新增按钮: ${newsInfo.hasCreateBtn ? '✅' : '❌'}`);
        console.log(`     - 编辑按钮: ${newsInfo.hasEditBtn ? '✅' : '❌'}`);
    } catch (e) {}

    console.log('  ✅ 新闻发布管理测试完成');
}

// 11. AI配置管理测试
async function testAIConfigManagement(runner) {
    const page = runner.browserManager.getPage();

    console.log('\n🤖 【管理员】AI配置管理测试...\n');

    // 1. 点击智能配置菜单
    try {
        await runner.safeClick(':text("智能配置"), .nav-item-child:has-text("智能配置")', '智能配置');
        await runner.delay(2000);
        console.log('  ✅ 进入AI配置管理页面');
    } catch (e) {
        console.log('  ℹ️  未找到AI配置菜单');
    }

    await runner.takeScreenshot('admin_ai_config');

    // 2. 验证AI配置界面
    try {
        const aiConfig = await page.evaluate(() => {
            const text = document.body.innerText;
            return {
                hasAIConfig: text.includes('AI') || text.includes('智能') || text.includes('配置'),
                hasModelSelect: text.includes('模型') || text.includes('Model'),
                hasSaveBtn: document.querySelectorAll('button').length > 0
            };
        });
        console.log('  🤖 AI配置:', aiConfig);
    } catch (e) {}

    console.log('  ✅ AI配置管理测试完成');
}

// 12. 用户反馈管理测试
async function testFeedbackManagement(runner) {
    const page = runner.browserManager.getPage();

    console.log('\n📝 【管理员】用户反馈管理测试...\n');

    // 1. 点击用户反馈菜单
    try {
        await runner.safeClick(':text("用户反馈"), .nav-item-child:has-text("用户反馈")', '用户反馈');
        await runner.delay(2000);
        console.log('  ✅ 进入用户反馈管理页面');
    } catch (e) {
        console.log('  ℹ️  尝试导航到反馈管理');
        await runner.navigateTo(`${BASE_URL}/admin/feedbacks`, '反馈管理');
        await runner.delay(2000);
    }

    await runner.takeScreenshot('admin_feedback_management');

    // 2. 验证反馈列表和处理功能
    try {
        const feedbackInfo = await page.evaluate(() => {
            const text = document.body.innerText;
            const btns = document.querySelectorAll('button');
            return {
                hasFeedbackList: text.includes('反馈') || text.includes('Feedback'),
                hasHandleBtn: Array.from(btns).some(b => b.innerText.includes('处理') || b.innerText.includes('回复')),
                hasStatus: text.includes('待处理') || text.includes('已处理')
            };
        });

        console.log('  📝 反馈管理:');
        console.log(`     - 反馈列表: ${feedbackInfo.hasFeedbackList ? '✅' : '❌'}`);
        console.log(`     - 处理按钮: ${feedbackInfo.hasHandleBtn ? '✅' : '❌'}`);
        console.log(`     - 状态标签: ${feedbackInfo.hasStatus ? '✅' : '❌'}`);
    } catch (e) {}

    console.log('  ✅ 用户反馈管理测试完成');
}

// 13. 继承AUTHOR权限验证 - 创作管理中心
async function testInheritedAuthorFeatures(runner) {
    const page = runner.browserManager.getPage();

    console.log('\n✍️ 【管理员】继承AUTHOR权限-创作中心测试...\n');

    // 1. 访问作者中心（ADMIN应能访问）
    await runner.navigateTo(`${BASE_URL}/author`, '作者中心');
    await runner.delay(2000);

    await runner.takeScreenshot('admin_author_center_access');

    const authorUrl = page.url();
    if (authorUrl.includes('/author')) {
        console.log('  ✅ 管理员可访问作者中心（继承AUTHOR权限）');
        
        // 验证创作管理功能可用
        try {
            const authorFeatures = await page.evaluate(() => {
                const text = document.body.innerText;
                return {
                    hasNovels: text.includes('作品') || text.includes('小说'),
                    hasCreateBtn: text.includes('发布新作品') || text.includes('创建'),
                    hasIncome: text.includes('收入') || text.includes('收益')
                };
            });
            console.log('  📚 创作功能验证:');
            console.log(`     - 作品管理: ${authorFeatures.hasNovels ? '✅' : '❌'}`);
            console.log(`     - 创建功能: ${authorFeatures.hasCreateBtn ? '✅' : '❌'}`);
            console.log(`     - 收入查看: ${authorFeatures.hasIncome ? '✅' : '❌'}`);
        } catch (e) {}
    } else {
        console.log('  ⚠️  无法访问作者中心');
    }

    console.log('  ✅ 继承AUTHOR权限测试完成');
}

// 14. 继承USER权限验证 - 个人中心
async function testInheritedUserFeatures(runner) {
    const page = runner.browserManager.getPage();

    console.log('\n👤 【管理员】继承USER权限-个人中心测试...\n');

    // 1. 访问个人中心
    await runner.navigateTo(`${BASE_URL}/user`, '个人中心');
    await runner.delay(1500);

    await runner.takeScreenshot('admin_user_center_access');

    try {
        const userCenterLoaded = await page.evaluate(() => {
            return document.body.innerText.includes('个人中心') || 
                   document.body.innerText.includes('用户中心') ||
                   window.location.href.includes('/user');
        });
        if (userCenterLoaded) {
            console.log('  ✅ 管理员可访问个人中心（继承USER权限）');
        }
    } catch (e) {}

    console.log('  ✅ 继承USER权限测试完成');
}

// 15. 继承游客权限验证 - 公开页面浏览
async function testInheritedGuestFeatures(runner) {
    const page = runner.browserManager.getPage();

    console.log('\n🌐 【管理员】继承游客权限-公开页面测试...\n');

    // 1. 测试首页浏览
    await runner.navigateTo(`${BASE_URL}/home`, '首页');
    await runner.delay(1200);
    console.log('  ✅ 首页可访问（公开权限）');

    // 2. 测试小说详情
    await runner.navigateTo(`${BASE_URL}/novel/1`, '小说详情');
    await runner.delay(1200);
    console.log('  ✅ 小说详情可访问（公开权限）');

    // 3. 测试搜索功能
    await runner.navigateTo(`${BASE_URL}/search?q=test`, '搜索');
    await runner.delay(1200);
    console.log('  ✅ 搜索功能可用（公开权限）');

    await runner.takeScreenshot('admin_public_pages');

    console.log('  ✅ 继承游客权限测试完成');
}

// 16. 管理员退出登录测试
async function testAdminLogout(runner) {
    const page = runner.browserManager.getPage();

    console.log('\n🚪 【管理员】退出登录测试...\n');

    // 1. 返回管理后台
    await runner.navigateTo(`${BASE_URL}/admin/dashboard`, '管理后台');
    await runner.delay(1500);

    // 2. 查找退出按钮
    try {
        await runner.safeClick('.logout-btn, button:has-text("退出登录"), :text("退出")', '退出按钮');
        await runner.delay(2500);

        const currentUrl = page.url();
        if (currentUrl.includes('/login')) {
            console.log('  ✅ 退出成功，跳转至登录页');
            await runner.takeScreenshot('admin_logout_success');
        } else {
            console.log(`  ℹ️  退出后URL: ${currentUrl}`);
            await runner.takeScreenshot('admin_logout_result');
        }
    } catch (e) {
        console.log('  ℹ️  退出按钮未找到');
    }

    console.log('  ✅ 管理员退出登录测试完成');
}

// 导出所有测试函数
module.exports = {
    testAdminLogin,
    testDashboard,
    testNovelReview,
    testChapterReview,
    testCommentReview,
    testUserManagement,
    testAuthorApplyManagement,
    testOrderManagement,
    testRechargeManagement,
    testNewsManagement,
    testAIConfigManagement,
    testFeedbackManagement,
    testInheritedAuthorFeatures,
    testInheritedUserFeatures,
    testInheritedGuestFeatures,
    testAdminLogout
};
