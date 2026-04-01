-- =====================================================
-- 墨韵书阁数据库迁移脚本
-- 版本: V1.0 -> V2.0
-- 日期: 2026-04-01
-- 作者: DBA团队
-- 说明: 从旧表结构迁移到优化后的新表结构
-- 执行前请务必备份数据库！
-- =====================================================

-- 设置字符集
SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- =====================================================
-- 步骤1: 创建备份表
-- =====================================================
CREATE TABLE IF NOT EXISTS `user_backup` AS SELECT * FROM `user`;
CREATE TABLE IF NOT EXISTS `novel_backup` AS SELECT * FROM `novel`;
CREATE TABLE IF NOT EXISTS `chapter_backup` AS SELECT * FROM `chapter`;
CREATE TABLE IF NOT EXISTS `purchase_backup` AS SELECT * FROM `purchase`;
CREATE TABLE IF NOT EXISTS `comment_backup` AS SELECT * FROM `comment`;
CREATE TABLE IF NOT EXISTS `recharge_backup` AS SELECT * FROM `recharge`;
CREATE TABLE IF NOT EXISTS `monthly_ticket_backup` AS SELECT * FROM `monthly_ticket`;
CREATE TABLE IF NOT EXISTS `user_monthly_ticket_backup` AS SELECT * FROM `user_monthly_ticket`;
CREATE TABLE IF NOT EXISTS `author_apply_backup` AS SELECT * FROM `author_apply`;
CREATE TABLE IF NOT EXISTS `author_income_backup` AS SELECT * FROM `author_income`;
CREATE TABLE IF NOT EXISTS `author_monthly_settlement_backup` AS SELECT * FROM `author_monthly_settlement`;
CREATE TABLE IF NOT EXISTS `withdrawal_backup` AS SELECT * FROM `withdrawal`;
CREATE TABLE IF NOT EXISTS `review_backup` AS SELECT * FROM `review`;
CREATE TABLE IF NOT EXISTS `news_backup` AS SELECT * FROM `news`;
CREATE TABLE IF NOT EXISTS `notification_backup` AS SELECT * FROM `notification`;
CREATE TABLE IF NOT EXISTS `feedback_backup` AS SELECT * FROM `feedback`;
CREATE TABLE IF NOT EXISTS `feedback_log_backup` AS SELECT * FROM `feedback_log`;
CREATE TABLE IF NOT EXISTS `ai_config_backup` AS SELECT * FROM `ai_config`;
CREATE TABLE IF NOT EXISTS `ai_knowledge_category_backup` AS SELECT * FROM `ai_knowledge_category`;
CREATE TABLE IF NOT EXISTS `ai_knowledge_backup` AS SELECT * FROM `ai_knowledge`;
CREATE TABLE IF NOT EXISTS `ai_agent_backup` AS SELECT * FROM `ai_agent`;
CREATE TABLE IF NOT EXISTS `ai_conversation_backup` AS SELECT * FROM `ai_conversation`;
CREATE TABLE IF NOT EXISTS `ai_message_backup` AS SELECT * FROM `ai_message`;
CREATE TABLE IF NOT EXISTS `ai_quick_reply_backup` AS SELECT * FROM `ai_quick_reply`;
CREATE TABLE IF NOT EXISTS `ai_transfer_log_backup` AS SELECT * FROM `ai_transfer_log`;
CREATE TABLE IF NOT EXISTS `rating_backup` AS SELECT * FROM `rating`;
CREATE TABLE IF NOT EXISTS `favorite_backup` AS SELECT * FROM `favorite`;
CREATE TABLE IF NOT EXISTS `reading_history_backup` AS SELECT * FROM `reading_history`;
CREATE TABLE IF NOT EXISTS `subscription_backup` AS SELECT * FROM `subscription`;
CREATE TABLE IF NOT EXISTS `comment_like_backup` AS SELECT * FROM `comment_like`;

