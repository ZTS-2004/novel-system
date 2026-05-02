-- =============================================
-- Novel System Database Schema
-- Database: novel_system
-- =============================================

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for user
-- ----------------------------
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `username` VARCHAR(50) NOT NULL,
    `password` VARCHAR(255) NOT NULL,
    `phone` VARCHAR(20) DEFAULT NULL,
    `email` VARCHAR(100) DEFAULT NULL,
    `role` TINYINT NOT NULL DEFAULT 0 COMMENT '0-普通用户, 1-作者, 2-管理员',
    `balance` DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '总余额（单位：元）',
    `recharge_balance` DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '充值余额（单位：元）',
    `gift_balance` DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '礼金余额（单位：元）',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态: 1-正常, 0-禁用',
    `gender` TINYINT DEFAULT NULL COMMENT '0-女, 1-男',
    `avatar` VARCHAR(500) DEFAULT NULL,
    `pen_name` VARCHAR(50) DEFAULT NULL COMMENT '作者笔名',
    `signature` VARCHAR(255) DEFAULT NULL COMMENT '个人签名',
    `last_login_time` DATETIME DEFAULT NULL,
    `last_login_ip` VARCHAR(50) DEFAULT NULL,
    `login_count` INT NOT NULL DEFAULT 0,
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- ----------------------------
-- Table structure for category
-- ----------------------------
DROP TABLE IF EXISTS `category`;
CREATE TABLE `category` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `name` VARCHAR(50) NOT NULL,
    `description` VARCHAR(255) DEFAULT NULL,
    `sort_order` INT NOT NULL DEFAULT 0,
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态: 1-启用, 0-禁用',
    `icon` VARCHAR(500) DEFAULT NULL,
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='小说分类表';

-- ----------------------------
-- Table structure for novel
-- ----------------------------
DROP TABLE IF EXISTS `novel`;
CREATE TABLE `novel` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `title` VARCHAR(100) NOT NULL,
    `cover` VARCHAR(500) DEFAULT NULL,
    `category` VARCHAR(50) DEFAULT NULL,
    `intro` TEXT DEFAULT NULL,
    `author_id` BIGINT NOT NULL,
    `author_name` VARCHAR(50) DEFAULT NULL,
    `price` DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    `word_count` INT NOT NULL DEFAULT 0,
    `chapter_count` INT NOT NULL DEFAULT 0,
    `status` TINYINT NOT NULL DEFAULT 0 COMMENT '小说状态: 0-待审核, 1-审核通过待发布, 2-已发布, 3-审核拒绝, 4-已上线, 5-已下架',
    `is_signed` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否签约: 0-否, 1-是',
    `is_completed` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否完结: 0-否, 1-是',
    `is_vip` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否VIP: 0-否, 1-是',
    `read_count` INT NOT NULL DEFAULT 0 COMMENT '阅读数',
    `collect_count` INT NOT NULL DEFAULT 0 COMMENT '收藏数',
    `recommend_count` INT NOT NULL DEFAULT 0 COMMENT '推荐数',
    `monthly_ticket_count` INT NOT NULL DEFAULT 0 COMMENT '月票数',
    `rating` DECIMAL(3,1) DEFAULT NULL,
    `rating_count` INT NOT NULL DEFAULT 0 COMMENT '评分人数',
    `review_reason` VARCHAR(500) DEFAULT NULL,
    `recommend_level` INT NOT NULL DEFAULT 0 COMMENT '推荐等级: 0-无, 1-普通, 2-精选, 3-热门',
    `recommend_weight` INT NOT NULL DEFAULT 0 COMMENT '推荐权重',
    `last_chapter_id` BIGINT DEFAULT NULL,
    `last_chapter_title` VARCHAR(100) DEFAULT NULL,
    `last_update_time` DATETIME DEFAULT NULL,
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_author_id` (`author_id`),
    KEY `idx_category` (`category`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='小说表';

-- ----------------------------
-- Table structure for chapter
-- ----------------------------
DROP TABLE IF EXISTS `chapter`;
CREATE TABLE `chapter` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `novel_id` BIGINT NOT NULL,
    `title` VARCHAR(100) NOT NULL,
    `content` LONGTEXT DEFAULT NULL,
    `chapter_order` INT NOT NULL DEFAULT 0,
    `word_count` INT NOT NULL DEFAULT 0,
    `price` DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    `is_free` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否免费: 0-否, 1-是',
    `is_vip` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否VIP: 0-否, 1-是',
    `status` TINYINT NOT NULL DEFAULT 0 COMMENT '章节状态: 0-待审核, 1-已发布, 2-审核拒绝',
    `word_count_status` INT DEFAULT NULL,
    `review_reason` VARCHAR(500) DEFAULT NULL,
    `publish_time` DATETIME DEFAULT NULL,
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `offline_reason` VARCHAR(500) DEFAULT NULL,
    `offline_operator_id` BIGINT DEFAULT NULL,
    `offline_time` DATETIME DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `idx_novel_id` (`novel_id`),
    KEY `idx_novel_order` (`novel_id`, `chapter_order`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='章节表';

-- ----------------------------
-- Table structure for purchase
-- ----------------------------
DROP TABLE IF EXISTS `purchase`;
CREATE TABLE `purchase` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `order_no` VARCHAR(64) NOT NULL,
    `user_id` BIGINT NOT NULL,
    `novel_id` BIGINT NOT NULL,
    `chapter_id` BIGINT DEFAULT NULL,
    `purchase_type` INT NOT NULL DEFAULT 1 COMMENT '1-整本购买, 2-单章购买',
    `amount` DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    `recharge_amount` DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    `gift_amount` DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    `payment_method` VARCHAR(20) DEFAULT NULL,
    `third_party_order_no` VARCHAR(64) DEFAULT NULL,
    `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态: 0-待支付, 1-已支付, 2-已取消',
    `is_waived` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否豁免: 0-否, 1-是',
    `cancel_reason` VARCHAR(500) DEFAULT NULL,
    `operate_id` BIGINT DEFAULT NULL,
    `payment_time` DATETIME DEFAULT NULL,
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_novel_id` (`novel_id`),
    KEY `idx_order_no` (`order_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='购买记录表';

