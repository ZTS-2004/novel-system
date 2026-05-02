-- 为各实体表添加排序字段索引，提升大数据量排序性能
-- 支持10万+记录的高效排序查询

-- 小说表索引
ALTER TABLE `novel` ADD INDEX `idx_novel_id` (`id`);
ALTER TABLE `novel` ADD INDEX `idx_novel_create_time` (`create_time`);
ALTER TABLE `novel` ADD INDEX `idx_novel_read_count` (`read_count`);

-- 章节表索引
ALTER TABLE `chapter` ADD INDEX `idx_chapter_id` (`id`);
ALTER TABLE `chapter` ADD INDEX `idx_chapter_create_time` (`create_time`);

-- 评论表索引
ALTER TABLE `comment` ADD INDEX `idx_comment_id` (`id`);
ALTER TABLE `comment` ADD INDEX `idx_comment_create_time` (`create_time`);
ALTER TABLE `comment` ADD INDEX `idx_comment_like_count` (`like_count`);

-- 用户表索引
ALTER TABLE `user` ADD INDEX `idx_user_id` (`id`);
ALTER TABLE `user` ADD INDEX `idx_user_create_time` (`create_time`);
ALTER TABLE `user` ADD INDEX `idx_user_last_login_time` (`last_login_time`);

-- 作者申请表索引
ALTER TABLE `author_apply` ADD INDEX `idx_author_apply_id` (`id`);
ALTER TABLE `author_apply` ADD INDEX `idx_author_apply_create_time` (`create_time`);

-- 充值订单表索引
ALTER TABLE `recharge` ADD INDEX `idx_recharge_id` (`id`);
ALTER TABLE `recharge` ADD INDEX `idx_recharge_create_time` (`create_time`);
ALTER TABLE `recharge` ADD INDEX `idx_recharge_amount` (`amount`);

-- 购买订单表索引
ALTER TABLE `purchase` ADD INDEX `idx_purchase_id` (`id`);
ALTER TABLE `purchase` ADD INDEX `idx_purchase_create_time` (`create_time`);

-- 新闻表索引
ALTER TABLE `news` ADD INDEX `idx_news_id` (`id`);
ALTER TABLE `news` ADD INDEX `idx_news_publish_time` (`publish_time`);
ALTER TABLE `news` ADD INDEX `idx_news_view_count` (`view_count`);

-- 反馈表索引
ALTER TABLE `feedback` ADD INDEX `idx_feedback_id` (`id`);
ALTER TABLE `feedback` ADD INDEX `idx_feedback_created_time` (`created_time`);
ALTER TABLE `feedback` ADD INDEX `idx_feedback_priority` (`priority`);

-- AI配置表索引
ALTER TABLE `ai_config` ADD INDEX `idx_ai_config_id` (`id`);
ALTER TABLE `ai_config` ADD INDEX `idx_ai_config_create_time` (`create_time`);
