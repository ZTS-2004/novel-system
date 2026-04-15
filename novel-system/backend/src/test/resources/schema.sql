CREATE TABLE IF NOT EXISTS `user` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `username` VARCHAR(50) NOT NULL,
    `password` VARCHAR(255) NOT NULL,
    `phone` VARCHAR(20) DEFAULT NULL,
    `email` VARCHAR(100) DEFAULT NULL,
    `role` INT NOT NULL DEFAULT 0,
    `balance` DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    `recharge_balance` DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    `gift_balance` DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    `status` INT NOT NULL DEFAULT 1,
    `gender` INT DEFAULT NULL,
    `avatar` VARCHAR(500) DEFAULT NULL,
    `pen_name` VARCHAR(50) DEFAULT NULL,
    `signature` VARCHAR(255) DEFAULT NULL,
    `last_login_time` DATETIME DEFAULT NULL,
    `last_login_ip` VARCHAR(50) DEFAULT NULL,
    `login_count` INT NOT NULL DEFAULT 0,
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `category` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `name` VARCHAR(50) NOT NULL,
    `description` VARCHAR(255) DEFAULT NULL,
    `sort_order` INT NOT NULL DEFAULT 0,
    `status` INT NOT NULL DEFAULT 1,
    `icon` VARCHAR(500) DEFAULT NULL,
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `novel` (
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
    `status` INT NOT NULL DEFAULT 0,
    `is_signed` INT NOT NULL DEFAULT 0,
    `is_completed` INT NOT NULL DEFAULT 0,
    `is_vip` INT NOT NULL DEFAULT 0,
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
    PRIMARY KEY (`id`),
    KEY `idx_author_id` (`author_id`),
    KEY `idx_category` (`category`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `chapter` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `novel_id` BIGINT NOT NULL,
    `title` VARCHAR(100) NOT NULL,
    `content` LONGTEXT DEFAULT NULL,
    `chapter_order` INT NOT NULL DEFAULT 0,
    `word_count` INT NOT NULL DEFAULT 0,
    `price` DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    `is_free` INT NOT NULL DEFAULT 0,
    `status` INT NOT NULL DEFAULT 0,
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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `purchase` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `order_no` VARCHAR(64) NOT NULL,
    `user_id` BIGINT NOT NULL,
    `novel_id` BIGINT NOT NULL,
    `chapter_id` BIGINT DEFAULT NULL,
    `purchase_type` INT NOT NULL DEFAULT 1,
    `amount` DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    `recharge_amount` DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    `gift_amount` DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    `payment_method` VARCHAR(20) DEFAULT NULL,
    `third_party_order_no` VARCHAR(64) DEFAULT NULL,
    `status` INT NOT NULL DEFAULT 0,
    `cancel_reason` VARCHAR(500) DEFAULT NULL,
    `operate_id` BIGINT DEFAULT NULL,
    `payment_time` DATETIME DEFAULT NULL,
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_novel_id` (`novel_id`),
    KEY `idx_order_no` (`order_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `order` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `order_no` VARCHAR(64) NOT NULL,
    `user_id` BIGINT NOT NULL,
    `novel_id` BIGINT DEFAULT NULL,
    `chapter_id` BIGINT DEFAULT NULL,
    `order_type` INT NOT NULL DEFAULT 1,
    `total_amount` DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    `pay_amount` DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    `recharge_amount` DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    `gift_amount` DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    `payment_method` VARCHAR(20) DEFAULT NULL,
    `third_party_order_no` VARCHAR(64) DEFAULT NULL,
    `status` INT NOT NULL DEFAULT 0,
    `cancel_reason` VARCHAR(500) DEFAULT NULL,
    `operate_id` BIGINT DEFAULT NULL,
    `payment_time` DATETIME DEFAULT NULL,
    `expire_time` DATETIME DEFAULT NULL,
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_order_no` (`order_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `comment` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `novel_id` BIGINT NOT NULL,
    `user_id` BIGINT NOT NULL,
    `parent_id` BIGINT DEFAULT NULL,
    `content` TEXT NOT NULL,
    `like_count` INT NOT NULL DEFAULT 0,
    `status` INT NOT NULL DEFAULT 1,
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_novel_id` (`novel_id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `favorite` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL,
    `novel_id` BIGINT NOT NULL,
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_novel_id` (`novel_id`),
    UNIQUE KEY `uk_user_novel` (`user_id`, `novel_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `reading_history` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL,
    `novel_id` BIGINT NOT NULL,
    `chapter_id` BIGINT DEFAULT NULL,
    `chapter_order` INT DEFAULT NULL,
    `progress` INT DEFAULT NULL,
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `recharge_package` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `price` DECIMAL(10,2) NOT NULL,
    `coins` INT NOT NULL,
    `bonus_coins` INT NOT NULL DEFAULT 0,
    `is_recommended` TINYINT(1) NOT NULL DEFAULT 0,
    `package_name` VARCHAR(100) DEFAULT NULL,
    `sort_order` INT NOT NULL DEFAULT 0,
    `status` INT NOT NULL DEFAULT 1,
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `recharge` (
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
    `status` INT NOT NULL DEFAULT 0,
    `payment_time` DATETIME DEFAULT NULL,
    `expire_time` DATETIME DEFAULT NULL,
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_order_no` (`order_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `author_apply` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL,
    `status` INT NOT NULL DEFAULT 0,
    `pen_name` VARCHAR(50) DEFAULT NULL,
    `reason` TEXT DEFAULT NULL,
    `reject_reason` VARCHAR(500) DEFAULT NULL,
    `admin_id` BIGINT DEFAULT NULL,
    `handle_time` DATETIME DEFAULT NULL,
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted` INT NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `news` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `title` VARCHAR(200) NOT NULL,
    `content` TEXT DEFAULT NULL,
    `type` VARCHAR(20) DEFAULT NULL,
    `image_url` VARCHAR(500) DEFAULT NULL,
    `is_carousel` INT NOT NULL DEFAULT 0,
    `sort_order` INT NOT NULL DEFAULT 0,
    `status` INT NOT NULL DEFAULT 1,
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `notification` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `title` VARCHAR(200) NOT NULL,
    `content` TEXT DEFAULT NULL,
    `type` VARCHAR(20) DEFAULT NULL,
    `status` INT NOT NULL DEFAULT 0,
    `publish_time` DATETIME DEFAULT NULL,
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `operation_log` (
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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `comment_like` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `comment_id` BIGINT NOT NULL,
    `user_id` BIGINT NOT NULL,
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_comment_user` (`comment_id`, `user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `feedback` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL,
    `type` VARCHAR(20) DEFAULT NULL,
    `title` VARCHAR(200) NOT NULL,
    `content` TEXT DEFAULT NULL,
    `status` INT NOT NULL DEFAULT 0,
    `priority` INT DEFAULT NULL,
    `admin_reply` TEXT DEFAULT NULL,
    `admin_id` BIGINT DEFAULT NULL,
    `reply_time` DATETIME DEFAULT NULL,
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `feedback_log` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `feedback_id` BIGINT NOT NULL,
    `operator_id` BIGINT NOT NULL,
    `action` VARCHAR(50) NOT NULL,
    `content` TEXT DEFAULT NULL,
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_feedback_id` (`feedback_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `author_income` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `author_id` BIGINT NOT NULL,
    `novel_id` BIGINT DEFAULT NULL,
    `order_id` BIGINT DEFAULT NULL,
    `amount` DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    `type` VARCHAR(50) DEFAULT NULL COMMENT '收入类型：CHAPTER_PURCHASE-单章购买，NOVEL_PURCHASE-整本购买，TIP-打赏，MONTHLY_TICKET-月票，WITHDRAWAL_DEDUCTION-提现扣减',
    `status` INT NOT NULL DEFAULT 1 COMMENT '状态：1-有效，0-无效',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_author_id` (`author_id`),
    KEY `idx_novel_id` (`novel_id`),
    KEY `idx_order_id` (`order_id`),
    KEY `idx_type` (`type`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `withdrawal` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL,
    `amount` DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    `fee` DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    `real_amount` DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    `bank_name` VARCHAR(100) DEFAULT NULL COMMENT '开户银行',
    `bank_account` VARCHAR(50) DEFAULT NULL COMMENT '银行账号',
    `real_name` VARCHAR(50) DEFAULT NULL COMMENT '真实姓名',
    `status` INT NOT NULL DEFAULT 0 COMMENT '状态：0-待审核，1-已通过，2-已拒绝',
    `reason` VARCHAR(500) DEFAULT NULL COMMENT '拒绝原因',
    `admin_id` BIGINT DEFAULT NULL COMMENT '处理管理员ID',
    `order_no` VARCHAR(64) DEFAULT NULL COMMENT '提现订单号',
    `complete_time` DATETIME DEFAULT NULL COMMENT '完成时间',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_status` (`status`),
    KEY `idx_order_no` (`order_no`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `author_monthly_settlement` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `author_id` BIGINT NOT NULL,
    `author_name` VARCHAR(50) DEFAULT NULL,
    `settlement_month` VARCHAR(20) DEFAULT NULL COMMENT '结算月份，格式2026-04',
    `total_income` DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '当月总收入',
    `subscribe_income` DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '订阅收入',
    `reward_income` DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '打赏收入',
    `other_income` DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '其他收入',
    `novel_count` INT NOT NULL DEFAULT 0 COMMENT '结算作品数',
    `order_count` INT NOT NULL DEFAULT 0 COMMENT '订单数量',
    `status` INT NOT NULL DEFAULT 0 COMMENT '状态：0-待结算，1-已结算，2-已打款',
    `settle_time` DATETIME DEFAULT NULL COMMENT '结算时间',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_author_id` (`author_id`),
    KEY `idx_settlement_month` (`settlement_month`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
