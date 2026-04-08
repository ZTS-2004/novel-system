-- ============================================================
-- 为剩余16个表添加deleted字段
-- ============================================================

USE novel_system;

-- AI相关表
ALTER TABLE `ai_agent` ADD COLUMN `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除';
ALTER TABLE `ai_config` ADD COLUMN `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除';
ALTER TABLE `ai_conversation` ADD COLUMN `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除' AFTER `updated_time`;
ALTER TABLE `ai_knowledge` ADD COLUMN `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除';
ALTER TABLE `ai_knowledge_category` ADD COLUMN `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除';
ALTER TABLE `ai_message` ADD COLUMN `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除';
ALTER TABLE `ai_quick_reply` ADD COLUMN `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除';
ALTER TABLE `ai_transfer_log` ADD COLUMN `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除';

-- 业务表
ALTER TABLE `author_income` ADD COLUMN `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除' AFTER `create_time`;
ALTER TABLE `author_monthly_settlement` ADD COLUMN `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除';
ALTER TABLE `comment_like` ADD COLUMN `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除' AFTER `create_time`;
ALTER TABLE `feedback_log` ADD COLUMN `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除';
ALTER TABLE `monthly_ticket` ADD COLUMN `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除';
ALTER TABLE `monthly_ticket_grant` ADD COLUMN `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除';
ALTER TABLE `review` ADD COLUMN `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除' AFTER `create_time`;
ALTER TABLE `user_monthly_ticket` ADD COLUMN `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除';

SELECT '所有表的deleted字段添加完成！' AS status;