-- =====================================================
-- 步骤2: 删除旧表的外键约束
-- =====================================================
ALTER TABLE `novel` DROP FOREIGN KEY IF EXISTS `fk_novel_author`;
ALTER TABLE `chapter` DROP FOREIGN KEY IF EXISTS `fk_chapter_novel`;
ALTER TABLE `purchase` DROP FOREIGN KEY IF EXISTS `fk_purchase_user`;
ALTER TABLE `purchase` DROP FOREIGN KEY IF EXISTS `fk_purchase_novel`;
ALTER TABLE `recharge` DROP FOREIGN KEY IF EXISTS `fk_recharge_user`;
ALTER TABLE `author_income` DROP FOREIGN KEY IF EXISTS `fk_income_author`;
ALTER TABLE `author_income` DROP FOREIGN KEY IF EXISTS `fk_income_novel`;
ALTER TABLE `author_monthly_settlement` DROP FOREIGN KEY IF EXISTS `fk_settlement_author`;
ALTER TABLE `author_monthly_settlement` DROP FOREIGN KEY IF EXISTS `fk_settlement_novel`;
ALTER TABLE `withdrawal` DROP FOREIGN KEY IF EXISTS `fk_withdrawal_user`;
ALTER TABLE `review` DROP FOREIGN KEY IF EXISTS `fk_review_reviewer`;
ALTER TABLE `feedback` DROP FOREIGN KEY IF EXISTS `fk_feedback_user`;
ALTER TABLE `feedback_log` DROP FOREIGN KEY IF EXISTS `fk_log_feedback`;
ALTER TABLE `feedback_log` DROP FOREIGN KEY IF EXISTS `fk_log_operator`;
ALTER TABLE `ai_knowledge` DROP FOREIGN KEY IF EXISTS `fk_knowledge_category`;
ALTER TABLE `ai_agent` DROP FOREIGN KEY IF EXISTS `fk_agent_user`;
ALTER TABLE `ai_conversation` DROP FOREIGN KEY IF EXISTS `fk_conversation_user`;
ALTER TABLE `ai_conversation` DROP FOREIGN KEY IF EXISTS `fk_conversation_agent`;
ALTER TABLE `ai_message` DROP FOREIGN KEY IF EXISTS `fk_message_conversation`;
ALTER TABLE `ai_transfer_log` DROP FOREIGN KEY IF EXISTS `fk_transfer_conversation`;
ALTER TABLE `monthly_ticket` DROP FOREIGN KEY IF EXISTS `fk_ticket_user`;
ALTER TABLE `monthly_ticket` DROP FOREIGN KEY IF EXISTS `fk_ticket_novel`;
ALTER TABLE `user_monthly_ticket` DROP FOREIGN KEY IF EXISTS `fk_user_ticket_user`;
ALTER TABLE `author_apply` DROP FOREIGN KEY IF EXISTS `fk_apply_user`;
ALTER TABLE `rating` DROP FOREIGN KEY IF EXISTS `fk_rating_user`;
ALTER TABLE `rating` DROP FOREIGN KEY IF EXISTS `fk_rating_novel`;
ALTER TABLE `favorite` DROP FOREIGN KEY IF EXISTS `fk_favorite_user`;
ALTER TABLE `favorite` DROP FOREIGN KEY IF EXISTS `fk_favorite_novel`;
ALTER TABLE `reading_history` DROP FOREIGN KEY IF EXISTS `fk_history_user`;
ALTER TABLE `reading_history` DROP FOREIGN KEY IF EXISTS `fk_history_novel`;
ALTER TABLE `subscription` DROP FOREIGN KEY IF EXISTS `fk_subscription_user`;
ALTER TABLE `subscription` DROP FOREIGN KEY IF EXISTS `fk_subscription_novel`;
ALTER TABLE `comment` DROP FOREIGN KEY IF EXISTS `fk_comment_novel`;
ALTER TABLE `comment` DROP FOREIGN KEY IF EXISTS `fk_comment_user`;
ALTER TABLE `comment_like` DROP FOREIGN KEY IF EXISTS `fk_like_comment`;
ALTER TABLE `comment_like` DROP FOREIGN KEY IF EXISTS `fk_like_user`;

