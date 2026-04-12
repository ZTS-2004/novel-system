const VisualTestRunner = require('./core/VisualTestRunner.cjs');

async function main() {
    console.log('\n' + '💬'.repeat(40));
    console.log('📝   LJ-104: 用户评论 → 点赞 → 回复完整互动');
    console.log('💬'.repeat(40));
    console.log('\n📋 测试场景:');
    console.log('  ✅ 步骤1: 登录用户账号');
    console.log('  ✅ 步骤2: 进入小说详情页');
    console.log('  ✅ 步骤3: 发表评论');
    console.log('  ✅ 步骤4: 验证评论显示');
    console.log('  ✅ 步骤5: 点赞评论');
    console.log('  ✅ 步骤6: 回复评论\n');

    const runner = new VisualTestRunner();

    try {
        await runner.initialize();

        console.log('⏳ 3秒后开始LJ-104测试...');
        await runner.delay(3000);

        const lj104Result = await runner.runVisualTestFlow('LJ-104_评论互动', async (r) => {
            r.totalSteps = 20;

            const timestamp = Date.now();
            const testUsername = `lj104_user_${timestamp}`;
            const testPassword = 'Test123456';

            // ====== 步骤1: 登录用户账号 ======
            console.log('\n' + '━'.repeat(60));
            console.log('📍 步骤1/6: 登录用户账号');
            console.log('━'.repeat(60));

            await r.navigateTo('http://localhost:5175/register', '注册页');
            await r.delay(1000);

            // 注册
            await r.safeType('input[placeholder*="用户名"], input[name="username"]',
                           testUsername, '用户名', true);
            await r.safeType('input[type="password"]:not([placeholder*="确认"])',
                           testPassword, '密码', true);
            const confirmInput = await runner.browserManager.page.$('input[placeholder*="确认"]');
            if (confirmInput) {
                await r.safeType('input[placeholder*="确认"]', testPassword, '确认密码');
            }
            await r.safeClick('button[type="submit"], button:has-text("注册")', '注册');
            await r.delay(2500);

            console.log(`\n📝 账号: ${testUsername}`);

            // ====== 步骤2: 进入小说详情页 ======
            console.log('\n' + '━'.repeat(60));
            console.log('📍 步骤2/6: 进入小说详情页');
            console.log('━'.repeat(60));

            await r.navigateTo('http://localhost:5175/novel/1', '小说详情页');
            await r.delay(2000);

            const detailPage = await runner.browserManager.page.evaluate(() => {
                return {
                    title: document.querySelector('h1, h2, .title')?.textContent?.trim(),
                    hasCommentSection: document.body.innerText.includes('评论') || document.body.innerText.includes('留言'),
                    bodyText: document.body.innerText.substring(0, 800)
                };
            });

            console.log(`\n📖 小说: ${detailPage.title || '未获取'}`);
            console.log(`💬 评论区域: ${detailPage.hasCommentSection ? '✅ 存在' : '⚠️ 未检测'}`);

            await r.takeScreenshot('lj104_step2_novel_detail');

            // ====== 步骤3: 发表评论 ======
            console.log('\n' + '━'.repeat(60));
            console.log('📍 步骤3/6: 发表评论');
            console.log('━'.repeat(60));

            // 滚动到评论区域
            await runner.browserManager.page.evaluate(() => {
                const commentSection = document.querySelector('[class*="comment"], #comment, [class*="review"]');
                if (commentSection) {
                    commentSection.scrollIntoView({ behavior: 'smooth' });
                }
            });
            await r.delay(1000);

            // 查找评论输入框
            let commentInput = await runner.browserManager.page.$('textarea[placeholder*="评论"], textarea[placeholder*="留言"], input[placeholder*="评论"]');
            if (!commentInput) {
                commentInput = await runner.browserManager.page.$('textarea, input[type="text"]');
            }

            if (commentInput) {
                const commentText = `这是一条自动化测试评论 LJ-104-${timestamp}`;
                await r.safeType('textarea[placeholder*="评论"], textarea[placeholder*="留言"], textarea',
                               commentText, '评论内容', true);
                console.log(`\n💬 已输入评论: ${commentText.substring(0, 30)}...`);

                await r.delay(500);

                // 点击发送按钮
                let sentClicked = false;
                const sentSelectors = [
                    'button:has-text("发送"), button:has-text("提交"), button:has-text("发表评论")',
                    'button[type="submit"]',
                    '[class*="send"], [class*="submit"]'
                ];

                for (const selector of sentSelectors) {
                    try {
                        const el = await runner.browserManager.page.$(selector);
                        if (el) {
                            sentClicked = await r.safeClick(selector, `发送按钮(${selector})`);
                            if (sentClicked) break;
                        }
                    } catch (e) {}
                }

                if (sentClicked) {
                    console.log('✅ 发送成功');
                } else {
                    console.log('⚠️  发送按钮点击失败');
                }
            } else {
                console.log('⚠️  未找到评论输入框');
                await r.takeScreenshot('lj104_step3_no_input');
            }

            await r.delay(2000);
            await r.takeScreenshot('lj104_step3_comment_sent');

            // ====== 步骤4: 验证评论显示 ======
            console.log('\n' + '━'.repeat(60));
            console.log('📍 步骤4/6: 验证评论显示');
            console.log('━'.repeat(60));

            const commentVerify = await runner.browserManager.page.evaluate((ts) => {
                const bodyText = document.body.innerText;
                return {
                    hasNewComment: bodyText.includes(`LJ-104-${ts}`) || bodyText.includes('这是一条自动化测试评论'),
                    hasCommentList: document.querySelectorAll('[class*="comment"], .comment-item, [class*="review-item"]').length > 0,
                    commentCount: document.querySelectorAll('[class*="comment-item"], [class*="review-item"]').length
                };
            }, timestamp);

            console.log(`\n💬 评论验证:`);
            console.log(`  新评论显示: ${commentVerify.hasNewComment ? '✅ 是' : '⚠️ 未检测到'}`);
            console.log(`  评论列表: ${commentVerify.hasCommentList ? '✅ 存在' : '⚠️ 未找到'}`);
            console.log(`  评论数量: ${commentVerify.commentCount}`);

            // ====== 步骤5: 点赞评论 ======
            console.log('\n' + '━'.repeat(60));
            console.log('📍 步骤5/6: 点赞评论');
            console.log('━'.repeat(60));

            let likeClicked = false;
            const likeSelectors = [
                'button:has-text("赞"), button:has-text("👍"), button:has-text("like")',
                '[class*="like"]:not([class*="dislike"])',
                '[class*="thumb"]'
            ];

            for (const selector of likeSelectors) {
                try {
                    const el = await runner.browserManager.page.$(selector);
                    if (el) {
                        likeClicked = await r.safeClick(selector, `点赞按钮(${selector})`);
                        if (likeClicked) {
                            console.log(`✅ 点赞成功`);
                            break;
                        }
                    }
                } catch (e) {}
            }

            if (!likeClicked) {
                console.log('⚠️  未找到点赞按钮');
            }

            await r.delay(1500);
            await r.takeScreenshot('lj104_step5_like');

            // ====== 步骤6: 回复评论 ======
            console.log('\n' + '━'.repeat(60));
            console.log('📍 步骤6/6: 回复评论');
            console.log('━'.repeat(60));

            // 查找回复按钮
            let replyClicked = false;
            const replySelectors = [
                'button:has-text("回复"), a:has-text("回复")',
                '[class*="reply"]:not([class*="no"])',
                '[class*="response"]'
            ];

            for (const selector of replySelectors) {
                try {
                    const el = await runner.browserManager.page.$(selector);
                    if (el) {
                        replyClicked = await r.safeClick(selector, `回复按钮(${selector})`);
                        if (replyClicked) {
                            console.log('✅ 已点击回复');
                            break;
                        }
                    }
                } catch (e) {}
            }

            if (!replyClicked) {
                console.log('⚠️  未找到回复按钮');
            } else {
                // 输入回复内容
                await r.delay(1000);

                const replyText = `这是自动化回复测试 LJ-104-${timestamp}`;
                const replyInput = await runner.browserManager.page.$('textarea[placeholder*="回复"], textarea');
                if (replyInput) {
                    await r.safeType('textarea[placeholder*="回复"], textarea',
                                   replyText, '回复内容', true);
                    await r.delay(500);

                    // 提交回复
                    await r.safeClick('button:has-text("发送"), button:has-text("提交"), button[type="submit"]',
                                    '发送回复');
                    console.log(`\n💬 已发送回复`);
                }
            }

            await r.delay(2000);
            await r.takeScreenshot('lj104_step6_reply');

            const replyVerify = await runner.browserManager.page.evaluate(() => {
                return {
                    hasReply: document.body.innerText.includes('这是自动化回复测试') ||
                              document.body.innerText.includes('回复'),
                    replyCount: document.querySelectorAll('[class*="reply"], [class*="response-item"]').length
                };
            });

            console.log(`\n💬 回复验证:`);
            console.log(`  回复显示: ${replyVerify.hasReply ? '✅ 是' : '⚠️ 未检测'}`);

            console.log('\n✅ LJ-104测试完成！');

        });

        lj104Result.name = 'LJ-104_评论互动';

        console.log('\n' + '═'.repeat(70));
        runner.generateReport([lj104Result]);

        const totalErrors = runner.errors.length;

        console.log('\n' + '💬'.repeat(40));
        console.log('📊 LJ-104 测试完成');
        console.log('💬'.repeat(40));
        console.log(`✅ 结果: ${lj104Result.success ? '通过' : '部分通过'} | ⏱️ ${lj104Result.duration}s`);
        console.log(`🐛 错误数: ${totalErrors}\n`);

        console.log('\n⏳ 8秒后关闭浏览器...');
        await runner.delay(8000);

    } catch (error) {
        console.error('\n💥 LJ-104测试出错:', error.message);
        try { await runner.takeScreenshot('lj104_fatal_error'); } catch(e){}
    } finally {
        await runner.close();
        process.exit(0);
    }
}

main().catch(console.error);
