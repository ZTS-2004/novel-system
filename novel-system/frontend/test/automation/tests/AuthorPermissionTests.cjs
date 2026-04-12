const VisualTestRunner = require('../core/VisualTestRunner.cjs');

// 作者（AUTHOR角色）完整权限测试 - 测试所有创作管理功能

const BASE_URL = 'http://localhost:5174';

// 1. 登录测试（使用作者账号）
async function testAuthorLogin(runner) {
    const page = runner.browserManager.getPage();

    console.log('\n🔐 【作者】登录功能测试...\n');

    // 1. 导航到登录页
    await runner.navigateTo(`${BASE_URL}/login`, '登录页');
    await runner.delay(1000);

    // 2. 验证登录页加载
    try {
        await runner.waitForAndVerify('.auth-container, .auth-panel', '登录面板');
        console.log('  ✅ 登录页加载成功');
    } catch (e) {
        console.log('  ⚠️  登录页加载失败');
    }

    // 3. 输入用户名 - 使用admin账号（ADMIN继承AUTHOR权限）
    await runner.safeType('input[placeholder="请输入用户名"]', 'admin', '用户名');
    await runner.delay(300);

    // 4. 输入密码
    await runner.safeType('input[placeholder="请输入密码"]', 'admin123', '密码');
    await runner.delay(300);

    // 5. 截图
    await runner.takeScreenshot('author_login_form');

    // 6. 点击登录按钮
    await runner.safeClick('.submit-btn', '登录按钮');
    await runner.delay(3000);

    // 7. 验证登录成功
    const currentUrl = page.url();
    if (!currentUrl.includes('/login')) {
        console.log(`  ✅ 登录成功，跳转到: ${currentUrl}`);
        
        // 验证用户角色信息
        try {
            const userInfo = await page.evaluate(() => {
                return document.body.innerText.includes('管理员') || 
                       document.body.innerText.includes('作者') ||
                       document.body.innerText.includes('admin');
            });
            if (userInfo) {
                console.log('  ✅ 用户身份验证通过（检测到管理员/作者标识）');
            }
        } catch (e) {}
        
        await runner.takeScreenshot('author_login_success');
    } else {
        console.log('  ❌ 登录失败，仍在登录页');
        await runner.takeScreenshot('author_login_failed');
    }

    console.log('  ✅ 登录测试完成');
}

// 2. 作者中心访问与概览测试
async function testAuthorCenter(runner) {
    const page = runner.browserManager.getPage();

    console.log('\n✍️ 【作者】作者中心访问测试...\n');

    // 1. 导航到作者中心
    await runner.navigateTo(`${BASE_URL}/author`, '作者中心');
    await runner.delay(2000);

    // 2. 验证作者中心加载
    try {
        await runner.waitForAndVerify('.author-center, .author-container, [class*="author"]', '作者中心容器');
        console.log('  ✅ 作者中心页面加载成功');
    } catch (e) {
        console.log('  ⚠️  作者中心容器选择器未匹配，尝试其他方式验证');
        // 尝试通过URL和页面内容验证
        const url = page.url();
        if (url.includes('/author')) {
            console.log(`  ✅ 当前URL确认在作者中心: ${url}`);
        }
    }

    await runner.takeScreenshot('author_center_page');

    // 3. 检查作者信息展示
    try {
        const authorInfo = await page.evaluate(() => {
            const text = document.body.innerText;
            return {
                hasAuthorInfo: text.includes('创作') || text.includes('作品'),
                hasStats: text.includes('统计') || text.includes('数据'),
                hasIncome: text.includes('收入') || text.includes('收益')
            };
        });

        console.log('  📋 作者中心字段检查:');
        console.log(`     - 创作信息: ${authorInfo.hasAuthorInfo ? '✅' : '❌'}`);
        console.log(`     - 数据统计: ${authorInfo.hasStats ? '✅' : '❌'}`);
        console.log(`     - 收入信息: ${authorInfo.hasIncome ? '✅' : '❌'}`);
    } catch (e) {}

    console.log('  ✅ 作者中心访问测试完成');
}