-- =====================================================
-- 步骤3: 重命名旧表
-- =====================================================
RENAME TABLE `user` TO `user_old`;
RENAME TABLE `novel` TO `novel_old`;
RENAME TABLE `chapter` TO `chapter_old`;
RENAME TABLE `purchase` TO `purchase_old`;
RENAME TABLE `comment` TO `comment_old`;
RENAME TABLE `recharge` TO `recharge_old`;
RENAME TABLE `monthly_ticket` TO `monthly_ticket_old`;
RENAME TABLE `user_monthly_ticket` TO `user_monthly_ticket_old`;
RENAME TABLE `author_apply` TO `author_apply_old`;
RENAME TABLE `author_income` TO `author_income_old`;
RENAME TABLE `author_monthly_settlement` TO `author_monthly_settlement_old`;
RENAME TABLE `withdrawal` TO `withdrawal_old`;
RENAME TABLE `review` TO `review_old`;
RENAME TABLE `news` TO `news_old`;
RENAME TABLE `notification` TO `notification_old`;
RENAME TABLE `feedback` TO `feedback_old`;
RENAME TABLE `feedback_log` TO `feedback_log_old`;
RENAME TABLE `ai_config` TO `ai_config_old`;
RENAME TABLE `ai_knowledge_category` TO `ai_knowledge_category_old`;
RENAME TABLE `ai_knowledge` TO `ai_knowledge_old`;
RENAME TABLE `ai_agent` TO `ai_agent_old`;
RENAME TABLE `ai_conversation` TO `ai_conversation_old`;
RENAME TABLE `ai_message` TO `ai_message_old`;
RENAME TABLE `ai_quick_reply` TO `ai_quick_reply_old`;
RENAME TABLE `ai_transfer_log` TO `ai_transfer_log_old`;
RENAME TABLE `rating` TO `rating_old`;
RENAME TABLE `favorite` TO `favorite_old`;
RENAME TABLE `reading_history` TO `reading_history_old`;
RENAME TABLE `subscription` TO `subscription_old`;
RENAME TABLE `comment_like` TO `comment_like_old`;

-- =====================================================
-- 步骤4: 创建新表结构 (执行schema_optimized.sql)
-- 这里省略，请先执行schema_optimized.sql
-- =====================================================

-- =====================================================
-- 步骤5: 数据迁移
-- =====================================================

-- 5.1 迁移用户数据
INSERT INTO `user` (
    `id`, `username`, `password`, `phone`, `email`, `role`, `balance`, 
    `status`, `gender`, `avatar`, `pen_name`, `signature`,
    `last_login_time`, `last_login_ip`, `login_count`,
    `create_time`, `update_time`
)
SELECT 
    `id`, `username`, `password`, NULL AS `phone`, NULL AS `email`, `role`, `balance`,
    `status`, `gender`, `avatar`, `pen_name`, NULL AS `signature`,
    NULL AS `last_login_time`, NULL AS `last_login_ip`, 0 AS `login_count`,
    `create_time`, `update_time`
FROM `user_old`;

-- 5.2 迁移小说数据
INSERT INTO `novel` (
    `id`, `title`, `author_id`, `category`, `intro`, `cover`, `price`,
    `word_count`, `chapter_count`, `status`, `is_signed`, `is_completed`, `is_vip`,
    `read_count`, `collect_count`, `recommend_count`, `monthly_ticket_count`,
    `rating`, `rating_count`, `review_reason`, `recommend_level`, `recommend_weight`,
    `last_chapter_id`, `last_chapter_title`, `last_update_time`,
    `create_time`, `update_time`
)
SELECT 
    `id`, `title`, `author_id`, `category`, `intro`, `cover`, `price`,
    `word_count`, 0 AS `chapter_count`, `status`, 0 AS `is_signed`, 0 AS `is_completed`, 0 AS `is_vip`,
    `read_count`, 0 AS `collect_count`, 0 AS `recommend_count`, `monthly_ticket_count`,
    ROUND(`rating` / 2, 1) AS `rating`, `rating_count`, `review_reason`, 0 AS `recommend_level`, 0 AS `recommend_weight`,
    NULL AS `last_chapter_id`, NULL AS `last_chapter_title`, NULL AS `last_update_time`,
    `create_time`, `update_time`
FROM `novel_old`;

-- 5.3 迁移章节数据
INSERT INTO `chapter` (
    `id`, `novel_id`, `title`, `content`, `chapter_order`, `word_count`,
    `price`, `is_free`, `status`, `word_count_status`, `review_reason`,
    `publish_time`, `create_time`, `update_time`
)
SELECT 
    `id`, `novel_id`, `title`, `content`, `chapter_order`, `word_count`,
    0.00 AS `price`, 0 AS `is_free`, `status`, 1 AS `word_count_status`, `review_reason`,
    NULL AS `publish_time`, `create_time`, `update_time`
FROM `chapter_old`;

