-- =============================================
-- Extension for chapter pricing and author config
-- =============================================

ALTER TABLE `chapter`
ADD COLUMN `is_vip` INT NOT NULL DEFAULT 0 COMMENT '0-not VIP, 1-VIP exclusive' AFTER `is_free`;

ALTER TABLE `author_pricing_config`
ADD COLUMN `free_chapters_count` INT NOT NULL DEFAULT 3 COMMENT 'free chapters count' AFTER `max_book_price`,
ADD COLUMN `vip_chapters_enabled` INT NOT NULL DEFAULT 0 COMMENT '0-disabled, 1-enabled' AFTER `free_chapters_count`,
ADD COLUMN `custom_pricing_enabled` INT NOT NULL DEFAULT 1 COMMENT '0-disabled, 1-enabled' AFTER `vip_chapters_enabled`;

UPDATE `author_pricing_config` SET `free_chapters_count` = 3 WHERE `free_chapters_count` IS NULL;
UPDATE `author_pricing_config` SET `vip_chapters_enabled` = 0 WHERE `vip_chapters_enabled` IS NULL;
UPDATE `author_pricing_config` SET `custom_pricing_enabled` = 1 WHERE `custom_pricing_enabled` IS NULL;
UPDATE `chapter` SET `is_vip` = 0 WHERE `is_vip` IS NULL;