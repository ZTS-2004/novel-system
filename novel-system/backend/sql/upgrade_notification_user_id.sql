-- =============================================
-- 修复: notification表缺少user_id字段
-- 执行时间: 2026-04-17
-- =============================================

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- 添加user_id字段（如果不存在）
ALTER TABLE `notification` ADD COLUMN IF NOT EXISTS `user_id` BIGINT NOT NULL DEFAULT 0 COMMENT '接收用户ID' AFTER `id`;

-- 添加索引
CREATE INDEX `idx_user_id` ON `notification` (`user_id`);
CREATE INDEX `idx_user_status` ON `notification` (`user_id`, `status`);

SET FOREIGN_KEY_CHECKS = 1;
