-- =============================================
-- Novel System Database Migration V1
-- Execution Date: 2026-04-28
-- =============================================

USE novel_system;

-- Step 1: Change status fields from INT to TINYINT
ALTER TABLE `author_pricing_config` MODIFY `status` TINYINT NOT NULL DEFAULT 1 COMMENT 'status: 1=enabled, 0=disabled';
ALTER TABLE `chapter` MODIFY `is_vip` TINYINT(1) NOT NULL DEFAULT 0 COMMENT 'is vip: 0=no, 1=yes';
ALTER TABLE `feedback` MODIFY `status` TINYINT NOT NULL DEFAULT 0 COMMENT 'status: 0=pending, 1=processing, 2=resolved, 3=rejected';
ALTER TABLE `notification` MODIFY `status` TINYINT NOT NULL DEFAULT 0 COMMENT 'status: 0=draft, 1=published';
ALTER TABLE `novel_completion_apply` MODIFY `status` TINYINT NOT NULL DEFAULT 0 COMMENT 'status: 0=pending, 1=approved, 2=rejected';
ALTER TABLE `platform_income` MODIFY `status` TINYINT NOT NULL DEFAULT 1 COMMENT 'status: 1=valid, 0=revoked';
ALTER TABLE `recharge` MODIFY `status` TINYINT NOT NULL DEFAULT 0 COMMENT 'status: 0=pending, 1=paid, 2=cancelled';

-- Step 2: Add missing deleted fields
ALTER TABLE `author_pricing_config` ADD COLUMN `deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT 'logical delete: 0=normal, 1=deleted';
ALTER TABLE `novel_completion_apply` ADD COLUMN `deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT 'logical delete: 0=normal, 1=deleted';
ALTER TABLE `order` ADD COLUMN `deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT 'logical delete: 0=normal, 1=deleted';
ALTER TABLE `platform_income` ADD COLUMN `deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT 'logical delete: 0=normal, 1=deleted';
ALTER TABLE `platform_wallet` ADD COLUMN `deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT 'logical delete: 0=normal, 1=deleted';
ALTER TABLE `pricing_config` ADD COLUMN `deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT 'logical delete: 0=normal, 1=deleted';
ALTER TABLE `pricing_strategy` ADD COLUMN `deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT 'logical delete: 0=normal, 1=deleted';
ALTER TABLE `recharge_package` ADD COLUMN `deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT 'logical delete: 0=normal, 1=deleted';

-- Step 3: Add missing field comments
ALTER TABLE `user` MODIFY `balance` DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT 'total balance (yuan)';
ALTER TABLE `user` MODIFY `recharge_balance` DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT 'recharge balance (yuan)';
ALTER TABLE `user` MODIFY `gift_balance` DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT 'gift balance (yuan)';
ALTER TABLE `novel` MODIFY `read_count` INT NOT NULL DEFAULT 0 COMMENT 'read count';
ALTER TABLE `novel` MODIFY `collect_count` INT NOT NULL DEFAULT 0 COMMENT 'collect count';
ALTER TABLE `novel` MODIFY `recommend_count` INT NOT NULL DEFAULT 0 COMMENT 'recommend count';
ALTER TABLE `novel` MODIFY `rating_count` INT NOT NULL DEFAULT 0 COMMENT 'rating count';
ALTER TABLE `novel` MODIFY `monthly_ticket_count` INT NOT NULL DEFAULT 0 COMMENT 'monthly ticket count';
ALTER TABLE `novel` MODIFY `word_count` INT NOT NULL DEFAULT 0 COMMENT 'total word count';
ALTER TABLE `novel` MODIFY `chapter_count` INT NOT NULL DEFAULT 0 COMMENT 'chapter count';
ALTER TABLE `novel` MODIFY `is_signed` TINYINT(1) NOT NULL DEFAULT 0 COMMENT 'is signed: 0=no, 1=yes';
ALTER TABLE `novel` MODIFY `recommend_level` INT NOT NULL DEFAULT 0 COMMENT 'recommend level: 0=none, 1=normal, 2=featured, 3=hot';
ALTER TABLE `novel` MODIFY `recommend_weight` INT NOT NULL DEFAULT 0 COMMENT 'recommend weight';

-- Step 4: Unify feedback table time field names
ALTER TABLE `feedback` CHANGE `created_time` `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'create time';
ALTER TABLE `feedback` CHANGE `updated_time` `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'update time';

-- Step 5: Add composite indexes for high-frequency queries
ALTER TABLE `purchase` ADD INDEX `idx_status_create_time` (`status`, `create_time` DESC);
ALTER TABLE `recharge` ADD INDEX `idx_user_status_create` (`user_id`, `status`, `create_time` DESC);
ALTER TABLE `notification` ADD INDEX `idx_user_read_create` (`user_id`, `is_read`, `create_time` DESC);
ALTER TABLE `feedback` ADD INDEX `idx_status_create` (`status`, `create_time` DESC);
ALTER TABLE `author_income` ADD INDEX `idx_author_type_create` (`author_id`, `type`, `create_time`);

-- Step 6: Add missing unique indexes
ALTER TABLE `withdrawal` ADD UNIQUE KEY `uk_order_no` (`order_no`);

-- Step 7: Unify character set
ALTER TABLE `feedback` CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci COMMENT 'user feedback table';
ALTER TABLE `comment_like` CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci COMMENT 'comment like table';
ALTER TABLE `news` CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci COMMENT 'news table';
