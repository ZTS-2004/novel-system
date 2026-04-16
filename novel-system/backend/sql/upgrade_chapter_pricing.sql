-- =============================================
-- 扩展作者定价配置表和章节表
-- Novel System Database Extension
-- =============================================

-- ----------------------------
-- 扩展 chapter 表字段
-- ----------------------------
ALTER TABLE `chapter`
ADD COLUMN `is_vip` INT NOT NULL DEFAULT 0 COMMENT '是否VIP专属章节：0-否, 1-是' AFTER `is_free`;

-- ----------------------------
-- 扩展 author_pricing_config 表字段
-- ----------------------------
ALTER TABLE `author_pricing_config`
ADD COLUMN `free_chapters_count` INT NOT NULL DEFAULT 3 COMMENT '免费章节数量' AFTER `max_book_price`,
ADD COLUMN `vip_chapters_enabled` INT NOT NULL DEFAULT 0 COMMENT '是否启用VIP章节：0-否, 1-是' AFTER `free_chapters_count`,
ADD COLUMN `custom_pricing_enabled` INT NOT NULL DEFAULT 1 COMMENT '是否启用自定义定价：0-否, 1-是' AFTER `vip_chapters_enabled`;

-- ----------------------------
-- 更新 existing 数据
-- ----------------------------
UPDATE `author_pricing_config` SET `free_chapters_count` = 3 WHERE `free_chapters_count` IS NULL;
UPDATE `author_pricing_config` SET `vip_chapters_enabled` = 0 WHERE `vip_chapters_enabled` IS NULL;
UPDATE `author_pricing_config` SET `custom_pricing_enabled` = 1 WHERE `custom_pricing_enabled` IS NULL;
UPDATE `chapter` SET `is_vip` = 0 WHERE `is_vip` IS NULL;