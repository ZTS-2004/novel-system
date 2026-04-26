-- =============================================
-- 修复缺失字段: novel表和chapter表缺少read_count等字段
-- =============================================

SET NAMES utf8mb4;

-- 1. novel表添加缺失字段
ALTER TABLE `novel` ADD COLUMN IF NOT EXISTS `read_count` INT NOT NULL DEFAULT 0 COMMENT '阅读数';
ALTER TABLE `novel` ADD COLUMN IF NOT EXISTS `collect_count` INT NOT NULL DEFAULT 0 COMMENT '收藏数';
ALTER TABLE `novel` ADD COLUMN IF NOT EXISTS `rating` DECIMAL(3,1) NOT NULL DEFAULT 0.0 COMMENT '评分';

-- 2. chapter表添加缺失字段
ALTER TABLE `chapter` ADD COLUMN IF NOT EXISTS `read_count` INT NOT NULL DEFAULT 0 COMMENT '阅读数';

-- 3. 添加索引
ALTER TABLE `novel` ADD INDEX IF NOT EXISTS `idx_status_read_count` (`status`, `read_count` DESC);