-- 5.4 迁移购买记录数据
INSERT INTO `purchase` (
    `id`, `order_no`, `user_id`, `novel_id`, `chapter_id`, `purchase_type`,
    `amount`, `payment_method`, `third_party_order_no`, `status`, `cancel_reason`,
    `operate_id`, `payment_time`, `create_time`, `update_time`
)
SELECT 
    `id`, 
    CONCAT('PO', DATE_FORMAT(`create_time`, '%Y%m%d'), LPAD(`id`, 10, '0')) AS `order_no`,
    `user_id`, `novel_id`, `chapter_id`, 
    CASE WHEN `chapter_id` IS NULL THEN 2 ELSE 1 END AS `purchase_type`,
    `amount`, 'BALANCE' AS `payment_method`, NULL AS `third_party_order_no`, 
    `status`, `cancel_reason`, `operate_id`, 
    `create_time` AS `payment_time`, `create_time`, `update_time`
FROM `purchase_old`;

-- 5.5 迁移充值记录数据
INSERT INTO `recharge` (
    `id`, `order_no`, `user_id`, `package_id`, `amount`, `actual_amount`, `bonus`,
    `payment_method`, `payment_channel`, `third_party_order_no`, `status`,
    `payment_time`, `expire_time`, `create_time`, `update_time`
)
SELECT 
    `id`, 
    COALESCE(`order_no`, CONCAT('RC', DATE_FORMAT(`create_time`, '%Y%m%d'), LPAD(`id`, 10, '0'))) AS `order_no`,
    `user_id`, NULL AS `package_id`, `amount`, `amount` AS `actual_amount`, `bonus`,
    'ALIPAY' AS `payment_method`, NULL AS `payment_channel`, NULL AS `third_party_order_no`, `status`,
    CASE WHEN `status` = 1 THEN `create_time` ELSE NULL END AS `payment_time`,
    NULL AS `expire_time`, `create_time`, `create_time` AS `update_time`
FROM `recharge_old`;

-- 5.6 迁移评论数据
INSERT INTO `comment` (
    `id`, `novel_id`, `chapter_id`, `user_id`, `parent_id`, `reply_user_id`,
    `comment_type`, `content`, `like_count`, `reply_count`, `report_count`,
    `status`, `audit_status`, `audit_reason`, `ip_address`, `device_info`,
    `create_time`, `update_time`
)
SELECT 
    `id`, `novel_id`, NULL AS `chapter_id`, `user_id`, `parent_id`, NULL AS `reply_user_id`,
    1 AS `comment_type`, `content`, `like_count`, 0 AS `reply_count`, 0 AS `report_count`,
    `status`, 1 AS `audit_status`, NULL AS `audit_reason`, NULL AS `ip_address`, NULL AS `device_info`,
    `create_time`, `update_time`
FROM `comment_old`;

-- 5.7 迁移评论点赞数据
INSERT INTO `comment_like` (`id`, `comment_id`, `user_id`, `create_time`)
SELECT `id`, `comment_id`, `user_id`, `create_time`
FROM `comment_like_old`;

-- 5.8 迁移收藏数据
INSERT INTO `favorite` (`id`, `user_id`, `novel_id`, `status`, `create_time`)
SELECT `id`, `user_id`, `novel_id`, 1 AS `status`, `create_time`
FROM `favorite_old`;

-- 5.9 迁移评分数据
INSERT INTO `rating` (`id`, `user_id`, `novel_id`, `score`, `source`, `create_time`, `update_time`)
SELECT `id`, `user_id`, `novel_id`, LEAST(5, GREATEST(1, `score`)) AS `score`, 'WEB' AS `source`, `create_time`, `update_time`
FROM `rating_old`;

-- 5.10 迁移阅读历史数据
INSERT INTO `reading_history` (
    `id`, `user_id`, `novel_id`, `chapter_id`, `chapter_order`, `progress`,
    `read_duration`, `device_type`, `create_time`, `update_time`
)
SELECT 
    `id`, `user_id`, `novel_id`, `chapter_id`, `chapter_order`, `progress`,
    0 AS `read_duration`, NULL AS `device_type`, `create_time`, `update_time`
FROM `reading_history_old`;

-- 5.11 迁移订阅数据
INSERT INTO `subscription` (`id`, `user_id`, `novel_id`, `status`, `subscribe_time`, `create_time`)
SELECT `id`, `user_id`, `novel_id`, 1 AS `status`, `create_time` AS `subscribe_time`, `create_time`
FROM `subscription_old`;

-- 5.12 迁移月票数据
INSERT INTO `monthly_ticket` (
    `id`, `user_id`, `novel_id`, `ticket_month`, `ticket_count`,
    `source`, `ip_address`, `create_time`
)
SELECT 
    `id`, `user_id`, `novel_id`, `ticket_month`, `ticket_count`,
    'MANUAL' AS `source`, NULL AS `ip_address`, `create_time`