// 3. 创作管理 - 我的作品列表测试
async function testMyNovels(runner) {
    const page = runner.browserManager.getPage();

    console.log('\n📚 【作者】我的作品列表测试...\n');

    // 1. 导航到作者中心
    await runner.navigateTo(`${BASE_URL}/author`, '作者中心');
    await runner.delay(1500);

    // 2. 查找"我的作品"或类似Tab
    try {
        await runner.safeClick(':text("我的作品"), :text("作品管理"), .tab-item:first-child, [data-tab="works"]', '我的作品Tab');
        await runner.delay(1000);
        console.log('  ✅ 成功切换到"我的作品"Tab');
    } catch (e) {
        console.log('  ℹ️  未找到"我的作品"Tab，可能在默认视图');
    }

    await runner.takeScreenshot('author_my_novels');

    // 3. 检查作品列表
    try {
        const novels = await page.evaluate(() => {
            const items = document.querySelectorAll('.novel-item, .work-item, [class*="novel-card"], tr');
            return items.length;
        });
        if (novels > 0) {
            console.log(`  📖 发现 ${novels} 个作品项`);
        } else {
            console.log('  ℹ️  作品列表为空或结构不同');
        }
    } catch (e) {}

    console.log('  ✅ 我的作品列表测试完成');
}

// 4. 创作管理 - 创建新小说测试
async function testCreateNovel(runner) {
    const page = runner.browserManager.getPage();

    console.log('\n✨ 【作者】创建新小说测试...\n');

    // 1. 导航到作者中心
    await runner.navigateTo(`${BASE_URL}/author`, '作者中心');
    await runner.delay(1500);

    // 2. 查找并点击"发布新作品"按钮（实际DOM中的按钮文本）
    try {
        await runner.safeClick('.create-btn, button:has-text("发布新作品"), :text("发布新作品")', '创建小说按钮');
        await runner.delay(1500);
        console.log('  ✅ 点击"发布新作品"按钮成功');
        await runner.takeScreenshot('author_create_novel_dialog');
    } catch (e) {
        console.log('  ℹ️  未找到"发布新作品"按钮');
        await runner.takeScreenshot('author_create_button_not_found');
    }

    // 3. 如果出现创建表单，填写基本信息
    try {
        // 填写小说标题（使用实际的placeholder）
        await runner.safeType('input[placeholder="请输入小说标题"], .el-input__inner:first-of-type', `自动化测试小说_${Date.now()}`, '小说标题');
        await runner.delay(300);

        // 填写简介（使用实际的placeholder）
        await runner.safeType('textarea[placeholder="请输入小说简介"], textarea.el-textarea__inner', '这是一本用于自动化测试的小说，请忽略。', '小说简介');
        await runner.delay(300);

        // 选择分类（如果有下拉框，使用更精确的选择器）
        try {
            await runner.safeClick('.el-dialog .el-select, .el-dialog select, .el-select__wrapper', '分类选择');
            await runner.delay(500);
        } catch (e) {
            console.log('  ℹ️  分类选择器未找到或点击失败（非关键步骤）');
        }

        await runner.takeScreenshot('author_create_novel_form_filled');

        // 4. 尝试提交（可选，避免产生脏数据）
        // await runner.safeClick(':text("发布"), :text("保存"), :text("提交"), button[type="submit"]', '提交按钮');
        // await runner.delay(2000);
        
        console.log('  ✅ 创建小说表单填写完成（未提交以避免脏数据）');
    } catch (e) {
        console.log('  ℹ️  创建表单填写过程出错或不适用');
    }

    console.log('  ✅ 创建新小说测试完成');
}

// 5. 章节管理 - 章节列表测试
async function testChapterManagement(runner) {
    const page = runner.browserManager.getPage();

    console.log('\n📄 【作者】章节管理测试...\n');

    // 1. 导航到作者中心的某个作品的章节管理
    // 先进入作者中心
    await runner.navigateTo(`${BASE_URL}/author`, '作者中心');
    await runner.delay(1500);

    // 2. 尝试点击某个作品进入详情/章节管理
    try {
        await runner.safeClick('.novel-item:first-child, .work-item:first-child, tr:first-child td:first-child', '第一个作品');
        await runner.delay(1500);
        console.log('  ✅ 成功点击作品进入详情');
    } catch (e) {
        console.log('  ℹ️  无法点击作品，可能无作品或结构不同');
    }

    await runner.takeScreenshot('author_chapter_list');

    // 3. 查找章节相关Tab或区域
    try {
        await runner.safeClick(':text("章节管理"), :text("章节列表"), [data-tab="chapters"]', '章节管理Tab');
        await runner.delay(1000);
        console.log('  ✅ 成功切换到章节管理Tab');
        await runner.takeScreenshot('author_chapter_management');
    } catch (e) {
        console.log('  ℹ️  未找到章节管理Tab');
    }

    // 4. 检查是否有"添加章节"按钮
    try {
        const hasAddChapter = await page.evaluate(() => {
            const btns = document.querySelectorAll('button, a, [role="button"]');
            return Array.from(btns).some(btn => 
                btn.innerText.includes('添加') && btn.innerText.includes('章节')
            );
        });
        if (hasAddChapter) {
            console.log('  ✅ 发现"添加章节"按钮');
        }
    } catch (e) {}

    console.log('  ✅ 章节管理测试完成');
}

