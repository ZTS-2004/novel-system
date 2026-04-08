-- ============================================================
-- favorite表和其他表添加deleted字段
-- ============================================================

USE novel_system;

-- 1. favorite表
ALTER TABLE `favorite`
    ADD COLUMN `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除' AFTER `create_time`;

-- 2. rating表
ALTER TABLE `rating`
    ADD COLUMN `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除' AFTER `update_time`;

-- 3. recharge表
ALTER TABLE `recharge`
    ADD COLUMN `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除' AFTER `update_time`;

-- 4. reading_history表
ALTER TABLE `reading_history`
    ADD COLUMN `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除' AFTER `update_time`;

-- 5. subscription表
ALTER TABLE `subscription`
    ADD COLUMN `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除' AFTER `create_time`;

-- 6. withdrawal表
ALTER TABLE `withdrawal`
    ADD COLUMN `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除' AFTER `update_time`;

-- 7. notification表
ALTER TABLE `notification`
    ADD COLUMN `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除';

-- 8. news表
ALTER TABLE `news`
    ADD COLUMN `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除' AFTER `update_time`;

-- 9. author_apply表
ALTER TABLE `author_apply`
    ADD COLUMN `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除' AFTER `update_time`;

-- 10. review表
ALTER TABLE `review`
    ADD COLUMN `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除' AFTER `createTime`;

-- 11. author_income表
ALTER TABLE `author_income`
    ADD COLUMN `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除' AFTER `createTime`;

-- 12. ai_conversation表
ALTER TABLE `ai_conversation`
    ADD COLUMN `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除' AFTER `updatedTime`;

-- 13. comment_like表
ALTER TABLE `comment_like`
    ADD COLUMN `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除' AFTER `createTime`;

SELECT '其他表deleted字段添加完成' AS status;