FROM `monthly_ticket_old`;

-- 5.13 迁移用户月票余额数据
INSERT INTO `user_monthly_ticket` (
    `id`, `user_id`, `year_month`, `balance`, `source`, `expire_time`,
    `create_time`, `update_time`
)
SELECT 
    `id`, `user_id`, `ym` AS `year_month`, `balance`, 'SYSTEM' AS `source`, NULL AS `expire_time`,
    `create_time`, `update_time`
FROM `user_monthly_ticket_old`;

-- 5.14 迁移作者申请数据
INSERT INTO `author_apply` (
    `id`, `user_id`, `pen_name`, `reason`, `status`, `reject_reason`,
    `admin_id`, `handle_time`, `source`, `create_time`, `update_time`
)
SELECT 
    `id`, `user_id`, `pen_name`, `reason`, `status`, `reject_reason`,
    `admin_id`, `handle_time`, 'WEB' AS `source`, `create_time`, `update_time`
FROM `author_apply_old`;

-- 5.15 迁移作者收入数据
INSERT INTO `author_income` (
    `id`, `author_id`, `novel_id`, `order_id`, `order_no`, `amount`,
    `type`, `settlement_period`, `status`, `remark`, `create_time`
)
SELECT 
    `id`, `author_id`, `novel_id`, `order_id`, 
    CONCAT('AI', DATE_FORMAT(`create_time`, '%Y%m%d'), LPAD(`id`, 10, '0')) AS `order_no`,
    `amount`, `type`, NULL AS `settlement_period`, `status`, NULL AS `remark`, `create_time`
FROM `author_income_old`;

-- 5.16 迁移作者月度结算数据
INSERT INTO `author_monthly_settlement` (
    `id`, `author_id`, `novel_id`, `year_month`, `ticket_count`,
    `sale_amount`, `reward_amount`, `settlement_amount`, `status`,
    `settle_time`, `pay_time`, `create_time`, `update_time`
)
SELECT 
    `id`, `author_id`, `novel_id`, `year_month`, `ticket_count`,
    0.00 AS `sale_amount`, 0.00 AS `reward_amount`, `settlement_amount`, `status`,
    `settle_time`, NULL AS `pay_time`, `create_time`, `update_time`
FROM `author_monthly_settlement_old`;

-- 5.17 迁移提现数据
INSERT INTO `withdrawal` (
    `id`, `order_no`, `user_id`, `withdrawal_type`, `amount`,
    `bank_name`, `bank_account`, `real_name`, `alipay_account`, `wechat_account`,
    `status`, `reason`, `admin_id`, `audit_time`, `pay_time`,
    `create_time`, `update_time`
)
SELECT 
    `id`, 
    CONCAT('WD', DATE_FORMAT(`create_time`, '%Y%m%d'), LPAD(`id`, 10, '0')) AS `order_no`,
    `user_id`, 'BANK' AS `withdrawal_type`, `amount`,
    `bank_name`, `bank_account`, `real_name`, NULL AS `alipay_account`, NULL AS `wechat_account`,
    `status`, `reason`, `admin_id`, `handle_time` AS `audit_time`, NULL AS `pay_time`,
    `create_time`, `update_time`
FROM `withdrawal_old`;

-- 5.18 迁移审核记录数据
INSERT INTO `review` (
    `id`, `target_type`, `target_id`, `reviewer_id`, `before_status`,
    `after_status`, `result`, `reason`, `create_time`
)
SELECT 
    `id`, `target_type`, `target_id`, `reviewer_id`, NULL AS `before_status`,
    CASE WHEN `result` = 1 THEN 1 ELSE 2 END AS `after_status`, `result`, `reason`, `create_time`
FROM `review_old`;

-- 5.19 迁移新闻数据
INSERT INTO `news` (
    `id`, `title`, `content`, `summary`, `cover_image`, `category`,
    `tags`, `author`, `source`, `publish_time`, `view_count`, `status`,
    `is_carousel`, `carousel_order`, `redirect_url`, `create_time`, `update_time`
)
SELECT 
    `id`, `title`, `content`, `summary`, `cover_image`, `category`,
    NULL AS `tags`, NULL AS `author`, NULL AS `source`, `publish_time`, `view_count`, `status`,
    `is_carousel`, `carousel_order`, `redirect_url`, `create_time`, `update_time`