-- ----------------------------
-- Table structure for order
-- ----------------------------
DROP TABLE IF EXISTS `order`;
CREATE TABLE `order` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `order_no` VARCHAR(64) NOT NULL,
    `user_id` BIGINT NOT NULL,
    `novel_id` BIGINT DEFAULT NULL,
    `chapter_id` BIGINT DEFAULT NULL,
    `order_type` INT NOT NULL DEFAULT 1 COMMENT '1-订阅, 2-充值, 3-打赏',
    `total_amount` DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    `pay_amount` DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    `recharge_amount` DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    `gift_amount` DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    `payment_method` VARCHAR(20) DEFAULT NULL,
    `third_party_order_no` VARCHAR(64) DEFAULT NULL,
    `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态: 0-待支付, 1-已支付, 2-已取消',
    `cancel_reason` VARCHAR(500) DEFAULT NULL,
    `operate_id` BIGINT DEFAULT NULL,
    `payment_time` DATETIME DEFAULT NULL,
    `expire_time` DATETIME DEFAULT NULL,
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_order_no` (`order_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';

-- ----------------------------
-- Table structure for comment
-- ----------------------------
DROP TABLE IF EXISTS `comment`;
CREATE TABLE `comment` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `novel_id` BIGINT NOT NULL,
    `user_id` BIGINT NOT NULL,
    `parent_id` BIGINT DEFAULT NULL,
    `content` TEXT NOT NULL,
    `like_count` INT NOT NULL DEFAULT 0,
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态: 1-正常, 0-禁用',
    `reported` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否被举报: 0-否, 1-是',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_novel_id` (`novel_id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评论表';

-- ----------------------------
-- Table structure for favorite
-- ----------------------------
DROP TABLE IF EXISTS `favorite`;
CREATE TABLE `favorite` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL,
    `novel_id` BIGINT NOT NULL,
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_novel_id` (`novel_id`),
    UNIQUE KEY `uk_user_novel` (`user_id`, `novel_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='收藏表';

-- ----------------------------
-- Table structure for reading_history
-- ----------------------------
DROP TABLE IF EXISTS `reading_history`;
CREATE TABLE `reading_history` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL,
    `novel_id` BIGINT NOT NULL,
    `chapter_id` BIGINT DEFAULT NULL,
    `chapter_order` INT DEFAULT NULL,
    `progress` INT DEFAULT NULL COMMENT '阅读进度百分比',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='阅读历史表';

-- ----------------------------
-- Table structure for recharge_package
-- ----------------------------
DROP TABLE IF EXISTS `recharge_package`;
CREATE TABLE `recharge_package` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `price` DECIMAL(10,2) NOT NULL,
    `coins` INT NOT NULL COMMENT '金币数量',
    `bonus_coins` INT NOT NULL DEFAULT 0 COMMENT '赠送金币',
    `is_recommended` TINYINT(1) NOT NULL DEFAULT 0,
    `package_name` VARCHAR(100) DEFAULT NULL,
    `sort_order` INT NOT NULL DEFAULT 0,
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态: 1-启用, 0-禁用',
    `deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除: 0-正常, 1-已删除',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='充值套餐表';

-- ----------------------------
-- Table structure for recharge
-- ----------------------------
DROP TABLE IF EXISTS `recharge`;
CREATE TABLE `recharge` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `order_no` VARCHAR(64) NOT NULL,
    `user_id` BIGINT NOT NULL,
    `package_id` BIGINT DEFAULT NULL,
    `amount` DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    `actual_amount` DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    `bonus` DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    `payment_method` VARCHAR(20) DEFAULT NULL,
    `payment_channel` VARCHAR(50) DEFAULT NULL,
    `third_party_order_no` VARCHAR(64) DEFAULT NULL,
    `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态: 0-待支付, 1-已支付, 2-已取消',
    `payment_time` DATETIME DEFAULT NULL,
    `expire_time` DATETIME DEFAULT NULL,
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_order_no` (`order_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='充值记录表';

-- ----------------------------
-- Table structure for author_apply
-- ----------------------------
DROP TABLE IF EXISTS `author_apply`;
CREATE TABLE `author_apply` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL,
    `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态: 0-待审核, 1-通过, 2-拒绝',
    `pen_name` VARCHAR(50) DEFAULT NULL,
    `reason` TEXT DEFAULT NULL,
    `reject_reason` VARCHAR(500) DEFAULT NULL,
    `admin_id` BIGINT DEFAULT NULL,
    `handle_time` DATETIME DEFAULT NULL,
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除: 0-正常, 1-已删除',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='作者申请表';

-- ----------------------------
-- Table structure for news
-- ----------------------------
DROP TABLE IF EXISTS `news`;
CREATE TABLE `news` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `title` VARCHAR(200) NOT NULL COMMENT '标题',
    `content` TEXT DEFAULT NULL COMMENT '正文内容',
    `summary` VARCHAR(500) DEFAULT NULL COMMENT '摘要',
    `cover_image` VARCHAR(500) DEFAULT NULL COMMENT '封面图片URL',
    `category` VARCHAR(50) DEFAULT NULL COMMENT '分类: ANNOUNCEMENT-系统公告, NEWS-新闻资讯, ACTIVITY-活动通知, MAINTENANCE-维护通知, OTHER-其他',
    `publish_time` DATETIME DEFAULT NULL COMMENT '发布时间',
    `view_count` INT NOT NULL DEFAULT 0 COMMENT '浏览量',
    `is_carousel` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否轮播: 0-否, 1-是',
    `carousel_order` INT NOT NULL DEFAULT 99 COMMENT '轮播排序（数值越小越靠前）',
    `redirect_url` VARCHAR(500) DEFAULT NULL COMMENT '跳转链接',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态: 0-草稿, 1-已发布, 2-已下架',
    `create_by` BIGINT DEFAULT NULL COMMENT '创建人ID',
    `update_by` BIGINT DEFAULT NULL COMMENT '更新人ID',
    `deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除: 0-正常, 1-已删除',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_category` (`category`),
    KEY `idx_status` (`status`),
    KEY `idx_is_carousel` (`is_carousel`),
    KEY `idx_publish_time` (`publish_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='新闻公告表';

-- ----------------------------
-- Table structure for notification
-- ----------------------------
DROP TABLE IF EXISTS `notification`;
CREATE TABLE `notification` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `title` VARCHAR(200) NOT NULL,
    `content` TEXT DEFAULT NULL,
    `type` VARCHAR(20) DEFAULT NULL,
    `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态: 0-草稿, 1-已发布',
    `publish_time` DATETIME DEFAULT NULL,
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='通知表';

-- ----------------------------
-- Table structure for operation_log
-- ----------------------------
DROP TABLE IF EXISTS `operation_log`;
CREATE TABLE `operation_log` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `admin_id` BIGINT NOT NULL,
    `action` VARCHAR(100) NOT NULL,
    `target_type` VARCHAR(50) DEFAULT NULL,
    `target_id` BIGINT DEFAULT NULL,
    `detail` TEXT DEFAULT NULL,
    `ip` VARCHAR(50) DEFAULT NULL,
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_admin_id` (`admin_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';

-- ----------------------------
-- Table structure for comment_like
-- ----------------------------
DROP TABLE IF EXISTS `comment_like`;
CREATE TABLE `comment_like` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `comment_id` BIGINT NOT NULL,
    `user_id` BIGINT NOT NULL,
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_comment_user` (`comment_id`, `user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评论点赞表';

-- ----------------------------
-- Table structure for feedback
-- ----------------------------
DROP TABLE IF EXISTS `feedback`;
CREATE TABLE `feedback` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL,
    `type` VARCHAR(20) DEFAULT NULL COMMENT '反馈类型',
    `title` VARCHAR(200) NOT NULL,
    `content` TEXT DEFAULT NULL,
    `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态: 0-待处理, 1-处理中, 2-已处理, 3-已驳回',
    `priority` TINYINT DEFAULT NULL COMMENT '优先级',
    `admin_reply` TEXT DEFAULT NULL,
    `admin_id` BIGINT DEFAULT NULL,
    `reply_time` DATETIME DEFAULT NULL,
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户反馈表';

-- ----------------------------
-- Table structure for feedback_log
-- ----------------------------
DROP TABLE IF EXISTS `feedback_log`;
CREATE TABLE `feedback_log` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `feedback_id` BIGINT NOT NULL,
    `operator_id` BIGINT NOT NULL,
    `action` VARCHAR(50) NOT NULL,
    `content` TEXT DEFAULT NULL,
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_feedback_id` (`feedback_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='反馈处理日志表';

-- ----------------------------
-- Table structure for author_income
-- ----------------------------
DROP TABLE IF EXISTS `author_income`;
CREATE TABLE `author_income` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `author_id` BIGINT NOT NULL,
    `novel_id` BIGINT DEFAULT NULL,
    `order_id` BIGINT DEFAULT NULL,
    `amount` DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    `type` VARCHAR(50) DEFAULT NULL COMMENT '收入类型',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态: 1-有效, 0-已撤销',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_author_id` (`author_id`),
    KEY `idx_novel_id` (`novel_id`),
    KEY `idx_order_id` (`order_id`),
    KEY `idx_type` (`type`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='作者收入表';

-- ----------------------------
-- Table structure for withdrawal
-- ----------------------------
DROP TABLE IF EXISTS `withdrawal`;
CREATE TABLE `withdrawal` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL,
    `amount` DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    `fee` DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    `real_amount` DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    `bank_name` VARCHAR(100) DEFAULT NULL,
    `bank_account` VARCHAR(50) DEFAULT NULL,
    `real_name` VARCHAR(50) DEFAULT NULL,
    `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态: 0-待审核, 1-已通过, 2-已拒绝',
    `reason` VARCHAR(500) DEFAULT NULL,
    `admin_id` BIGINT DEFAULT NULL,
    `order_no` VARCHAR(64) DEFAULT NULL,
    `complete_time` DATETIME DEFAULT NULL,
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_status` (`status`),
    KEY `idx_order_no` (`order_no`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='提现申请表';

-- ----------------------------
-- Table structure for author_monthly_settlement
-- ----------------------------
DROP TABLE IF EXISTS `author_monthly_settlement`;
CREATE TABLE `author_monthly_settlement` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `author_id` BIGINT NOT NULL,
    `author_name` VARCHAR(50) DEFAULT NULL,
    `settlement_month` VARCHAR(20) DEFAULT NULL,
    `total_income` DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    `subscribe_income` DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    `reward_income` DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    `other_income` DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    `novel_count` INT NOT NULL DEFAULT 0,
    `order_count` INT NOT NULL DEFAULT 0,
    `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态: 0-待结算, 1-已结算, 2-已打款',
    `settle_time` DATETIME DEFAULT NULL,
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_author_id` (`author_id`),
    KEY `idx_settlement_month` (`settlement_month`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='作者月度结算表';

-- ----------------------------
-- Table structure for ai_conversation
-- ----------------------------
DROP TABLE IF EXISTS `ai_conversation`;
CREATE TABLE `ai_conversation` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL,
    `novel_id` BIGINT DEFAULT NULL,
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态: 1-进行中, 0-已结束',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AI对话会话表';

-- ----------------------------
-- Table structure for ai_message
-- ----------------------------
DROP TABLE IF EXISTS `ai_message`;
CREATE TABLE `ai_message` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `conversation_id` BIGINT NOT NULL,
    `role` VARCHAR(20) NOT NULL COMMENT 'user/assistant/system',
    `content` TEXT NOT NULL,
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_conversation_id` (`conversation_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AI对话消息表';

-- =============================================
-- Test Data
-- =============================================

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

SET FOREIGN_KEY_CHECKS = 1;
