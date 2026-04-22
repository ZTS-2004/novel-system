INSERT INTO `user` (`id`, `username`, `password`, `role`, `balance`, `recharge_balance`, `gift_balance`, `status`, `pen_name`) VALUES
(1, 'admin', '$2a$10$qX/TF1NmftjD1tI0SIyPtuMeo42jNGdCsCS64Drfq5zb9prn0z9hG', 2, 0.00, 0.00, 0.00, 1, NULL),
(2, 'author1', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', 1, 100.00, 80.00, 20.00, 1, '天蚕土豆'),
(3, 'reader1', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', 0, 50.00, 30.00, 20.00, 1, NULL);

INSERT INTO `category` (`id`, `name`, `description`, `sort_order`, `status`) VALUES
(1, '玄幻', '玄幻小说', 1, 1),
(2, '都市', '都市小说', 2, 1),
(3, '科幻', '科幻小说', 3, 1);

INSERT INTO `novel` (`id`, `title`, `category`, `intro`, `author_id`, `author_name`, `price`, `word_count`, `chapter_count`, `status`, `read_count`, `collect_count`, `rating`) VALUES
(1, '斗破苍穹', '玄幻', '这是一个玄幻故事', 2, '天蚕土豆', 100.00, 100000, 2, 4, 5000, 200, 4.5),
(2, '凡人修仙传', '玄幻', '修仙之路', 2, '天蚕土豆', 80.00, 80000, 1, 4, 3000, 150, 4.2),
(3, '都市之巅', '都市', '都市故事', 2, '天蚕土豆', 50.00, 50000, 0, 1, 1000, 50, 3.8);

INSERT INTO `chapter` (`id`, `novel_id`, `title`, `content`, `word_count`, `chapter_order`, `price`, `status`, `is_vip`, `read_count`) VALUES
(1, 1, '第一章 陨落的天才', '章节内容1...', 3000, 1, 0.00, 2, 0, 100),
(2, 1, '第二章 退婚风波', '章节内容2...', 3500, 2, 10.00, 2, 1, 50),
(3, 2, '第一章 山村少年', '章节内容3...', 2800, 1, 0.00, 2, 0, 30);

INSERT INTO `purchase` (`id`, `user_id`, `novel_id`, `chapter_id`, `order_no`, `amount`, `purchase_type`, `status`) VALUES
(1, 3, 1, NULL, 'ORD20260412001', 100.00, 1, 1),
(2, 3, 1, 2, 'ORD20260412002', 10.00, 2, 1);

INSERT INTO `order` (`id`, `order_no`, `user_id`, `novel_id`, `chapter_id`, `amount`, `order_type`, `payment_channel`, `status`) VALUES
(1, 'ORD20260412001', 3, 1, NULL, 100.00, 1, 'BALANCE', 1),
(2, 'ORD20260412002', 3, 1, 2, 10.00, 1, 'BALANCE', 1);

INSERT INTO `favorite` (`id`, `user_id`, `novel_id`) VALUES
(1, 3, 1),
(2, 3, 2);

INSERT INTO `reading_history` (`id`, `user_id`, `novel_id`, `chapter_id`, `chapter_order`, `progress`) VALUES
(1, 3, 1, 1, 1, 100),
(2, 3, 1, 2, 2, 50);

INSERT INTO `comment` (`id`, `user_id`, `novel_id`, `content`, `parent_id`, `like_count`, `reply_count`, `status`, `reported`) VALUES
(1, 3, 1, '非常好看！', NULL, 10, 0, 1, 0),
(2, 3, 1, '期待更新', NULL, 5, 0, 1, 0);

INSERT INTO `comment_like` (`id`, `user_id`, `comment_id`) VALUES
(1, 3, 1);

INSERT INTO `notification` (`id`, `user_id`, `title`, `content`, `type`, `related_id`, `related_type`, `is_read`) VALUES
(1, 3, '欢迎来到小说系统', '感谢您的注册，祝您阅读愉快！', 'SYSTEM', NULL, NULL, 0);

INSERT INTO `recharge` (`id`, `user_id`, `order_no`, `amount`, `actual_amount`, `payment_channel`, `status`, `pay_time`) VALUES
(1, 3, 'RCH20260412001', 100.00, 100.00, 'ALIPAY', 1, '2026-04-12 10:00:00');

INSERT INTO `author_apply` (`id`, `user_id`, `pen_name`, `reason`, `status`) VALUES
(1, 2, '天蚕土豆', '知名网络作家', 1);

INSERT INTO `feedback` (`id`, `user_id`, `username`, `type`, `priority`, `title`, `content`, `status`) VALUES
(1, 3, 'reader1', 'BUG', 0, '页面加载问题', '首页加载较慢', 0);

INSERT INTO `platform_wallet` (`id`, `total_income`, `total_withdrawal`, `total_platform_expense`, `balance`) VALUES
(1, 1000.00, 500.00, 300.00, 200.00);

INSERT INTO `recharge_package` (`id`, `name`, `amount`, `gift_amount`, `description`, `sort_order`, `status`) VALUES
(1, '新手礼包', 10.00, 10.00, '首次充值特惠', 1, 1),
(2, '超值套餐', 50.00, 80.00, '多送80%', 2, 1),
(3, '豪华套餐', 100.00, 200.00, '多送100%', 3, 1);

INSERT INTO `ai_quick_reply` (`id`, `keyword`, `content`, `priority`) VALUES
(1, '充值', '您可以前往个人中心-钱包进行充值操作', 1),
(2, '购买', '您可以在小说详情页购买单章或全本', 1);

INSERT INTO `news` (`id`, `title`, `content`, `type`, `status`, `publish_time`) VALUES
(1, '系统上线公告', '欢迎使用小说阅读系统', 'ANNOUNCEMENT', 1, '2026-04-01 10:00:00');