FROM `news_old`;

-- 5.20 迁移通知数据
INSERT INTO `notification` (
    `id`, `user_id`, `type`, `title`, `content`, `cover_image`, `priority`,
    `status`, `is_read`, `read_time`, `push_status`, `push_time`, `retry_count`,
    `last_error`, `target_type`, `target_value`, `related_id`, `related_type`,
    `novel_id`, `chapter_id`, `jump_path`, `ext_params`, `publish_time`,
    `create_time`, `update_time`
)
SELECT 
    `id`, `user_id`, `type`, `title`, `content`, `cover_image`, `priority`,
    `status`, COALESCE(`is_read`, 0), `read_time`, 0 AS `push_status`, NULL AS `push_time`, COALESCE(`retry_count`, 0),
    `last_error`, `target_type`, `target_value`, `related_id`, `related_type`,
    `novel_id`, `chapter_id`, `jump_path`, `ext_params`, `publish_time`,
    `create_time`, `update_time`
FROM `notification_old`;

-- 5.21 迁移反馈数据
INSERT INTO `feedback` (
    `id`, `user_id`, `user_nickname`, `type`, `target_id`, `target_title`,
    `priority`, `content`, `images`, `device_info`, `status`, `handler_id`,
    `handler_name`, `handle_result`, `handle_time`, `create_time`, `update_time`, `deleted`
)
SELECT 
    `id`, `user_id`, `user_nickname`, `type`, `target_id`, `target_title`,
    `priority`, `content`, `images`, NULL AS `device_info`, `status`, `handler_id`,
    `handler_name`, `handle_result`, `handle_time`, `created_time`, `updated_time`, COALESCE(`deleted`, 0)
FROM `feedback_old`;

-- 5.22 迁移反馈日志数据
INSERT INTO `feedback_log` (
    `id`, `feedback_id`, `operator_id`, `operator_name`, `operator_role`,
    `action`, `before_status`, `after_status`, `content`, `create_time`
)
SELECT 
    `id`, `feedback_id`, `operator_id`, `operator_name`, `operator_role`,
    `action`, `before_status`, `after_status`, `content`, `created_time`
FROM `feedback_log_old`;

-- 5.23 迁移AI配置数据
INSERT INTO `ai_config` (
    `id`, `config_name`, `provider`, `api_key`, `api_url`, `model`,
    `max_tokens`, `temperature`, `rate_limit`, `is_default`, `status`,
    `create_time`, `update_time`
)
SELECT 
    `id`, NULL AS `config_name`, `provider`, `api_key`, `api_url`, `model`,
    2000 AS `max_tokens`, 0.7 AS `temperature`, 60 AS `rate_limit`, `is_default`, `status`,
    `create_time`, `update_time`
FROM `ai_config_old`;

-- 5.24 迁移AI知识库分类数据
INSERT INTO `ai_knowledge_category` (
    `id`, `name`, `parent_id`, `icon`, `description`, `sort_order`,
    `status`, `create_time`, `update_time`
)
SELECT 
    `id`, `name`, COALESCE(`parent_id`, 0) AS `parent_id`, NULL AS `icon`, NULL AS `description`, COALESCE(`sort_order`, 0),
    `status`, `created_time`, `updated_time`
FROM `ai_knowledge_category_old`;

-- 5.25 迁移AI知识库数据
INSERT INTO `ai_knowledge` (
    `id`, `category_id`, `question`, `question_keywords`, `answer`,
    `similar_questions`, `match_rule`, `priority`, `hit_count`, `status`,
    `expire_time`, `create_time`, `update_time`
)
SELECT 
    `id`, `category_id`, `question`, `question_keywords`, `answer`,
    `similar_questions`, 'EXACT' AS `match_rule`, COALESCE(`priority`, 0), COALESCE(`hit_count`, 0), `status`,
    NULL AS `expire_time`, `created_time`, `updated_time`
FROM `ai_knowledge_old`;

-- 5.26 迁移AI代理数据
INSERT INTO `ai_agent` (
    `id`, `user_id`, `agent_name`, `avatar`, `agent_type`, `skills`,
    `status`, `max_conversations`, `current_conversations`, `total_served`,
    `avg_rating`, `service_start_time`, `service_end_time`, `create_time`, `update_time`
)
SELECT 
    `id`, `user_id`, `agent_name`, `avatar`, 'HUMAN' AS `agent_type`, NULL AS `skills`,
    `status`, COALESCE(`max_conversations`, 10), COALESCE(`current_conversations`, 0), COALESCE(`total_served`, 0),
    `avg_rating`, NULL AS `service_start_time`, NULL AS `service_end_time`, `created_time`, `updated_time`
