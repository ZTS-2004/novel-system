DELETE FROM `reading_history`;
DELETE FROM `favorite`;
DELETE FROM `purchase`;
DELETE FROM `order`;
DELETE FROM `comment`;
DELETE FROM `chapter`;
DELETE FROM `novel`;
DELETE FROM `category`;
DELETE FROM `user`;
DELETE FROM `recharge_package`;

INSERT INTO `user` (`id`, `username`, `password`, `role`, `balance`, `recharge_balance`, `gift_balance`, `status`, `pen_name`) VALUES
(1, 'admin', '$2a$10$1WoYaOZFOio7G7uBT2UuzOGjQhJcekmZ0b.PJ4T4cYSVCi2loAyoK', 2, 0.00, 0.00, 0.00, 1, NULL),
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

INSERT INTO `chapter` (`id`, `novel_id`, `title`, `content`, `chapter_order`, `word_count`, `price`, `is_free`, `status`) VALUES
(1, 1, '第一章 陨落的天才', '章节内容1...', 1, 3000, 10.00, 1, 1),
(2, 1, '第二章 退婚风波', '章节内容2...', 2, 3500, 10.00, 0, 1),
(3, 2, '第一章 山村少年', '章节内容3...', 1, 2800, 8.00, 1, 1);

INSERT INTO `purchase` (`id`, `order_no`, `user_id`, `novel_id`, `chapter_id`, `purchase_type`, `amount`, `status`) VALUES
(1, 'ORD20260412001', 3, 1, NULL, 1, 100.00, 1),
(2, 'ORD20260412002', 3, 1, 2, 2, 10.00, 1);

INSERT INTO `order` (`id`, `order_no`, `user_id`, `novel_id`, `chapter_id`, `order_type`, `total_amount`, `pay_amount`, `status`) VALUES
(1, 'ORD20260412001', 3, 1, NULL, 1, 100.00, 100.00, 1),
(2, 'ORD20260412002', 3, 1, 2, 2, 10.00, 10.00, 1);

INSERT INTO `favorite` (`id`, `user_id`, `novel_id`) VALUES
(1, 3, 1),
(2, 3, 2);

INSERT INTO `reading_history` (`id`, `user_id`, `novel_id`, `chapter_id`, `chapter_order`, `progress`) VALUES
(1, 3, 1, 1, 1, 100),
(2, 3, 1, 2, 2, 50);

INSERT INTO `comment` (`id`, `novel_id`, `user_id`, `content`, `like_count`, `status`) VALUES
(1, 1, 3, '非常好看！', 10, 1),
(2, 1, 3, '期待更新', 5, 1);

INSERT INTO `recharge_package` (`id`, `price`, `coins`, `bonus_coins`, `is_recommended`, `package_name`, `sort_order`, `status`) VALUES
(1, 10.00, 100, 10, 1, '新手礼包', 1, 1),
(2, 50.00, 500, 80, 0, '超值套餐', 2, 1);