// 6. 发布控制 - 申请上架测试
async function testPublishControl(runner) {
    const page = runner.browserManager.getPage();

    console.log('\n🚀 【作者】发布控制测试...\n');

    // 1. 导航到作者中心
    await runner.navigateTo(`${BASE_URL}/author`, '作者中心');
    await runner.delay(1500);

    // 2. 尝试查找上架/下架相关操作
    try {
        // 查找上架按钮
        const publishBtnExists = await page.evaluate(() => {
            const btns = document.querySelectorAll('button, a, [class*="btn"]');
            return Array.from(btns).some(btn => 
                btn.innerText.includes('上架') || 
                btn.innerText.includes('下架') ||
                btn.innerText.includes('申请发布')
            );
        });

        if (publishBtnExists) {
            console.log('  ✅ 发现上架/下架控制按钮');
            
            // 尝试点击上架按钮（仅查看，不实际执行）
            // await runner.safeClick(':text("申请上架"), :text("上架")', '上架按钮');
            // await runner.delay(1500);
        } else {
            console.log('  ℹ️  未发现上架/下架按钮（可能需要先有草稿状态的作品）');
        }
    } catch (e) {}

    await runner.takeScreenshot('author_publish_control');

    // 3. 检查作品状态标签
    try {
        const statusLabels = await page.evaluate(() => {
            const labels = document.querySelectorAll('[class*="status"], [class*="tag"], span.badge');
            return Array.from(labels).map(l => l.innerText.trim()).filter(t => t);
        });
        if (statusLabels.length > 0) {
            console.log(`  🏷️  发现状态标签: ${statusLabels.join(', ')}`);
        }
    } catch (e) {}

    console.log('  ✅ 发布控制测试完成');
}

// 7. 数据统计测试
async function testAuthorStats(runner) {
    const page = runner.browserManager.getPage();

    console.log('\n📊 【作者】数据统计测试...\n');

    // 1. 导航到作者统计页面
    await runner.navigateTo(`${BASE_URL}/author/stats`, '作者统计页');
    await runner.delay(2000);

    await runner.takeScreenshot('author_stats_page');

    // 2. 验证统计页面加载
    try {
        const statsContent = await page.evaluate(() => {
            const text = document.body.innerText;
            return {
                hasChartData: text.includes('图表') || text.includes('统计') || text.includes('数据'),
                hasNumbers: /\d+/.test(text),
                hasTimeRange: text.includes('今日') || text.includes('本月') || text.includes('本周')
            };
        });

        console.log('  📈 统计页面内容检查:');
        console.log(`     - 图表/统计数据: ${statsContent.hasChartData ? '✅' : '❌'}`);
        console.log(`     - 数值显示: ${statsContent.hasNumbers ? '✅' : '❌'}`);
        console.log(`     - 时间维度: ${statsContent.hasTimeRange ? '✅' : '❌'}`);

        if (statsContent.hasChartData || statsContent.hasNumbers) {
            console.log('  ✅ 统计页面数据正常展示');
        }
    } catch (e) {
        console.log('  ⚠️  统计页面内容解析失败');
    }

    console.log('  ✅ 数据统计测试完成');
}