FROM `ai_agent_old`;

-- 5.27 迁移AI会话数据
INSERT INTO `ai_conversation` (
    `id`, `user_id`, `session_id`, `agent_id`, `intent_type`, `source`,
    `status`, `satisfaction_rating`, `start_time`, `end_time`, `duration`,
    `create_time`, `update_time`
)
SELECT 
    `id`, `user_id`, `session_id`, `agent_id`, `intent_type`, COALESCE(`source`, 'WEB'),
    `status`, `rating` AS `satisfaction_rating`, `start_time`, `end_time`, 0 AS `duration`,
    `created_time`, `updated_time`
FROM `ai_conversation_old`;

-- 5.28 迁移AI消息数据
INSERT INTO `ai_message` (
    `id`, `conversation_id`, `sender_type`, `message_type`, `content`,
    `encrypted`, `metadata`, `status`, `response_time`, `create_time`
)
SELECT 
    `id`, `conversation_id`, `sender_type`, COALESCE(`message_type`, 'TEXT'), `content`,
    COALESCE(`encrypted`, 0), `metadata`, 1 AS `status`, 0 AS `response_time`, `created_time`
FROM `ai_message_old`;

-- 5.29 迁移AI快捷回复数据
INSERT INTO `ai_quick_reply` (
    `id`, `keyword`, `content`, `category`, `sort_order`, `use_count`,
    `status`, `create_time`, `update_time`
)
SELECT 
    `id`, `keyword`, `content`, `category`, COALESCE(`sort_order`, 0), 0 AS `use_count`,
    `status`, `created_time`, `updated_time`
FROM `ai_quick_reply_old`;

-- 5.30 迁移AI转接日志数据
INSERT INTO `ai_transfer_log` (
    `id`, `conversation_id`, `from_source`, `to_source`, `from_agent_id`,
    `to_agent_id`, `transfer_reason`, `transfer_status`, `transfer_time`
)
SELECT 
    `id`, `conversation_id`, `from_source`, `to_source`, NULL AS `from_agent_id`,
    `agent_id` AS `to_agent_id`, `transfer_reason`, 1 AS `transfer_status`, `transfer_time`
FROM `ai_transfer_log_old`;

-- =====================================================
-- 步骤6: 更新小说统计字段
-- =====================================================

-- 更新章节总数
UPDATE `novel` n
SET `chapter_count` = (
    SELECT COUNT(*) FROM `chapter` c WHERE c.`novel_id` = n.`id` AND c.`status` = 1
);

-- 更新最后章节信息
UPDATE `novel` n
SET 
    `last_chapter_id` = (
        SELECT c.`id` FROM `chapter` c 
        WHERE c.`novel_id` = n.`id` AND c.`status` = 1 
        ORDER BY c.`chapter_order` DESC LIMIT 1
    ),
    `last_chapter_title` = (
        SELECT c.`title` FROM `chapter` c 
        WHERE c.`novel_id` = n.`id` AND c.`status` = 1 
        ORDER BY c.`chapter_order` DESC LIMIT 1
    ),
    `last_update_time` = (
        SELECT MAX(c.`update_time`) FROM `chapter` c 
        WHERE c.`novel_id` = n.`id` AND c.`status` = 1
    );

-- 更新收藏数
UPDATE `novel` n
SET `collect_count` = (
    SELECT COUNT(*) FROM `favorite` f WHERE f.`novel_id` = n.`id` AND f.`status` = 1
);

-- =====================================================
-- 步骤7: 验证数据完整性
-- =====================================================

-- 验证用户数据
SELECT '用户数据验证' AS `check_item`,
    (SELECT COUNT(*) FROM `user_old`) AS `old_count`,
    (SELECT COUNT(*) FROM `user`) AS `new_count`,
    CASE WHEN (SELECT COUNT(*) FROM `user_old`) = (SELECT COUNT(*) FROM `user`) THEN 'PASS' ELSE 'FAIL' END AS `result`;

-- 验证小说数据
SELECT '小说数据验证' AS `check_item`,
    (SELECT COUNT(*) FROM `novel_old`) AS `old_count`,
    (SELECT COUNT(*) FROM `novel`) AS `new_count`,
    CASE WHEN (SELECT COUNT(*) FROM `novel_old`) = (SELECT COUNT(*) FROM `novel`) THEN 'PASS' ELSE 'FAIL' END AS `result`;

