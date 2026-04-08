-- ============================================================
-- 第三步：chapter表调整
-- ============================================================

USE novel_system;

-- 3.1 修改title字段长度
ALTER TABLE `chapter`
    MODIFY COLUMN `title` VARCHAR(200) NOT NULL COMMENT '章节标题';

-- 3.2 修改content字段类型（从TEXT改为LONGTEXT）
ALTER TABLE `chapter`
    MODIFY COLUMN `content` LONGTEXT COMMENT '章节正文内容';

-- 3.3 添加缺失字段
ALTER TABLE `chapter`
    ADD COLUMN IF NOT EXISTS `price` DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '本章价格' AFTER `word_count`,
    ADD COLUMN IF NOT EXISTS `is_free` TINYINT NOT NULL DEFAULT 1 COMMENT '是否免费：0-付费 1-免费' AFTER `price`,
    ADD COLUMN IF NOT EXISTS `word_count_status` TINYINT NOT NULL DEFAULT 0 COMMENT '字数统计状态：0-未统计 1-已统计' AFTER `status`,
    ADD COLUMN IF NOT EXISTS `publish_time` DATETIME DEFAULT NULL COMMENT '发布时间' AFTER `offline_time`,
    ADD COLUMN IF NOT EXISTS `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除' AFTER `publish_time`;

-- 3.4 修改review_reason字段类型
ALTER TABLE `chapter`
    MODIFY COLUMN `review_reason` VARCHAR(500) DEFAULT NULL COMMENT '审核原因';

-- 3.5 调整索引（删除旧索引，添加新索引）
ALTER TABLE `chapter`
    DROP INDEX IF EXISTS `idx_chapter_order`,
    ADD INDEX IF NOT EXISTS `idx_novel_order` (`novel_id`, `chapter_order`),
    ADD INDEX IF NOT EXISTS `idx_publish_time` (`publish_time`);
