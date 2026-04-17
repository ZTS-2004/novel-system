-- =============================================
-- 性能优化: 补充核心业务表缺失索引
-- 执行时间: 2026-04-17
-- =============================================

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- 1. purchase表: 用户购买记录查询优化
SET @index1_exists = (SELECT COUNT(*) FROM INFORMATION_SCHEMA.STATISTICS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'purchase' AND INDEX_NAME = 'idx_user_novel_chapter');
SET @sql1 = IF(@index1_exists = 0, 'ALTER TABLE `purchase` ADD INDEX `idx_user_novel_chapter` (`user_id`, `novel_id`, `chapter_id`)', 'SELECT 1');
PREPARE stmt1 FROM @sql1; EXECUTE stmt1; DEALLOCATE PREPARE stmt1;

-- 2. purchase表: 订单号唯一索引
SET @index2_exists = (SELECT COUNT(*) FROM INFORMATION_SCHEMA.STATISTICS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'purchase' AND INDEX_NAME = 'uk_order_no');
SET @sql2 = IF(@index2_exists = 0, 'ALTER TABLE `purchase` ADD UNIQUE INDEX `uk_order_no` (`order_no`)', 'SELECT 1');
PREPARE stmt2 FROM @sql2; EXECUTE stmt2; DEALLOCATE PREPARE stmt2;

-- 3. reading_history表: 用户阅读历史查询优化
SET @index3_exists = (SELECT COUNT(*) FROM INFORMATION_SCHEMA.STATISTICS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'reading_history' AND INDEX_NAME = 'idx_user_novel');
SET @sql3 = IF(@index3_exists = 0, 'ALTER TABLE `reading_history` ADD INDEX `idx_user_novel` (`user_id`, `novel_id`)', 'SELECT 1');
PREPARE stmt3 FROM @sql3; EXECUTE stmt3; DEALLOCATE PREPARE stmt3;

-- 4. novel表: 作者小说列表查询优化
SET @index4_exists = (SELECT COUNT(*) FROM INFORMATION_SCHEMA.STATISTICS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'novel' AND INDEX_NAME = 'idx_author_status');
SET @sql4 = IF(@index4_exists = 0, 'ALTER TABLE `novel` ADD INDEX `idx_author_status` (`author_id`, `status`)', 'SELECT 1');
PREPARE stmt4 FROM @sql4; EXECUTE stmt4; DEALLOCATE PREPARE stmt4;

-- 5. chapter表: 小说章节列表查询优化
SET @index5_exists = (SELECT COUNT(*) FROM INFORMATION_SCHEMA.STATISTICS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'chapter' AND INDEX_NAME = 'idx_novel_order');
SET @sql5 = IF(@index5_exists = 0, 'ALTER TABLE `chapter` ADD INDEX `idx_novel_order` (`novel_id`, `chapter_order`)', 'SELECT 1');
PREPARE stmt5 FROM @sql5; EXECUTE stmt5; DEALLOCATE PREPARE stmt5;

SET FOREIGN_KEY_CHECKS = 1;