-- 验证章节数据
SELECT '章节数据验证' AS `check_item`,
    (SELECT COUNT(*) FROM `chapter_old`) AS `old_count`,
    (SELECT COUNT(*) FROM `chapter`) AS `new_count`,
    CASE WHEN (SELECT COUNT(*) FROM `chapter_old`) = (SELECT COUNT(*) FROM `chapter`) THEN 'PASS' ELSE 'FAIL' END AS `result`;

-- 验证购买记录数据
SELECT '购买记录数据验证' AS `check_item`,
    (SELECT COUNT(*) FROM `purchase_old`) AS `old_count`,
    (SELECT COUNT(*) FROM `purchase`) AS `new_count`,
    CASE WHEN (SELECT COUNT(*) FROM `purchase_old`) = (SELECT COUNT(*) FROM `purchase`) THEN 'PASS' ELSE 'FAIL' END AS `result`;

-- 验证充值记录数据
SELECT '充值记录数据验证' AS `check_item`,
    (SELECT COUNT(*) FROM `recharge_old`) AS `old_count`,
    (SELECT COUNT(*) FROM `recharge`) AS `new_count`,
    CASE WHEN (SELECT COUNT(*) FROM `recharge_old`) = (SELECT COUNT(*) FROM `recharge`) THEN 'PASS' ELSE 'FAIL' END AS `result`;

-- 验证评论数据
SELECT '评论数据验证' AS `check_item`,
    (SELECT COUNT(*) FROM `comment_old`) AS `old_count`,
    (SELECT COUNT(*) FROM `comment`) AS `new_count`,
    CASE WHEN (SELECT COUNT(*) FROM `comment_old`) = (SELECT COUNT(*) FROM `comment`) THEN 'PASS' ELSE 'FAIL' END AS `result`;

-- =====================================================
-- 步骤8: 清理旧表（可选，建议保留一段时间）
-- =====================================================
-- 警告：执行以下命令将永久删除旧表，请确认数据迁移无误后再执行！

-- DROP TABLE IF EXISTS `user_old`;
-- DROP TABLE IF EXISTS `novel_old`;
-- DROP TABLE IF EXISTS `chapter_old`;
-- DROP TABLE IF EXISTS `purchase_old`;
-- DROP TABLE IF EXISTS `comment_old`;
-- DROP TABLE IF EXISTS `recharge_old`;
-- DROP TABLE IF EXISTS `monthly_ticket_old`;
-- DROP TABLE IF EXISTS `user_monthly_ticket_old`;
-- DROP TABLE IF EXISTS `author_apply_old`;
-- DROP TABLE IF EXISTS `author_income_old`;
-- DROP TABLE IF EXISTS `author_monthly_settlement_old`;
-- DROP TABLE IF EXISTS `withdrawal_old`;
-- DROP TABLE IF EXISTS `review_old`;
-- DROP TABLE IF EXISTS `news_old`;
-- DROP TABLE IF EXISTS `notification_old`;
-- DROP TABLE IF EXISTS `feedback_old`;
-- DROP TABLE IF EXISTS `feedback_log_old`;
-- DROP TABLE IF EXISTS `ai_config_old`;
-- DROP TABLE IF EXISTS `ai_knowledge_category_old`;
-- DROP TABLE IF EXISTS `ai_knowledge_old`;
-- DROP TABLE IF EXISTS `ai_agent_old`;
-- DROP TABLE IF EXISTS `ai_conversation_old`;
-- DROP TABLE IF EXISTS `ai_message_old`;
-- DROP TABLE IF EXISTS `ai_quick_reply_old`;
-- DROP TABLE IF EXISTS `ai_transfer_log_old`;
-- DROP TABLE IF EXISTS `rating_old`;
-- DROP TABLE IF EXISTS `favorite_old`;
-- DROP TABLE IF EXISTS `reading_history_old`;
-- DROP TABLE IF EXISTS `subscription_old`;
-- DROP TABLE IF EXISTS `comment_like_old`;

SET FOREIGN_KEY_CHECKS = 1;

-- =====================================================
-- 迁移完成提示
-- =====================================================
SELECT '数据库迁移完成！' AS `message`,
    '请检查数据完整性，确认无误后可删除旧表' AS `next_step`,
    '建议保留备份表至少7天' AS `recommendation`;
