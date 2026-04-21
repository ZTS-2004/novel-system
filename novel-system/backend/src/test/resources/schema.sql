SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS `user`;
CREATE TABLE `user` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `username` VARCHAR(50) NOT NULL,
    `password` VARCHAR(255) NOT NULL,
    `phone` VARCHAR(20) DEFAULT NULL,
    `email` VARCHAR(100) DEFAULT NULL,
    `role` INT NOT NULL DEFAULT 0 COMMENT '0-普通用户, 1-作者, 2-管理员',
    `balance` DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '账户余额',
    `recharge_balance` DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '充值余额',
    `gift_balance` DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '礼金余额',
    `status` INT NOT NULL DEFAULT 1 COMMENT '1-正常, 0-禁用',
    `gender` INT DEFAULT NULL COMMENT '0-女, 1-男',
    `avatar` VARCHAR(500) DEFAULT NULL,
    `pen_name` VARCHAR(50) DEFAULT NULL COMMENT '作者笔名',
    `signature` VARCHAR(255) DEFAULT NULL COMMENT '个人签名',
    `last_login_time` DATETIME DEFAULT NULL,
    `last_login_ip` VARCHAR(50) DEFAULT NULL,
    `login_count` INT NOT NULL DEFAULT 0,
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted` INT NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

DROP TABLE IF EXISTS `category`;
CREATE TABLE `category` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `name` VARCHAR(50) NOT NULL,
    `description` VARCHAR(255) DEFAULT NULL,
    `sort_order` INT NOT NULL DEFAULT 0,
    `status` INT NOT NULL DEFAULT 1,
    `icon` VARCHAR(500) DEFAULT NULL,
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted` INT NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='小说分类表';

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
    `status` INT NOT NULL DEFAULT 0 COMMENT '0-待审核, 1-审核通过待发布, 2-已发布, 3-审核拒绝, 4-已上线',
    `is_signed` INT NOT NULL DEFAULT 0 COMMENT '是否签约',
    `is_completed` INT NOT NULL DEFAULT 0 COMMENT '是否完结',
    `is_vip` INT NOT NULL DEFAULT 0 COMMENT '是否VIP作品',
    `read_count` INT NOT NULL DEFAULT 0,
    `collect_count` INT NOT NULL DEFAULT 0,
    `recommend_count` INT NOT NULL DEFAULT 0,
    `monthly_ticket_count` INT NOT NULL DEFAULT 0,
    `rating` DECIMAL(3,1) DEFAULT NULL,
    `rating_count` INT NOT NULL DEFAULT 0,
    `review_reason` VARCHAR(500) DEFAULT NULL,
    `recommend_level` INT NOT NULL DEFAULT 0,
    `recommend_weight` INT NOT NULL DEFAULT 0,
    `last_chapter_id` BIGINT DEFAULT NULL,
    `last_chapter_title` VARCHAR(100) DEFAULT NULL,
    `last_update_time` DATETIME DEFAULT NULL,
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted` INT NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_author_id` (`author_id`),
    KEY `idx_category` (`category`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='小说表';

DROP TABLE IF EXISTS `chapter`;
CREATE TABLE `chapter` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `novel_id` BIGINT NOT NULL,
    `title` VARCHAR(100) NOT NULL,
    `content` TEXT DEFAULT NULL,
    `word_count` INT NOT NULL DEFAULT 0,
    `chapter_order` INT NOT NULL DEFAULT 0,
    `price` DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    `status` INT NOT NULL DEFAULT 0 COMMENT '0-待审核, 1-审核通过, 2-已发布, 3-审核拒绝',
    `is_vip` INT NOT NULL DEFAULT 0 COMMENT '是否VIP章节',
    `read_count` INT NOT NULL DEFAULT 0,
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted` INT NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_novel_id` (`novel_id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='章节表';

DROP TABLE IF EXISTS `author_apply`;
CREATE TABLE `author_apply` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL,
    `pen_name` VARCHAR(50) NOT NULL,
    `reason` VARCHAR(500) DEFAULT NULL,
    `status` INT NOT NULL DEFAULT 0 COMMENT '0-待审核, 1-通过, 2-拒绝',
    `reject_reason` VARCHAR(500) DEFAULT NULL,
    `identity_card` VARCHAR(255) DEFAULT NULL,
    `writing_sample` TEXT DEFAULT NULL,
    `verified` INT DEFAULT 0,
    `verification_comment` VARCHAR(500) DEFAULT NULL,
    `writing_score` INT DEFAULT NULL,
    `handle_time` DATETIME DEFAULT NULL,
    `handle_by` VARCHAR(50) DEFAULT NULL,
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted` INT NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='作者申请表';

DROP TABLE IF EXISTS `recharge`;
CREATE TABLE `recharge` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL,
    `order_no` VARCHAR(64) NOT NULL,
    `amount` DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    `actual_amount` DECIMAL(10,2) DEFAULT NULL,
    `payment_channel` VARCHAR(20) DEFAULT NULL COMMENT 'ALIPAY, WECHAT, BANK_CARD',
    `status` INT NOT NULL DEFAULT 0 COMMENT '0-待支付, 1-已支付, 2-已失败, 3-已退款',
    `pay_time` DATETIME DEFAULT NULL,
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted` INT NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_order_no` (`order_no`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='充值记录表';

DROP TABLE IF EXISTS `purchase`;
CREATE TABLE `purchase` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL,
    `novel_id` BIGINT NOT NULL,
    `chapter_id` BIGINT DEFAULT NULL,
    `order_no` VARCHAR(64) NOT NULL,
    `amount` DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    `purchase_type` INT NOT NULL DEFAULT 1 COMMENT '1-单章购买, 2-全本购买',
    `status` INT NOT NULL DEFAULT 1 COMMENT '1-正常, 0-删除',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted` INT NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_order_no` (`order_no`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_novel_id` (`novel_id`),
    KEY `idx_chapter_id` (`chapter_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='购买记录表';

DROP TABLE IF EXISTS `comment`;
CREATE TABLE `comment` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL,
    `novel_id` BIGINT NOT NULL,
    `content` TEXT NOT NULL,
    `parent_id` BIGINT DEFAULT NULL,
    `like_count` INT NOT NULL DEFAULT 0,
    `reply_count` INT NOT NULL DEFAULT 0,
    `status` INT NOT NULL DEFAULT 1 COMMENT '1-正常, 0-删除',
    `reported` INT NOT NULL DEFAULT 0,
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted` INT NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_novel_id` (`novel_id`),
    KEY `idx_parent_id` (`parent_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评论表';

DROP TABLE IF EXISTS `comment_like`;
CREATE TABLE `comment_like` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL,
    `comment_id` BIGINT NOT NULL,
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` INT NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_comment` (`user_id`, `comment_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评论点赞表';

DROP TABLE IF EXISTS `favorite`;
CREATE TABLE `favorite` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL,
    `novel_id` BIGINT NOT NULL,
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` INT NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_novel` (`user_id`, `novel_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='收藏表';

DROP TABLE IF EXISTS `reading_history`;
CREATE TABLE `reading_history` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL,
    `novel_id` BIGINT NOT NULL,
    `chapter_id` BIGINT NOT NULL,
    `chapter_order` INT NOT NULL DEFAULT 0,
    `progress` INT NOT NULL DEFAULT 0,
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted` INT NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_novel_id` (`novel_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='阅读历史表';

DROP TABLE IF EXISTS `notification`;
CREATE TABLE `notification` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` BIGINT DEFAULT NULL,
    `title` VARCHAR(200) NOT NULL,
    `content` TEXT NOT NULL,
    `type` VARCHAR(50) DEFAULT NULL,
    `related_id` BIGINT DEFAULT NULL,
    `related_type` VARCHAR(50) DEFAULT NULL,
    `is_read` INT NOT NULL DEFAULT 0,
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted` INT NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_is_read` (`is_read`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='通知表';

DROP TABLE IF EXISTS `feedback`;
CREATE TABLE `feedback` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL,
    `username` VARCHAR(50) DEFAULT NULL,
    `type` VARCHAR(50) NOT NULL COMMENT 'BUG-问题反馈, SUGGEST-功能建议, COMPLAINT-投诉',
    `priority` INT NOT NULL DEFAULT 0 COMMENT '0-低, 1-中, 2-高, 3-紧急',
    `title` VARCHAR(200) NOT NULL,
    `content` TEXT NOT NULL,
    `status` INT NOT NULL DEFAULT 0 COMMENT '0-待处理, 1-处理中, 2-已解决, 3-已关闭',
    `handle_result` TEXT DEFAULT NULL,
    `handle_time` DATETIME DEFAULT NULL,
    `handler_id` BIGINT DEFAULT NULL,
    `handler_name` VARCHAR(50) DEFAULT NULL,
    `confirm_time` DATETIME DEFAULT NULL,
    `close_time` DATETIME DEFAULT NULL,
    `category` VARCHAR(50) DEFAULT NULL,
    `department` VARCHAR(50) DEFAULT NULL,
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted` INT NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_status` (`status`),
    KEY `idx_type` (`type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户反馈表';

DROP TABLE IF EXISTS `feedback_log`;
CREATE TABLE `feedback_log` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `feedback_id` BIGINT NOT NULL,
    `operator_id` BIGINT DEFAULT NULL,
    `operator_name` VARCHAR(50) DEFAULT NULL,
    `action` VARCHAR(50) NOT NULL,
    `content` TEXT DEFAULT NULL,
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_feedback_id` (`feedback_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='反馈处理日志表';

DROP TABLE IF EXISTS `author_income`;
CREATE TABLE `author_income` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `author_id` BIGINT NOT NULL,
    `novel_id` BIGINT DEFAULT NULL,
    `chapter_id` BIGINT DEFAULT NULL,
    `income_type` VARCHAR(50) NOT NULL COMMENT 'CHAPTER-章节购买, GIFT-礼物打赏, RECOMMEND-推荐票',
    `amount` DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    `platform_ratio` DECIMAL(5,4) NOT NULL DEFAULT 0.5000,
    `author_amount` DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    `status` INT NOT NULL DEFAULT 0 COMMENT '0-进行中, 1-已结算',
    `settle_month` VARCHAR(7) DEFAULT NULL,
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted` INT NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_author_id` (`author_id`),
    KEY `idx_novel_id` (`novel_id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='作者收入表';

DROP TABLE IF EXISTS `withdrawal`;
CREATE TABLE `withdrawal` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `author_id` BIGINT NOT NULL,
    `amount` DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    `bank_name` VARCHAR(100) DEFAULT NULL,
    `bank_card` VARCHAR(50) DEFAULT NULL,
    `real_name` VARCHAR(50) DEFAULT NULL,
    `status` INT NOT NULL DEFAULT 0 COMMENT '0-待审核, 1-已通过, 2-已拒绝',
    `reject_reason` VARCHAR(500) DEFAULT NULL,
    `handle_time` DATETIME DEFAULT NULL,
    `handle_by` VARCHAR(50) DEFAULT NULL,
    `complete_time` DATETIME DEFAULT NULL,
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted` INT NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_author_id` (`author_id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='提现申请表';

DROP TABLE IF EXISTS `review`;
CREATE TABLE `review` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `novel_id` BIGINT DEFAULT NULL,
    `chapter_id` BIGINT DEFAULT NULL,
    `reviewer_id` BIGINT NOT NULL,
    `review_result` INT NOT NULL COMMENT '1-通过, 0-拒绝',
    `review_reason` VARCHAR(500) DEFAULT NULL,
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` INT NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_novel_id` (`novel_id`),
    KEY `idx_chapter_id` (`chapter_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='审核记录表';

DROP TABLE IF EXISTS `order`;
CREATE TABLE `order` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `order_no` VARCHAR(64) NOT NULL,
    `user_id` BIGINT NOT NULL,
    `novel_id` BIGINT DEFAULT NULL,
    `chapter_id` BIGINT DEFAULT NULL,
    `amount` DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    `order_type` INT NOT NULL COMMENT '1-购买, 2-充值',
    `payment_channel` VARCHAR(20) DEFAULT NULL,
    `status` INT NOT NULL DEFAULT 0 COMMENT '0-待支付, 1-已支付, 2-已取消, 3-已退款',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted` INT NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_order_no` (`order_no`),
    KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';

DROP TABLE IF EXISTS `author_monthly_settlement`;
CREATE TABLE `author_monthly_settlement` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `author_id` BIGINT NOT NULL,
    `settle_month` VARCHAR(7) NOT NULL,
    `total_income` DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    `platform_amount` DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    `author_amount` DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    `withdrawal_amount` DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    `pending_amount` DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    `status` INT NOT NULL DEFAULT 0 COMMENT '0-待结算, 1-已结算',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted` INT NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_author_month` (`author_id`, `settle_month`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='作者月度结算表';

DROP TABLE IF EXISTS `ai_conversation`;
CREATE TABLE `ai_conversation` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL,
    `session_id` VARCHAR(64) NOT NULL,
    `status` INT NOT NULL DEFAULT 0 COMMENT '0-进行中, 1-已关闭, 2-已转人工',
    `rating` INT DEFAULT NULL,
    `start_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `end_time` DATETIME DEFAULT NULL,
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted` INT NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_session_id` (`session_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AI会话表';

DROP TABLE IF EXISTS `ai_message`;
CREATE TABLE `ai_message` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `conversation_id` BIGINT NOT NULL,
    `message_type` VARCHAR(20) NOT NULL COMMENT 'USER, AI, SYSTEM',
    `content` TEXT NOT NULL,
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` INT NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_conversation_id` (`conversation_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AI消息表';

DROP TABLE IF EXISTS `ai_transfer_log`;
CREATE TABLE `ai_transfer_log` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `conversation_id` BIGINT NOT NULL,
    `transfer_reason` VARCHAR(500) DEFAULT NULL,
    `transfer_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `agent_id` BIGINT DEFAULT NULL,
    `agent_name` VARCHAR(50) DEFAULT NULL,
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` INT NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_conversation_id` (`conversation_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AI转人工记录表';

DROP TABLE IF EXISTS `ai_agent`;
CREATE TABLE `ai_agent` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `name` VARCHAR(50) NOT NULL,
    `department` VARCHAR(50) DEFAULT NULL,
    `status` INT NOT NULL DEFAULT 1,
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted` INT NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='客服坐席表';

DROP TABLE IF EXISTS `ai_quick_reply`;
CREATE TABLE `ai_quick_reply` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `keyword` VARCHAR(100) NOT NULL,
    `content` TEXT NOT NULL,
    `priority` INT NOT NULL DEFAULT 0,
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted` INT NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_keyword` (`keyword`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='快捷回复表';

DROP TABLE IF EXISTS `ai_knowledge`;
CREATE TABLE `ai_knowledge` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `category_id` BIGINT DEFAULT NULL,
    `question` VARCHAR(500) NOT NULL,
    `answer` TEXT NOT NULL,
    `status` INT NOT NULL DEFAULT 1,
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted` INT NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_category_id` (`category_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AI知识库表';

DROP TABLE IF EXISTS `ai_knowledge_category`;
CREATE TABLE `ai_knowledge_category` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `name` VARCHAR(50) NOT NULL,
    `parent_id` BIGINT DEFAULT NULL,
    `sort_order` INT NOT NULL DEFAULT 0,
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted` INT NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AI知识库分类表';

DROP TABLE IF EXISTS `ai_config`;
CREATE TABLE `ai_config` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `config_key` VARCHAR(100) NOT NULL,
    `config_value` TEXT NOT NULL,
    `description` VARCHAR(255) DEFAULT NULL,
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted` INT NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_config_key` (`config_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AI配置表';

DROP TABLE IF EXISTS `operation_log`;
CREATE TABLE `operation_log` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `operator_id` BIGINT DEFAULT NULL,
    `operator_name` VARCHAR(50) DEFAULT NULL,
    `operation_type` VARCHAR(50) DEFAULT NULL,
    `target_type` VARCHAR(50) DEFAULT NULL,
    `target_id` BIGINT DEFAULT NULL,
    `target_name` VARCHAR(255) DEFAULT NULL,
    `detail` TEXT DEFAULT NULL,
    `ip_address` VARCHAR(50) DEFAULT NULL,
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` INT NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_operator_id` (`operator_id`),
    KEY `idx_operation_type` (`operation_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';

DROP TABLE IF EXISTS `news`;
CREATE TABLE `news` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `title` VARCHAR(200) NOT NULL,
    `content` TEXT NOT NULL,
    `type` VARCHAR(50) DEFAULT NULL COMMENT 'ANNOUNCEMENT-公告, ACTIVITY-活动, NOTICE-通知',
    `status` INT NOT NULL DEFAULT 1 COMMENT '1-发布, 0-草稿',
    `publish_time` DATETIME DEFAULT NULL,
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted` INT NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统公告表';

DROP TABLE IF EXISTS `recharge_package`;
CREATE TABLE `recharge_package` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `name` VARCHAR(50) NOT NULL,
    `amount` DECIMAL(10,2) NOT NULL,
    `gift_amount` DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    `description` VARCHAR(255) DEFAULT NULL,
    `sort_order` INT NOT NULL DEFAULT 0,
    `status` INT NOT NULL DEFAULT 1,
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted` INT NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='充值套餐表';

DROP TABLE IF EXISTS `platform_income`;
CREATE TABLE `platform_income` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `income_type` VARCHAR(50) NOT NULL COMMENT 'RECHARGE-充值, PURCHASE-购买, WITHDRAWAL_FEE-提现手续费',
    `amount` DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    `related_id` BIGINT DEFAULT NULL,
    `related_type` VARCHAR(50) DEFAULT NULL,
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted` INT NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_income_type` (`income_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='平台收入表';

DROP TABLE IF EXISTS `platform_wallet`;
CREATE TABLE `platform_wallet` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `total_income` DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '总收入',
    `total_withdrawal` DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '总提现',
    `total_platform_expense` DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '平台支出(作者分成)',
    `balance` DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '余额',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='平台钱包表';

DROP TABLE IF EXISTS `author_pricing_config`;
CREATE TABLE `author_pricing_config` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `author_id` BIGINT NOT NULL,
    `chapter_default_price` DECIMAL(10,2) NOT NULL DEFAULT 0.05,
    `monthly_ticket_threshold` INT NOT NULL DEFAULT 100,
    `recommend_ratio` DECIMAL(5,4) NOT NULL DEFAULT 0.1000,
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted` INT NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_author_id` (`author_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='作者定价配置表';

DROP TABLE IF EXISTS `ab_test_config`;
CREATE TABLE `ab_test_config` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `experiment_name` VARCHAR(100) NOT NULL,
    `group_name` VARCHAR(50) NOT NULL,
    `param_key` VARCHAR(100) NOT NULL,
    `param_value` VARCHAR(255) NOT NULL,
    `weight` INT NOT NULL DEFAULT 50,
    `status` INT NOT NULL DEFAULT 1,
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted` INT NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_experiment_name` (`experiment_name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AB测试配置表';

DROP TABLE IF EXISTS `pricing_strategy`;
CREATE TABLE `pricing_strategy` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `strategy_name` VARCHAR(100) NOT NULL,
    `strategy_type` VARCHAR(50) NOT NULL COMMENT 'CHAPTER-章节策略, PACKAGE-套餐策略',
    `discount` DECIMAL(5,4) NOT NULL DEFAULT 1.0000,
    `start_time` DATETIME DEFAULT NULL,
    `end_time` DATETIME DEFAULT NULL,
    `status` INT NOT NULL DEFAULT 1,
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted` INT NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='定价策略表';

DROP TABLE IF EXISTS `pricing_config`;
CREATE TABLE `pricing_config` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `config_key` VARCHAR(100) NOT NULL,
    `config_value` TEXT NOT NULL,
    `description` VARCHAR(255) DEFAULT NULL,
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted` INT NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_config_key` (`config_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='定价配置表';

DROP TABLE IF EXISTS `purchase_statistics`;
CREATE TABLE `purchase_statistics` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `novel_id` BIGINT NOT NULL,
    `date` DATE NOT NULL,
    `purchase_count` INT NOT NULL DEFAULT 0,
    `purchase_amount` DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted` INT NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_novel_date` (`novel_id`, `date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='购买统计表';

SET FOREIGN_KEY_CHECKS = 1;