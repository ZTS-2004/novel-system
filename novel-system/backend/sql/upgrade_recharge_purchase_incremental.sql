-- ============================================
-- 充值购买模块增量升级SQL (在已有基础上补充缺失字段)
-- 执行时间: 2026-04-16
-- ============================================

-- 1. purchase表补充缺失字段
ALTER TABLE `purchase` ADD COLUMN `is_waived` TINYINT DEFAULT 0 COMMENT '是否已被整本豁免: 0=否 1=是' AFTER `chapter_id`;
ALTER TABLE `purchase` ADD COLUMN `waive_id` BIGINT DEFAULT NULL COMMENT '关联的整本Purchase记录ID' AFTER `is_waived`;

-- 2. author_income表补充缺失字段
ALTER TABLE `author_income` ADD COLUMN `platform_amount` DECIMAL(10,2) DEFAULT 0.00 COMMENT '平台收益金额' AFTER `amount`;
ALTER TABLE `author_income` ADD COLUMN `user_id` BIGINT DEFAULT NULL COMMENT '付款用户ID' AFTER `platform_amount`;
ALTER TABLE `author_income` ADD COLUMN `novel_title` VARCHAR(200) DEFAULT NULL COMMENT '小说标题(冗余)' AFTER `user_id`;
ALTER TABLE `author_income` ADD COLUMN `chapter_id` BIGINT DEFAULT NULL COMMENT '章节ID' AFTER `novel_title`;
ALTER TABLE `author_income` ADD COLUMN `source` VARCHAR(20) DEFAULT NULL COMMENT '来源: RECHARGE=充值消费 GIFT=赠送消费' AFTER `chapter_id`;
ALTER TABLE `author_income` ADD COLUMN `settle_status` TINYINT DEFAULT 0 COMMENT '结算状态: 0=未结算 1=已结算' AFTER `status`;
ALTER TABLE `author_income` ADD COLUMN `settle_month` VARCHAR(20) DEFAULT NULL COMMENT '结算月份: 2026-04' AFTER `settle_status`;

-- 3. chapter表增加作者自定义价格字段
ALTER TABLE `chapter` ADD COLUMN `author_price` DECIMAL(10,2) DEFAULT 0.00 COMMENT '作者自定义价格' AFTER `price`;

-- 4. 新增 author_pricing_config 表
DROP TABLE IF EXISTS `author_pricing_config`;
CREATE TABLE `author_pricing_config` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `author_id` BIGINT NOT NULL COMMENT '作者ID',
    `price_per_thousand_words` DECIMAL(6,2) DEFAULT 5.00 COMMENT '每千字价格(书币)',
    `min_chapter_price` INT DEFAULT 5 COMMENT '单章最低价(书币)',
    `max_chapter_price` INT DEFAULT 50 COMMENT '单章最高价(书币)',
    `max_book_price` INT DEFAULT 500 COMMENT '全本最高总价(书币)',
    `status` INT NOT NULL DEFAULT 1 COMMENT '状态: 1=启用 0=禁用',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_author_id` (`author_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='作者定价配置表';

-- 5. 新增 platform_income 表
DROP TABLE IF EXISTS `platform_income`;
CREATE TABLE `platform_income` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `order_no` VARCHAR(64) DEFAULT NULL COMMENT '订单号',
    `user_id` BIGINT DEFAULT NULL COMMENT '付款用户ID',
    `author_id` BIGINT DEFAULT NULL COMMENT '作者ID',
    `novel_id` BIGINT DEFAULT NULL COMMENT '小说ID',
    `chapter_id` BIGINT DEFAULT NULL COMMENT '章节ID',
    `purchase_id` BIGINT DEFAULT NULL COMMENT 'Purchase记录ID',
    `amount` DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '平台收益金额',
    `recharge_amount` DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '充值余额支付部分',
    `gift_amount` DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '赠送余额支付部分',
    `type` VARCHAR(50) DEFAULT NULL COMMENT '收益类型: CHAPTER_PURCHASE/NOVEL_PURCHASE',
    `source` VARCHAR(20) DEFAULT NULL COMMENT '来源: RECHARGE=充值消费 GIFT=赠送消费',
    `status` INT NOT NULL DEFAULT 1 COMMENT '状态: 1=有效 0=已撤销',
    `settle_status` TINYINT DEFAULT 0 COMMENT '结算状态: 0=未结算 1=已结算',
    `settle_month` VARCHAR(20) DEFAULT NULL COMMENT '结算月份',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_author_id` (`author_id`),
    KEY `idx_novel_id` (`novel_id`),
    KEY `idx_purchase_id` (`purchase_id`),
    KEY `idx_settle_status` (`settle_status`),
    KEY `idx_settle_month` (`settle_month`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='平台收益表';

-- 6. 新增 platform_wallet 表
DROP TABLE IF EXISTS `platform_wallet`;
CREATE TABLE `platform_wallet` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `balance` DECIMAL(15,2) NOT NULL DEFAULT 0.00 COMMENT '账户余额',
    `total_income` DECIMAL(15,2) NOT NULL DEFAULT 0.00 COMMENT '累计收益',
    `recharge_income` DECIMAL(15,2) NOT NULL DEFAULT 0.00 COMMENT '充值收益',
    `gift_income` DECIMAL(15,2) NOT NULL DEFAULT 0.00 COMMENT '赠送收益',
    `total_refund` DECIMAL(15,2) NOT NULL DEFAULT 0.00 COMMENT '累计退款',
    `total_subsidy` DECIMAL(15,2) NOT NULL DEFAULT 0.00 COMMENT '累计补贴作者金额',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='平台账户表';

-- 初始化平台账户
INSERT INTO `platform_wallet` (`id`, `balance`, `total_income`, `recharge_income`, `gift_income`, `total_refund`, `total_subsidy`) VALUES (1, 0.00, 0.00, 0.00, 0.00, 0.00, 0.00);

-- 7. 新增 novel_completion_apply 表
DROP TABLE IF EXISTS `novel_completion_apply`;
CREATE TABLE `novel_completion_apply` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `novel_id` BIGINT NOT NULL COMMENT '小说ID',
    `author_id` BIGINT NOT NULL COMMENT '作者ID',
    `status` INT NOT NULL DEFAULT 0 COMMENT '状态: 0=待审核 1=已通过 2=已拒绝',
    `apply_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '申请时间',
    `review_time` DATETIME DEFAULT NULL COMMENT '审核时间',
    `review_admin_id` BIGINT DEFAULT NULL COMMENT '审核管理员ID',
    `reject_reason` VARCHAR(500) DEFAULT NULL COMMENT '拒绝原因',
    PRIMARY KEY (`id`),
    KEY `idx_novel_id` (`novel_id`),
    KEY `idx_author_id` (`author_id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='小说完结申请表';

-- 8. author_monthly_settlement表已有票券结算模式，跳过本步骤

-- 9. 为已有数据打补丁
UPDATE `author_income` SET `source` = 'RECHARGE' WHERE `type` IN ('CHAPTER_PURCHASE', 'NOVEL_PURCHASE');