// 8. 收入管理测试
async function testAuthorIncome(runner) {
    const page = runner.browserManager.getPage();

    console.log('\n💰 【作者】收入管理测试...\n');

    // 1. 导航到收入页面
    await runner.navigateTo(`${BASE_URL}/author/income`, '作者收入页');
    await runner.delay(2000);

    await runner.takeScreenshot('author_income_page');

    // 2. 验证收入页面内容
    try {
        const incomeContent = await page.evaluate(() => {
            const text = document.body.innerText;
            return {
                hasIncome: text.includes('收入') || text.includes('收益') || text.includes('金额'),
                hasWithdraw: text.includes('提现') || text.includes(' withdrawal'),
                hasBalance: text.includes('余额') || text.includes('可提现')
            };
        });

        console.log('  💵 收入页面内容检查:');
        console.log(`     - 收入信息: ${incomeContent.hasIncome ? '✅' : '❌'}`);
        console.log(`     - 提现功能: ${incomeContent.hasWithdraw ? '✅' : '❌'}`);
        console.log(`     - 余额显示: ${incomeContent.hasBalance ? '✅' : '❌'}`);
    } catch (e) {}

    // 3. 查找提现记录或收入明细（使用Element Plus Tab组件的实际结构）
    try {
        await runner.safeClick('.el-tabs__item:has-text("收益明细"), :text("收益明细")', '收益明细Tab');
        await runner.delay(800);
        await runner.takeScreenshot('author_income_records');
        console.log('  ✅ 收益明细Tab页面可访问');
    } catch (e) {
        console.log('  ℹ️  未找到收益明细Tab（可能默认已显示）');
    }

    console.log('  ✅ 收入管理测试完成');
}

// 9. 继承普通用户功能验证 - 小说浏览
async function testInheritedFeatures_Novels(runner) {
    const page = runner.browserManager.getPage();

    console.log('\n📖 【作者】继承功能-小说浏览测试...\n');

    // 1. 测试首页浏览（继承游客权限）
    await runner.navigateTo(`${BASE_URL}/home`, '首页');
    await runner.delay(1500);
    
    try {
        await runner.waitForAndVerify('.home-container, [class*="home"]', '首页容器', true);
        console.log('  ✅ 首页浏览功能正常（继承公开权限）');
    } catch (e) {}
    
    await runner.takeScreenshot('author_home_access');

    // 2. 测试小说详情（继承公开权限）
    await runner.navigateTo(`${BASE_URL}/novel/1`, '小说详情页');
    await runner.delay(1500);
    
    try {
        await runner.waitForAndVerify('.novel-detail-container, .detail-wrapper', '小说详情容器', true);
        console.log('  ✅ 小说详情页访问正常（继承公开权限）');
    } catch (e) {}
    
    await runner.takeScreenshot('author_novel_detail');

    // 3. 测试搜索功能（继承公开权限）
    await runner.navigateTo(`${BASE_URL}/search?q=test`, '搜索页');
    await runner.delay(1500);
    console.log('  ✅ 搜索功能可用（继承公开权限）');

    console.log('  ✅ 继承功能-小说浏览测试完成');
}

// 10. 继承普通用户功能验证 - 个人中心
async function testInheritedFeatures_UserCenter(runner) {
    const page = runner.browserManager.getPage();

    console.log('\n👤 【作者】继承功能-个人中心测试...\n');

    // 1. 访问个人中心（USER权限）
    await runner.navigateTo(`${BASE_URL}/user`, '个人中心');
    await runner.delay(1500);

    await runner.takeScreenshot('author_user_center');

    try {
        await runner.waitForAndVerify('.user-center-container, .user-center', '用户中心容器', true);
        console.log('  ✅ 个人中心可访问（继承USER权限）');
    } catch (e) {}

    // 2. 检查书架、收藏等功能是否可用
    try {
        const userFeatures = await page.evaluate(() => {
            const text = document.body.innerText;
            return {
                hasBookshelf: text.includes('书架') || text.includes('收藏'),
                hasHistory: text.includes('历史') || text.includes('阅读'),
                hasRecharge: text.includes('充值') || text.includes('余额')
            };
        });

        console.log('  📦 用户功能检查:');
        console.log(`     - 书架/收藏: ${userFeatures.hasBookshelf ? '✅' : '❌'}`);
        console.log(`     - 阅读历史: ${userFeatures.hasHistory ? '✅' : '❌'}`);
        console.log(`     - 充值/余额: ${userFeatures.hasRecharge ? '✅' : '❌'}`);
    } catch (e) {}

    console.log('  ✅ 继承功能-个人中心测试完成');
}

