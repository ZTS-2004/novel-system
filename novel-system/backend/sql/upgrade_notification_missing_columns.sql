-- =============================================
-- 修复通知表缺少的字段（兼容MySQL 8.0）
-- 执行时间: 2026-04-20
-- =============================================

USE novel_system;

SET FOREIGN_KEY_CHECKS = 0;

-- 添加user_id字段
ALTER TABLE `notification` ADD COLUMN `user_id` BIGINT NOT NULL DEFAULT 0 COMMENT '接收用户ID，0表示系统公告' AFTER `id`;

-- 添加is_read字段
ALTER TABLE `notification` ADD COLUMN `is_read` TINYINT NOT NULL DEFAULT 0 COMMENT '是否已读：0未读，1已读' AFTER `status`;

-- 添加read_time字段
ALTER TABLE `notification` ADD COLUMN `read_time` DATETIME DEFAULT NULL COMMENT '阅读时间' AFTER `is_read`;

-- 添加related_id字段
ALTER TABLE `notification` ADD COLUMN `related_id` BIGINT DEFAULT NULL COMMENT '关联ID' AFTER `read_time`;

-- 添加related_type字段
ALTER TABLE `notification` ADD COLUMN `related_type` VARCHAR(50) DEFAULT NULL COMMENT '关联类型：NOVEL/CHAPTER/ORDER等' AFTER `related_id`;

-- 添加cover_image字段
ALTER TABLE `notification` ADD COLUMN `cover_image` VARCHAR(500) DEFAULT NULL COMMENT '封面图片URL' AFTER `related_type`;

-- 添加priority字段
ALTER TABLE `notification` ADD COLUMN `priority` TINYINT NOT NULL DEFAULT 0 COMMENT '优先级：0普通，1重要，2紧急' AFTER `cover_image`;

-- 添加retry_count字段
ALTER TABLE `notification` ADD COLUMN `retry_count` INT NOT NULL DEFAULT 0 COMMENT '发送重试次数' AFTER `priority`;

-- 添加last_error字段
ALTER TABLE `notification` ADD COLUMN `last_error` TEXT DEFAULT NULL COMMENT '最后错误信息' AFTER `retry_count`;

-- 添加target_type字段
ALTER TABLE `notification` ADD COLUMN `target_type` VARCHAR(50) DEFAULT 'USER' COMMENT '目标类型：USER/ALL' AFTER `last_error`;

-- 添加target_value字段
ALTER TABLE `notification` ADD COLUMN `target_value` VARCHAR(500) DEFAULT NULL COMMENT '目标值' AFTER `target_type`;

-- 添加novel_id字段
ALTER TABLE `notification` ADD COLUMN `novel_id` BIGINT DEFAULT NULL COMMENT '关联小说ID' AFTER `target_value`;

-- 添加chapter_id字段
ALTER TABLE `notification` ADD COLUMN `chapter_id` BIGINT DEFAULT NULL COMMENT '关联章节ID' AFTER `novel_id`;

-- 添加jump_path字段
ALTER TABLE `notification` ADD COLUMN `jump_path` VARCHAR(500) DEFAULT NULL COMMENT '跳转路径' AFTER `chapter_id`;

-- 添加ext_params字段
ALTER TABLE `notification` ADD COLUMN `ext_params` TEXT DEFAULT NULL COMMENT '扩展参数（JSON格式）' AFTER `jump_path`;

-- 添加admin_id字段
ALTER TABLE `notification` ADD COLUMN `admin_id` BIGINT DEFAULT NULL COMMENT '发送管理员ID' AFTER `id`;

-- 添加索引
ALTER TABLE `notification` ADD INDEX `idx_notification_user_id` (`user_id`);
ALTER TABLE `notification` ADD INDEX `idx_notification_type_status` (`type`, `status`);
ALTER TABLE `notification` ADD INDEX `idx_notification_user_read` (`user_id`, `is_read`);

SET FOREIGN_KEY_CHECKS = 1;

-- 验证修改
SELECT COUNT(*) AS total_columns FROM information_schema.COLUMNS
WHERE TABLE_SCHEMA = 'novel_system' AND TABLE_NAME = 'notification';
