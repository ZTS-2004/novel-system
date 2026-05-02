-- 新闻表结构升级脚本
-- 执行日期: 2026-05-02
-- 说明: 将旧版 news 表结构升级为与实体类一致的新结构

-- 1. 重命名旧字段
ALTER TABLE `news` CHANGE COLUMN `type` `category` VARCHAR(50) DEFAULT NULL COMMENT '分类';
ALTER TABLE `news` CHANGE COLUMN `image_url` `cover_image` VARCHAR(500) DEFAULT NULL COMMENT '封面图片URL';
ALTER TABLE `news` CHANGE COLUMN `sort_order` `carousel_order` INT NOT NULL DEFAULT 99 COMMENT '轮播排序（数值越小越靠前）';

-- 2. 添加缺失字段
ALTER TABLE `news` ADD COLUMN `summary` VARCHAR(500) DEFAULT NULL COMMENT '摘要' AFTER `content`;
ALTER TABLE `news` ADD COLUMN `publish_time` DATETIME DEFAULT NULL COMMENT '发布时间' AFTER `category`;
ALTER TABLE `news` ADD COLUMN `view_count` INT NOT NULL DEFAULT 0 COMMENT '浏览量' AFTER `publish_time`;
ALTER TABLE `news` ADD COLUMN `redirect_url` VARCHAR(500) DEFAULT NULL COMMENT '跳转链接' AFTER `carousel_order`;
ALTER TABLE `news` ADD COLUMN `create_by` BIGINT DEFAULT NULL COMMENT '创建人ID' AFTER `status`;
ALTER TABLE `news` ADD COLUMN `update_by` BIGINT DEFAULT NULL COMMENT '更新人ID' AFTER `create_by`;
ALTER TABLE `news` ADD COLUMN `deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除: 0-正常, 1-已删除' AFTER `update_by`;

-- 3. 更新字段注释
ALTER TABLE `news` MODIFY COLUMN `title` VARCHAR(200) NOT NULL COMMENT '标题';
ALTER TABLE `news` MODIFY COLUMN `content` TEXT DEFAULT NULL COMMENT '正文内容';
ALTER TABLE `news` MODIFY COLUMN `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态: 0-草稿, 1-已发布, 2-已下架';
ALTER TABLE `news` MODIFY COLUMN `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间';
ALTER TABLE `news` MODIFY COLUMN `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间';

-- 4. 添加索引
ALTER TABLE `news` ADD INDEX `idx_category` (`category`);
ALTER TABLE `news` ADD INDEX `idx_status` (`status`);
ALTER TABLE `news` ADD INDEX `idx_is_carousel` (`is_carousel`);
ALTER TABLE `news` ADD INDEX `idx_publish_time` (`publish_time`);
