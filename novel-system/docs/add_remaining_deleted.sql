-- ============================================================
-- 为缺少deleted字段的表添加该字段
-- ============================================================

USE novel_system;

-- recharge表
ALTER TABLE `recharge`
    ADD COLUMN `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除';

-- reading_history表
ALTER TABLE `reading_history`
    ADD COLUMN `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除' AFTER `update_time`;

-- subscription表
ALTER TABLE `subscription`
    ADD COLUMN `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除';

-- withdrawal表
ALTER TABLE `withdrawal`
    ADD COLUMN `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除' AFTER `update_time`;

-- notification表
ALTER TABLE `notification`
    ADD COLUMN `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除';

-- news表
ALTER TABLE `news`
    ADD COLUMN `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除' AFTER `update_time`;

-- author_apply表
ALTER TABLE `author_apply`
    ADD COLUMN `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除' AFTER `update_time`;

-- review表
ALTER TABLE `review`
    ADD COLUMN `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除' AFTER `createTime`;

-- author_income表
ALTER TABLE `author_income`
    ADD COLUMN `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除' AFTER `createTime`;

-- ai_conversation表
ALTER TABLE `ai_conversation`
    ADD COLUMN `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除' AFTER `updatedTime`;

-- comment_like表
ALTER TABLE `comment_like`
    ADD COLUMN `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除' AFTER `createTime`;

SELECT '剩余表的deleted字段添加完成' AS status;
