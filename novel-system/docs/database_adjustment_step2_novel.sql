-- ============================================================
-- 第二步：novel表调整
-- ============================================================

USE novel_system;

-- 2.1 添加缺失字段
ALTER TABLE `novel`
    ADD COLUMN IF NOT EXISTS `recommend_level` TINYINT DEFAULT NULL COMMENT '推荐等级' AFTER `review_reason`,
    ADD COLUMN IF NOT EXISTS `recommend_weight` INT DEFAULT NULL COMMENT '推荐权重' AFTER `recommend_level`,
    ADD COLUMN IF NOT EXISTS `last_chapter_id` BIGINT DEFAULT NULL COMMENT '最新章节ID' AFTER `recommend_weight`,
    ADD COLUMN IF NOT EXISTS `last_chapter_title` VARCHAR(200) DEFAULT NULL COMMENT '最新章节标题' AFTER `last_chapter_id`,
    ADD COLUMN IF NOT EXISTS `last_update_time` DATETIME DEFAULT NULL COMMENT '最后更新时间' AFTER `last_chapter_title`,
    ADD COLUMN IF NOT EXISTS `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除' AFTER `update_time`;

-- 2.2 修改rating字段精度
ALTER TABLE `novel`
    MODIFY COLUMN `rating` DECIMAL(2,1) NOT NULL DEFAULT 0.0 COMMENT '平均评分（1-5）';

-- 2.3 添加缺失索引
ALTER TABLE `novel`
    ADD INDEX IF NOT EXISTS `idx_last_update` (`last_update_time`);