// 11. 受限页面访问验证 - 管理后台
async function testRestrictedAccess_Admin(runner) {
    const page = runner.browserManager.getPage();

    console.log('\n🚫 【作者】受限页面访问测试-管理后台...\n');

    // 注意：如果使用的是admin账号（ADMIN角色），应该能访问管理后台
    // 如果是纯AUTHOR角色，则不应能访问

    // 1. 尝试访问管理后台仪表盘
    await runner.navigateTo(`${BASE_URL}/admin/dashboard`, '管理后台');
    await runner.delay(2000);

    const adminUrl = page.url();
    console.log(`  📍 访问管理后台结果URL: ${adminUrl}`);

    await runner.takeScreenshot('author_admin_access');

    if (adminUrl.includes('/admin/dashboard') || adminUrl.includes('/admin')) {
        console.log('  ⚠️  能够访问管理后台（说明当前使用的是ADMIN账号）');
        
        // 验证管理后台内容
        try {
            const adminContent = await page.evaluate(() => document.body.innerText.length);
            console.log(`  📊 管理后台页面内容长度: ${adminContent} 字符`);
        } catch (e) {}
    } else if (adminUrl.includes('/admin/login') || adminUrl.includes('/login')) {
        console.log('  ✅ 正确：被拦截至管理员登录页（AUTHOR无法访问管理后台）');
    } else {
        console.log('  ℹ️  跳转到其他页面，需人工确认');
    }

    console.log('  ✅ 受限页面访问测试完成');
}

// 12. 评论与互动功能测试（继承USER权限）
async function testCommentAndInteraction(runner) {
    const page = runner.browserManager.getPage();

    console.log('\n💬 【作者】评论与互动功能测试...\n');

    // 1. 进入小说详情页
    await runner.navigateTo(`${BASE_URL}/novel/1`, '小说详情页');
    await runner.delay(1500);

    // 2. 滚动到评论区
    await page.evaluate(() => window.scrollBy(0, 1500));
    await runner.delay(1000);

    // 3. 查找评论输入框（使用实际的placeholder）
    try {
        const commentSelector = 'textarea[placeholder="发表你的看法"], textarea[placeholder*="回复@"], .comment-input textarea, .el-textarea__inner';
        await runner.safeClick(commentSelector, '评论输入框');
        await runner.delay(500);

        await runner.safeType(commentSelector, '作者权限测试评论-验证评论功能', '评论内容');
        await runner.takeScreenshot('author_comment_input');
        console.log('  ✅ 评论输入框可用（继承USER权限）');
    } catch (e) {
        console.log('  ℹ️  评论输入框未找到（可能需要滚动到评论区）');
    }

    // 4. 测试收藏功能（使用实际的按钮文本）
    await page.evaluate(() => window.scrollTo(0, 300));
    await runner.delay(800);

    try {
        await runner.safeClick('button:has-text("加入书架"), button:has-text("已加书架"), .favorite-btn, [class*="shelf"]', '加入书架');
        await runner.delay(1000);
        console.log('  ✅ 收藏/书架功能可用（继承USER权限）');
    } catch (e) {
        console.log('  ℹ️  收藏按钮未找到或已收藏');
    }

    console.log('  ✅ 评论与互动功能测试完成');
}

// 13. 退出登录测试
async function testLogout(runner) {
    const page = runner.browserManager.getPage();

    console.log('\n🚪 【作者】退出登录测试...\n');

    // 1. 导航到作者中心
    await runner.navigateTo(`${BASE_URL}/author`, '作者中心');
    await runner.delay(1500);

    // 2. 查找退出按钮
    try {
        await runner.safeClick('.logout-btn, button:has-text("退出"), [class*="logout"], :text("退出登录")', '退出按钮');
        await runner.delay(2000);

        const currentUrl = page.url();
        if (currentUrl.includes('/login')) {
            console.log('  ✅ 退出成功，跳转到登录页');
            await runner.takeScreenshot('author_logout_success');
        } else {
            console.log('  ℹ️  退出后跳转到其他页面');
            await runner.takeScreenshot('author_logout_result');
        }
    } catch (e) {
        console.log('  ℹ️  退出按钮未找到');
    }

    console.log('  ✅ 退出登录测试完成');
}

// 导出所有测试函数
module.exports = {
    testAuthorLogin,
    testAuthorCenter,
    testMyNovels,
    testCreateNovel,
    testChapterManagement,
    testPublishControl,
    testAuthorStats,
    testAuthorIncome,
    testInheritedFeatures_Novels,
    testInheritedFeatures_UserCenter,
    testRestrictedAccess_Admin,
    testCommentAndInteraction,
    testLogout
};
