-- 修复数据库结构问题
USE novel_system;

-- 添加缺失的deleted字段
ALTER TABLE `novel`
    ADD COLUMN `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除' AFTER `update_time`;

ALTER TABLE `chapter`
    ADD COLUMN `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除' AFTER `publish_time`;

ALTER TABLE `user`
    ADD COLUMN `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除' AFTER `update_time`;

ALTER TABLE `purchase`
    ADD COLUMN `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除' AFTER `update_time`;

ALTER TABLE `comment`
    ADD COLUMN `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除' AFTER `update_time`;

ALTER TABLE `favorite`
    ADD COLUMN `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除' AFTER `create_time`;

ALTER TABLE `rating`
    ADD COLUMN `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除' AFTER `update_time`;

ALTER TABLE `recharge`
    ADD COLUMN `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除' AFTER `update_time`;

ALTER TABLE `reading_history`
    ADD COLUMN `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除' AFTER `update_time`;

ALTER TABLE `subscription`
    ADD COLUMN `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除' AFTER `create_time`;

ALTER TABLE `withdrawal`
    ADD COLUMN `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除' AFTER `update_time`;

ALTER TABLE `news`
    ADD COLUMN `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除' AFTER `update_time`;

ALTER TABLE `author_apply`
    ADD COLUMN `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除' AFTER `update_time`;

ALTER TABLE `review`
    ADD COLUMN `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除' AFTER `createTime`;

ALTER TABLE `author_income`
    ADD COLUMN `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除' AFTER `createTime`;

ALTER TABLE `ai_conversation`
    ADD COLUMN `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除' AFTER `updatedTime`;

ALTER TABLE `comment_like`
    ADD COLUMN `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除' AFTER `createTime`;

ALTER TABLE `notification`
    ADD COLUMN `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除' AFTER `createTime`;

ALTER TABLE `feedback`
    ADD COLUMN `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除' AFTER `update_time`;

-- 初始化所有deleted字段为0
UPDATE `novel` SET `deleted` = 0 WHERE `deleted` IS NULL;
UPDATE `chapter` SET `deleted` = 0 WHERE `deleted` IS NULL;
UPDATE `user` SET `deleted` = 0 WHERE `deleted` IS NULL;
UPDATE `purchase` SET `deleted` = 0 WHERE `deleted` IS NULL;
UPDATE `comment` SET `deleted` = 0 WHERE `deleted` IS NULL;
UPDATE `favorite` SET `deleted` = 0 WHERE `deleted` IS NULL;
UPDATE `rating` SET `deleted` = 0 WHERE `deleted` IS NULL;
UPDATE `recharge` SET `deleted` = 0 WHERE `deleted` IS NULL;
UPDATE `reading_history` SET `deleted` = 0 WHERE `deleted` IS NULL;
UPDATE `subscription` SET `deleted` = 0 WHERE `deleted` IS NULL;
UPDATE `withdrawal` SET `deleted` = 0 WHERE `deleted` IS NULL;
UPDATE `news` SET `deleted` = 0 WHERE `deleted` IS NULL;
UPDATE `author_apply` SET `deleted` = 0 WHERE `deleted` IS NULL;
UPDATE `review` SET `deleted` = 0 WHERE `deleted` IS NULL;
UPDATE `author_income` SET `deleted` = 0 WHERE `deleted` IS NULL;
UPDATE `ai_conversation` SET `deleted` = 0 WHERE `deleted` IS NULL;
UPDATE `comment_like` SET `deleted` = 0 WHERE `deleted` IS NULL;
UPDATE `notification` SET `deleted` = 0 WHERE `deleted` IS NULL;
UPDATE `feedback` SET `deleted` = 0 WHERE `deleted` IS NULL;

SELECT '数据库结构修复完成！' AS message;