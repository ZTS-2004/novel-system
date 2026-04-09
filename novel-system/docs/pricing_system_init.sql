-- =====================================================
-- 小说系统定价体系优化 - 数据库初始化脚本
-- 版本: 1.0
-- 日期: 2026-04-09
-- 功能: 定价策略、充值套餐、价格配置初始化
-- =====================================================

-- 创建定价策略表
CREATE TABLE IF NOT EXISTS `pricing_strategy` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `strategy_name` varchar(100) NOT NULL COMMENT '策略名称',
    `strategy_code` varchar(50) NOT NULL COMMENT '策略编码',
    `base_price_per_thousand_words` decimal(10,2) DEFAULT 15.00 COMMENT '基础价格（每千字/书币）',
    `free_chapters_count` int DEFAULT 3 COMMENT '免费章节数',
    `whole_book_discount_rate` decimal(5,4) DEFAULT 0.2000 COMMENT '整本购买折扣率（20%优惠）',
    `min_chapter_price` int DEFAULT 8 COMMENT '单章最低价格（书币）',
    `max_chapter_price` int DEFAULT 50 COMMENT '单章最高价格（书币）',
    `hot_novel_premium_rate` decimal(5,4) DEFAULT 0.2000 COMMENT '热门小说溢价率（20%）',
    `vip_author_discount_rate` decimal(5,4) DEFAULT 0.1000 COMMENT 'VIP作者折扣率（10%）',
    `word_count_threshold_low` int DEFAULT 100000 COMMENT '低字数阈值（10万字）',
    `word_count_threshold_high` int DEFAULT 500000 COMMENT '高字数阈值（50万字）',
    `long_novel_discount_rate` decimal(5,4) DEFAULT 0.1000 COMMENT '长篇小说折扣率（10%）',
    `category_adjustments` varchar(500) DEFAULT NULL COMMENT '分类价格调整（JSON格式）',
    `status` tinyint DEFAULT 1 COMMENT '状态：1-启用，0-禁用',
    `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
    `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_strategy_code` (`strategy_code`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='定价策略表';

-- 创建定价配置表
CREATE TABLE IF NOT EXISTS `pricing_config` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `config_key` varchar(100) NOT NULL COMMENT '配置键',
    `config_value` varchar(500) NOT NULL COMMENT '配置值',
    `description` varchar(255) DEFAULT NULL COMMENT '配置描述',
    `status` tinyint DEFAULT 1 COMMENT '状态：1-启用，0-禁用',
    `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
    `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_config_key` (`config_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='定价配置表';

-- 创建充值套餐表
CREATE TABLE IF NOT EXISTS `recharge_package` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `price` decimal(10,2) NOT NULL COMMENT '售价（元）',
    `coins` int NOT NULL COMMENT '获得书币数量',
    `bonus_coins` int DEFAULT 0 COMMENT '赠送书币数量',
    `is_recommended` tinyint DEFAULT 0 COMMENT '是否推荐：1-是，0-否',
    `package_name` varchar(50) DEFAULT NULL COMMENT '套餐名称',
    `sort_order` int DEFAULT 0 COMMENT '排序序号',
    `status` tinyint DEFAULT 1 COMMENT '状态：1-启用，0-禁用',
    `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
    `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_status_sort` (`status`, `sort_order`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='充值套餐表';

-- 插入默认定价策略
INSERT INTO `pricing_strategy` (`strategy_name`, `strategy_code`, `base_price_per_thousand_words`, 
    `free_chapters_count`, `whole_book_discount_rate`, `min_chapter_price`, `max_chapter_price`,
    `hot_novel_premium_rate`, `vip_author_discount_rate`, `word_count_threshold_low`, 
    `word_count_threshold_high`, `long_novel_discount_rate`, `category_adjustments`, `status`) VALUES
('标准定价策略', 'STANDARD', 15.00, 3, 0.2000, 8, 50, 0.2000, 0.1000, 100000, 500000, 0.1000, 
 '玄幻:1.2;都市:1.0;言情:1.1;科幻:1.3;历史:0.9;悬疑:1.15;同人:0.85;文学:0.95', 1);

-- 插入定价配置
INSERT INTO `pricing_config` (`config_key`, `config_value`, `description`, `status`) VALUES
('free_chapters_count', '3', '免费试读章节数', 1),
('hot_novel_read_threshold', '50000', '热门小说阅读量阈值', 1),
('hot_recommend_level_threshold', '3', '热门推荐等级阈值', 1),
('preview_word_count', '500', '章节预览字数', 1),
('ab_test_enabled', 'false', '是否启用A/B测试', 1),
('price_adjustment_cycle_days', '30', '价格调整周期（天）', 1),
('min_recharge_amount', '6', '最低充值金额（元）', 1),
('max_single_purchase_warning', '100', '单次购买金额警告阈值', 1);

-- 插入充值套餐（优化后的档位，匹配常见购买需求）
INSERT INTO `recharge_package` (`price`, `coins`, `bonus_coins`, `is_recommended`, `package_name`, `sort_order`, `status`) VALUES
(6.00, 60, 0, 0, '体验包', 1, 1),        -- 首次体验，可购买6个章节
(12.88, 129, 5, 0, '超值包', 2, 1),       -- 约13元，适合单本短篇
(25.00, 250, 25, 1, '推荐包', 3, 1),      -- 最受欢迎档位，赠送10%
(50.00, 500, 65, 0, '豪华包', 4, 1),      -- 赠送13%，适合整本购买
(98.00, 980, 150, 1, '至尊包', 5, 1),     -- 赠送约15%，性价比高
(198.00, 1980, 400, 1, '旗舰包', 6, 1);   -- 赠送约20%，重度用户首选

-- 添加购买统计表（用于数据分析）
CREATE TABLE IF NOT EXISTS `purchase_statistics` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `stat_date` date NOT NULL COMMENT '统计日期',
    `novel_id` bigint NOT NULL COMMENT '小说ID',
    `chapter_id` bigint DEFAULT NULL COMMENT '章节ID（NULL表示整本）',
    `purchase_type` tinyint NOT NULL COMMENT '购买类型：1-单章，2-整本',
    `purchase_count` int DEFAULT 0 COMMENT '购买次数',
    `total_amount` decimal(12,2) DEFAULT 0.00 COMMENT '总金额',
    `unique_users` int DEFAULT 0 COMMENT '独立用户数',
    `conversion_rate` decimal(5,4) DEFAULT 0.0000 COMMENT '转化率',
    `avg_price` decimal(10,2) DEFAULT 0.00 COMMENT '平均价格',
    `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
    `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_date_novel_chapter_type` (`stat_date`, `novel_id`, `chapter_id`, `purchase_type`),
    KEY `idx_stat_date` (`stat_date`),
    KEY `idx_novel_id` (`novel_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='购买统计表';

-- 添加A/B测试配置表
CREATE TABLE IF NOT EXISTS `ab_test_config` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `test_name` varchar(100) NOT NULL COMMENT '测试名称',
    `test_code` varchar(50) NOT NULL COMMENT '测试编码',
    `test_type` varchar(20) NOT NULL COMMENT '测试类型：PRICING-定价，PACKAGE-套餐，UI-界面',
    `control_group_config` text COMMENT '对照组配置（JSON）',
    `experiment_group_config` text COMMENT '实验组配置（JSON）',
    `traffic_split` decimal(5,2) DEFAULT 50.00 COMMENT '流量分配比例（实验组占比%）',
    `start_time` datetime DEFAULT NULL COMMENT '开始时间',
    `end_time` datetime DEFAULT NULL COMMENT '结束时间',
    `status` tinyint DEFAULT 0 COMMENT '状态：0-未开始，1-进行中，2-已结束',
    `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
    `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_test_code` (`test_code`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='A/B测试配置表';

-- 插入示例A/B测试配置（可选）
INSERT INTO `ab_test_config` (`test_name`, `test_code`, `test_type`, 
    `control_group_config`, `experiment_group_config`, `traffic_split`, `status`) VALUES
('章节定价策略测试', 'PRICING_CHAPTER_001', 'PRICING',
 '{"basePrice": 15, "minPrice": 8, "maxPrice": 50}',
 '{"basePrice": 18, "minPrice": 10, "maxPrice": 55}',
 30.00, 0);

-- 为现有小说更新整本价格（基于字数和章节自动计算）
UPDATE novel n SET n.price = (
    SELECT CEILING(SUM(
        CASE 
            WHEN c.word_count IS NULL THEN 15 * 2
            ELSE (c.wordCount / 1000.0) * 15
        END
    ) * 0.8)
    FROM chapter c 
    WHERE c.novel_id = n.id 
    AND c.status = 1 
    AND c.chapter_order > 3
)
WHERE n.price IS NULL OR n.price = 0;

-- 输出完成信息
SELECT '✅ 定价体系初始化完成' AS message;
SELECT CONCAT('已创建 ', COUNT(*),' 条定价策略') AS info FROM pricing_strategy WHERE status = 1;
SELECT CONCAT('已创建 ', COUNT(*,' 条定价配置') AS info FROM pricing_config WHERE status = 1;
SELECT CONCAT('已创建 ', COUNT(*,' 个充值套餐') AS info FROM recharge_package WHERE status = 1;
