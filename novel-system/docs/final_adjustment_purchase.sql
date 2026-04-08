-- ============================================================
-- purchase表最终调整脚本
-- ============================================================

USE novel_system;

-- 1. 添加order_no字段
ALTER TABLE `purchase`
    ADD COLUMN `order_no` VARCHAR(64) NOT NULL COMMENT '订单编号（唯一）' AFTER `id`;

-- 2. 为现有数据生成order_no
UPDATE `purchase` SET `order_no` = CONCAT('ORD', LPAD(`id`, 10, '0'), UNIX_TIMESTAMP(`create_time`))
WHERE `order_no` IS NULL OR `order_no` = '' OR `order_no` = '0';

-- 3. 添加其他缺失字段
ALTER TABLE `purchase`
    ADD COLUMN `purchase_type` TINYINT NOT NULL DEFAULT 1 COMMENT '购买类型：1-单章 2-包月' AFTER `chapter_id`,
    ADD COLUMN `payment_method` VARCHAR(20) DEFAULT NULL COMMENT '支付方式：BALANCE/ALIPAY/WX' AFTER `gift_amount`,
    ADD COLUMN `third_party_order_no` VARCHAR(100) DEFAULT NULL COMMENT '第三方订单号' AFTER `payment_method`,
    ADD COLUMN `operate_id` BIGINT DEFAULT NULL COMMENT '操作人ID（管理员操作时）' AFTER `cancel_reason`,
    ADD COLUMN `payment_time` DATETIME DEFAULT NULL COMMENT '支付时间' AFTER `operate_id`,
    ADD COLUMN `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除' AFTER `update_time`;

-- 4. 修改status和update_time字段类型
ALTER TABLE `purchase`
    MODIFY COLUMN `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态：0-待支付 1-已支付 2-已退款 3-已取消',
    MODIFY COLUMN `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间';

-- 5. 添加唯一约束和索引
ALTER TABLE `purchase`
    ADD UNIQUE KEY `uk_order_no` (`order_no`),
    ADD UNIQUE KEY `uk_user_chapter` (`user_id`, `chapter_id`, `deleted`),
    ADD INDEX `idx_chapter_id` (`chapter_id`),
    ADD INDEX `idx_user_novel` (`user_id`, `novel_id`),
    ADD INDEX `idx_status` (`status`),
    ADD INDEX `idx_create_time` (`create_time`);

-- 6. 添加外键约束
ALTER TABLE `purchase`
    ADD CONSTRAINT `fk_purchase_chapter` FOREIGN KEY (`chapter_id`) REFERENCES `chapter` (`id`);

SELECT 'purchase表调整完成' AS status;
