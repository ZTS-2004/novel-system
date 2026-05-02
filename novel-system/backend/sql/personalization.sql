-- 个性化用户信息
UPDATE `user` SET `pen_name` = NULL WHERE `id` = 1;
UPDATE `user` SET `username` = '张小明', `pen_name` = '天蚕土豆' WHERE `id` = 2;
UPDATE `user` SET `username` = '李小红', `pen_name` = NULL WHERE `id` = 3;

-- 添加新用户
INSERT INTO `user` (`id`, `username`, `password`, `role`, `balance`, `recharge_balance`, `gift_balance`, `status`, `pen_name`) VALUES
(4, '王大伟', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', 1, 200.00, 150.00, 50.00, 1, '唐家三少'),
(5, '陈小花', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', 0, 100.00, 80.00, 20.00, 1, NULL),
(6, '刘大力', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', 0, 50.00, 30.00, 20.00, 1, NULL),
(7, '赵小美', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', 1, 150.00, 120.00, 30.00, 1, '辰东'),
(8, '钱多多', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', 0, 200.00, 180.00, 20.00, 1, NULL);

-- 添加新小说
INSERT INTO `novel` (`id`, `title`, `category`, `intro`, `author_id`, `author_name`, `price`, `word_count`, `chapter_count`, `status`, `read_count`, `collect_count`, `rating`) VALUES
(4, '遮天', '玄幻', '一部关于九龙拉棺的玄幻史诗', 7, '辰东', 120.00, 150000, 3, 4, 8000, 300, 4.8),
(5, '斗罗大陆', '玄幻', '唐三的斗罗之路', 4, '唐家三少', 100.00, 120000, 2, 4, 6000, 250, 4.6),
(6, '都市修真', '都市', '都市中的修真者', 2, '天蚕土豆', 80.00, 90000, 2, 4, 4000, 180, 4.3),
(7, '星际穿越', '科幻', '人类探索宇宙的故事', 4, '唐家三少', 90.00, 100000, 2, 4, 3500, 160, 4.4),
(8, '乡村爱情', '都市', '乡村中的爱情故事', 7, '辰东', 60.00, 70000, 1, 4, 2500, 120, 4.0);

-- 添加新章节
INSERT INTO `chapter` (`id`, `novel_id`, `title`, `content`, `word_count`, `chapter_order`, `price`, `status`, `is_vip`, `read_count`) VALUES
(4, 1, '第三章 斗气大陆', '斗气大陆是一个充满斗气的世界...', 4000, 3, 15.00, 2, 1, 80),
(5, 2, '第二章 修仙入门', '韩立开始了他的修仙之旅...', 3500, 2, 10.00, 2, 1, 60),
(6, 3, '第一章 都市生活', '都市中的平凡生活...', 3000, 1, 0.00, 2, 0, 40),
(7, 4, '第一章 九龙拉棺', '神秘的九龙拉棺出现在太空中...', 4500, 1, 0.00, 2, 0, 120),
(8, 4, '第二章 北斗星域', '叶凡来到了北斗星域...', 4000, 2, 12.00, 2, 1, 90),
(9, 4, '第三章 古战场', '叶凡进入了古战场...', 4200, 3, 15.00, 2, 1, 70),
(10, 5, '第一章 武魂觉醒', '唐三的武魂觉醒了...', 3800, 1, 0.00, 2, 0, 100),
(11, 5, '第二章 诺丁学院', '唐三进入了诺丁学院...', 3600, 2, 10.00, 2, 1, 80),
(12, 6, '第一章 都市少年', '林凡是一个普通的都市少年...', 3200, 1, 0.00, 2, 0, 60),
(13, 6, '第二章 修真奇遇', '林凡遇到了一个修真者...', 3400, 2, 8.00, 2, 1, 40),
(14, 7, '第一章 星际航行', '人类开始了星际航行...', 3500, 1, 0.00, 2, 0, 50),
(15, 7, '第二章 外星文明', '人类发现了外星文明...', 3700, 2, 9.00, 2, 1, 30),
(16, 8, '第一章 乡村生活', '王小明回到了乡村...', 3000, 1, 0.00, 2, 0, 40);

-- 更新小说章节数
UPDATE `novel` SET `chapter_count` = 3 WHERE `id` = 1;
UPDATE `novel` SET `chapter_count` = 2 WHERE `id` = 2;
UPDATE `novel` SET `chapter_count` = 1 WHERE `id` = 3;
UPDATE `novel` SET `chapter_count` = 3 WHERE `id` = 4;
UPDATE `novel` SET `chapter_count` = 2 WHERE `id` = 5;
UPDATE `novel` SET `chapter_count` = 2 WHERE `id` = 6;
UPDATE `novel` SET `chapter_count` = 2 WHERE `id` = 7;
UPDATE `novel` SET `chapter_count` = 1 WHERE `id` = 8;

-- 增加阅读量和收藏量
UPDATE `novel` SET `read_count` = 10000, `collect_count` = 400, `rating` = 4.7 WHERE `id` = 1;
UPDATE `novel` SET `read_count` = 8000, `collect_count` = 300, `rating` = 4.5 WHERE `id` = 2;
UPDATE `novel` SET `read_count` = 5000, `collect_count` = 200, `rating` = 4.0 WHERE `id` = 3;

-- 添加新评论
INSERT INTO `comment` (`id`, `user_id`, `novel_id`, `content`, `parent_id`, `like_count`, `reply_count`, `status`, `reported`) VALUES
(3, 5, 1, '太精彩了，期待更新！', NULL, 15, 0, 1, 0),
(4, 6, 1, '作者文笔真好', NULL, 10, 0, 1, 0),
(5, 8, 2, '修仙题材的经典之作', NULL, 12, 0, 1, 0),
(6, 5, 3, '都市小说也很精彩', NULL, 8, 0, 1, 0),
(7, 6, 4, '九龙拉棺的设定太吸引人了', NULL, 20, 0, 1, 0),
(8, 8, 5, '斗罗大陆永远的神', NULL, 25, 0, 1, 0);

-- 添加新收藏
INSERT INTO `favorite` (`id`, `user_id`, `novel_id`) VALUES
(3, 5, 1),
(4, 5, 4),
(5, 6, 2),
(6, 6, 5),
(7, 8, 3),
(8, 8, 7);

-- 添加新阅读历史
INSERT INTO `reading_history` (`id`, `user_id`, `novel_id`, `chapter_id`, `chapter_order`, `progress`) VALUES
(3, 5, 1, 3, 3, 80),
(4, 5, 4, 2, 2, 60),
(5, 6, 2, 2, 2, 90),
(6, 6, 5, 2, 2, 70),
(7, 8, 3, 1, 1, 100),
(8, 8, 7, 2, 2, 50);

-- 添加新订单
INSERT INTO `order` (`id`, `order_no`, `user_id`, `novel_id`, `chapter_id`, `amount`, `order_type`, `payment_channel`, `status`) VALUES
(3, 'ORD20260412003', 5, 1, 3, 15.00, 1, 'BALANCE', 1),
(4, 'ORD20260412004', 5, 4, NULL, 120.00, 1, 'BALANCE', 1),
(5, 'ORD20260412005', 6, 2, 2, 10.00, 1, 'BALANCE', 1),
(6, 'ORD20260412006', 6, 5, NULL, 100.00, 1, 'BALANCE', 1),
(7, 'ORD20260412007', 8, 3, NULL, 50.00, 1, 'BALANCE', 1),
(8, 'ORD20260412008', 8, 7, 2, 9.00, 1, 'BALANCE', 1);

-- 添加新购买记录
INSERT INTO `purchase` (`id`, `user_id`, `novel_id`, `chapter_id`, `order_no`, `amount`, `purchase_type`, `status`) VALUES
(3, 5, 1, 3, 'ORD20260412003', 15.00, 2, 1),
(4, 5, 4, NULL, 'ORD20260412004', 120.00, 1, 1),
(5, 6, 2, 2, 'ORD20260412005', 10.00, 2, 1),
(6, 6, 5, NULL, 'ORD20260412006', 100.00, 1, 1),
(7, 8, 3, NULL, 'ORD20260412007', 50.00, 1, 1),
(8, 8, 7, 2, 'ORD20260412008', 9.00, 2, 1);

-- 添加新通知
INSERT INTO `notification` (`id`, `user_id`, `title`, `content`, `type`, `related_id`, `related_type`, `is_read`) VALUES
(2, 5, '新书推荐', '《遮天》已经更新，快来阅读吧！', 'SYSTEM', 4, 'NOVEL', 0),
(3, 6, '购买成功', '您已成功购买《斗罗大陆》', 'PURCHASE', 6, 'ORDER', 0),
(4, 8, '阅读提醒', '您正在阅读的《都市修真》已经更新', 'SYSTEM', 6, 'NOVEL', 0),
(5, 4, '作品审核通过', '您的作品《星际穿越》审核通过', 'REVIEW', 7, 'NOVEL', 0),
(6, 7, '作品审核通过', '您的作品《乡村爱情》审核通过', 'REVIEW', 8, 'NOVEL', 0);

-- 添加新充值记录
INSERT INTO `recharge` (`id`, `user_id`, `order_no`, `amount`, `actual_amount`, `payment_channel`, `status`, `pay_time`) VALUES
(2, 5, 'RCH20260412002', 200.00, 200.00, 'ALIPAY', 1, '2026-04-12 11:00:00'),
(3, 6, 'RCH20260412003', 100.00, 100.00, 'ALIPAY', 1, '2026-04-12 12:00:00'),
(4, 8, 'RCH20260412004', 150.00, 150.00, 'ALIPAY', 1, '2026-04-12 13:00:00');

-- 添加新作者申请
INSERT INTO `author_apply` (`id`, `user_id`, `pen_name`, `reason`, `status`) VALUES
(2, 4, '唐家三少', '知名网络作家', 1),
(3, 7, '辰东', '玄幻小说作家', 1);

-- 添加新反馈
INSERT INTO `feedback` (`id`, `user_id`, `username`, `type`, `priority`, `title`, `content`, `status`) VALUES
(2, 5, '陈小花', 'SUGGESTION', 1, '希望增加更多玄幻小说', '平台的玄幻小说太少了，希望能增加更多', 1),
(3, 6, '刘大力', 'BUG', 0, '章节加载缓慢', '部分章节加载速度较慢', 1),
(4, 8, '钱多多', 'SUGGESTION', 1, '希望增加夜间模式', '阅读时希望有夜间模式，保护眼睛', 0);

-- 更新平台钱包
UPDATE `platform_wallet` SET `total_income` = 5000.00, `total_withdrawal` = 2000.00, `total_platform_expense` = 1000.00, `balance` = 2000.00 WHERE `id` = 1;

-- 添加新闻
INSERT INTO `news` (`id`, `title`, `content`, `summary`, `category`, `status`, `publish_time`, `view_count`, `is_carousel`, `carousel_order`, `create_time`, `update_time`) VALUES
(1, '墨韵书阁新功能上线公告', '墨韵书阁全新改版上线，新增作者福利计划、作品推荐算法优化、阅读体验升级等多项功能，欢迎广大用户体验！', '墨韵书阁全新改版上线，多项新功能等你来体验', 'ANNOUNCEMENT', 1, '2026-03-31 20:05:48', 320, 1, 1, '2026-03-31 20:05:48', '2026-03-31 20:05:48'),
(2, '2026年度最受欢迎小说评选活动', '墨韵书阁2026年度最受欢迎小说评选活动正式启动！参与投票即有机会获得精美周边和阅读券，快来为你喜欢的作品投票吧！', '年度最受欢迎小说评选活动启动，投票赢好礼', 'ACTIVITY', 1, '2026-03-31 20:05:48', 280, 1, 2, '2026-03-31 20:05:48', '2026-03-31 20:05:48'),
(3, '作者福利计划再升级', '尊敬的平台作者：为感谢各位作者对墨韵书阁的贡献，我们再次升级了作者福利计划：1.全勤奖：每月更新满30天，奖励500元 2.完本奖：单本完结字数超过30万字，奖励1000元 3.签约奖：新签约作品，奖励500元起步 4.推荐奖：获得平台推荐的作品，额外奖励500-2000元 5.热销奖：月销量前10作品，奖励1000-5000元 详情请关注作者中心公告！', '作者福利计划全面升级，新增全勤奖、完本奖等多重奖励', 'ANNOUNCEMENT', 1, '2026-03-31 20:05:48', 560, 1, 3, '2026-03-31 20:05:48', '2026-03-31 20:05:48');
