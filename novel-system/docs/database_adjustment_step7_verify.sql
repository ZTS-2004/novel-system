-- ============================================================
-- 第七步：数据验证和清理
-- ============================================================

USE novel_system;

-- 7.1 确保所有表的deleted字段默认值为0（处理NULL值）
UPDATE `user` SET `deleted` = 0 WHERE `deleted` IS NULL;
UPDATE `novel` SET `deleted` = 0 WHERE `deleted` IS NULL;
UPDATE `chapter` SET `deleted` = 0 WHERE `deleted` IS NULL;
UPDATE `purchase` SET `deleted` = 0 WHERE `deleted` IS NULL;
UPDATE `comment` SET `deleted` = 0 WHERE `deleted` IS NULL;
UPDATE `favorite` SET `deleted` = 0 WHERE `deleted` IS NULL;
UPDATE `rating` SET `deleted` = 0 WHERE `deleted` IS NULL;
UPDATE `recharge` SET `deleted` = 0 WHERE `deleted` IS NULL;
UPDATE `reading_history` SET `deleted` = 0 WHERE `deleted` IS NULL;
UPDATE `subscription` SET `deleted` = 0 WHERE `deleted` IS NULL;
UPDATE `withdrawal` SET `deleted` = 0 WHERE `deleted` IS NULL;
UPDATE `notification` SET `deleted` = 0 WHERE `deleted` IS NULL;
UPDATE `news` SET `deleted` = 0 WHERE `deleted` IS NULL;
UPDATE `author_apply` SET `deleted` = 0 WHERE `deleted` IS NULL;
UPDATE `review` SET `deleted` = 0 WHERE `deleted` IS NULL;
UPDATE `author_income` SET `deleted` = 0 WHERE `deleted` IS NULL;
UPDATE `ai_conversation` SET `deleted` = 0 WHERE `deleted` IS NULL;
UPDATE `comment_like` SET `deleted` = 0 WHERE `deleted` IS NULL;

-- 7.2 验证关键表结构
SELECT 'user表字段数' AS check_item, COUNT(*) AS field_count FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = 'novel_system' AND TABLE_NAME = 'user'
UNION ALL
SELECT 'novel表字段数', COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = 'novel_system' AND TABLE_NAME = 'novel'
UNION ALL
SELECT 'chapter表字段数', COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = 'novel_system' AND TABLE_NAME = 'chapter'
UNION ALL
SELECT 'purchase表字段数', COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = 'novel_system' AND TABLE_NAME = 'purchase'
UNION ALL
SELECT 'comment表字段数', COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = 'novel_system' AND TABLE_NAME = 'comment';

-- 7.3 显示完成信息
SELECT '======================================' AS '';
SELECT '数据库结构调整全部完成！' AS message;
SELECT '执行时间：2026-04-08' AS execute_time;
SELECT '请检查上述输出确保无错误' AS notice;
SELECT '======================================' AS '';
