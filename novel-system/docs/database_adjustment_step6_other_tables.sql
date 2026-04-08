-- ============================================================
-- 第六步：其他表添加deleted字段和统一规范
-- ============================================================

USE novel_system;

-- 6.1 favorite表
ALTER TABLE `favorite`
    ADD COLUMN IF NOT EXISTS `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除' AFTER `create_time`;

-- 6.2 rating表
ALTER TABLE `rating`
    ADD COLUMN IF NOT EXISTS `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除' AFTER `update_time`;

-- 6.3 recharge表
ALTER TABLE `recharge`
    ADD COLUMN IF NOT EXISTS `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除' AFTER `update_time`;

-- 6.4 reading_history表
ALTER TABLE `reading_history`
    ADD COLUMN IF NOT EXISTS `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除' AFTER `update_time`;

-- 6.5 subscription表
ALTER TABLE `subscription`
    ADD COLUMN IF NOT EXISTS `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除' AFTER `create_time`;

-- 6.6 withdrawal表
ALTER TABLE `withdrawal`
    ADD COLUMN IF NOT EXISTS `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除' AFTER `update_time`;

-- 6.7 notification表
ALTER TABLE `notification`
    ADD COLUMN IF NOT EXISTS `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除';

-- 6.8 news表
ALTER TABLE `news`
    ADD COLUMN IF NOT EXISTS `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除' AFTER `update_time`;

-- 6.9 author_apply表
ALTER TABLE `author_apply`
    ADD COLUMN IF NOT EXISTS `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除' AFTER `update_time`;

-- 6.10 review表
ALTER TABLE `review`
    ADD COLUMN IF NOT EXISTS `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除' AFTER `createTime`;

-- 6.11 author_income表
ALTER TABLE `author_income`
    ADD COLUMN IF NOT EXISTS `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除' AFTER `createTime`;

-- 6.12 ai_conversation表
ALTER TABLE `ai_conversation`
    ADD COLUMN IF NOT EXISTS `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除' AFTER `updatedTime`;

-- 6.13 comment_like表
ALTER TABLE `comment_like`
    ADD COLUMN IF NOT EXISTS `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除' AFTER `createTime`;
