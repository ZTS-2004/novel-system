-- ============================================================
-- chapter表最终调整脚本
-- ============================================================

USE novel_system;

-- 1. 修改title字段长度（从VARCHAR(100)改为VARCHAR(200)）
ALTER TABLE `chapter`
    MODIFY COLUMN `title` VARCHAR(200) NOT NULL COMMENT '章节标题';

-- 2. 修改content字段类型（从TEXT改为LONGTEXT）
ALTER TABLE `chapter`
    MODIFY COLUMN `content` LONGTEXT COMMENT '章节正文内容';

-- 3. 添加缺失字段
ALTER TABLE `chapter`
    ADD COLUMN `price` DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '本章价格' AFTER `word_count`,
    ADD COLUMN `is_free` TINYINT NOT NULL DEFAULT 1 COMMENT '是否免费：0-付费 1-免费' AFTER `price`,
    ADD COLUMN `word_count_status` TINYINT NOT NULL DEFAULT 0 COMMENT '字数统计状态：0-未统计 1-已统计' AFTER `status`,
    ADD COLUMN `publish_time` DATETIME DEFAULT NULL COMMENT '发布时间' AFTER `offline_time`,
    ADD COLUMN `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除' AFTER `publish_time`;

-- 4. 修改review_reason字段类型（从TEXT改为VARCHAR(500)）
ALTER TABLE `chapter`
    MODIFY COLUMN `review_reason` VARCHAR(500) DEFAULT NULL COMMENT '审核原因';

-- 5. 调整索引
ALTER TABLE `chapter`
    DROP INDEX `idx_chapter_order`,
    ADD INDEX `idx_novel_order` (`novel_id`, `chapter_order`),
    ADD INDEX `idx_publish_time` (`publish_time`);

SELECT 'chapter表调整完成' AS status;
