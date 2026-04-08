-- ============================================================
-- 墨韵书阁数据库结构调整脚本
-- 根据数据库设计说明书进行全面调整
-- 执行日期：2026-04-08
-- 备份文件：backup_novel_system_20260408_full.sql
-- ============================================================

USE novel_system;

-- ============================================================
-- 第一部分：user表调整
-- ============================================================

-- 1.1 添加缺失字段
ALTER TABLE `user`
    ADD COLUMN `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号' AFTER `password`,
    ADD COLUMN `signature` VARCHAR(200) DEFAULT NULL COMMENT '个性签名' AFTER `pen_name`,
    ADD COLUMN `last_login_time` DATETIME DEFAULT NULL COMMENT '最后登录时间' AFTER `signature`,
    ADD COLUMN `last_login_ip` VARCHAR(50) DEFAULT NULL COMMENT '最后登录IP' AFTER `last_login_time`,
    ADD COLUMN `login_count` INT NOT NULL DEFAULT 0 COMMENT '登录次数' AFTER `last_login_ip`,
    ADD COLUMN `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-正常 1-已删除' AFTER `update_time`;

-- 1.2 修改role字段类型（从VARCHAR改为TINYINT）
ALTER TABLE `user`
    MODIFY COLUMN `role` TINYINT NOT NULL DEFAULT 0 COMMENT '角色：0-普通用户(USER) 1-作者(AUTHOR) 2-管理员(ADMIN)';

-- 1.3 修改balance字段精度（从DECIMAL(12,2)改为DECIMAL(10,2)）
ALTER TABLE `user`
    MODIFY COLUMN `balance` DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '总余额',
    MODIFY COLUMN `recharge_balance` DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '充值余额',
    MODIFY COLUMN `gift_balance` DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '赠送余额';

-- 1.4 修改avatar字段长度（从VARCHAR(255)改为VARCHAR(500)）
ALTER TABLE `user`
    MODIFY COLUMN `avatar` VARCHAR(500) DEFAULT NULL COMMENT '头像URL';

-- 1.5 添加缺失索引
ALTER TABLE `user`
    ADD INDEX `idx_phone` (`phone`);

-- 1.6 添加CHECK约束
ALTER TABLE `user`
    ADD CONSTRAINT `fk_user_deleted` CHECK (`deleted` IN (0, 1));

-- ============================================================
-- 第二部分：novel表调整
-- ============================================================

-- 2.1 添加缺失字段
ALTER TABLE `novel`
    ADD COLUMN `recommend_level` TINYINT DEFAULT NULL COMMENT '推荐等级' AFTER `review_reason`,
    ADD COLUMN `recommend_weight` INT DEFAULT NULL COMMENT '推荐权重' AFTER `recommend_level`,
    ADD COLUMN `last_chapter_id` BIGINT DEFAULT NULL COMMENT '最新章节ID' AFTER `recommend_weight`,
    ADD COLUMN `last_chapter_title` VARCHAR(200) DEFAULT NULL COMMENT '最新章节标题' AFTER `last_chapter_id`,
    ADD COLUMN `last_update_time` DATETIME DEFAULT NULL COMMENT '最后更新时间' AFTER `last_chapter_title`,
    ADD COLUMN `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除' AFTER `update_time`;

-- 2.2 修改rating字段精度（从DECIMAL(3,1)改为DECIMAL(2,1)）
ALTER TABLE `novel`
    MODIFY COLUMN `rating` DECIMAL(2,1) NOT NULL DEFAULT 0.0 COMMENT '平均评分（1-5）';

-- 2.3 添加缺失索引
ALTER TABLE `novel`
    ADD INDEX `idx_last_update` (`last_update_time`);

-- ============================================================
-- 第三部分：chapter表调整
-- ============================================================

-- 3.1 修改title字段长度（从VARCHAR(100)改为VARCHAR(200)）
ALTER TABLE `chapter`
    MODIFY COLUMN `title` VARCHAR(200) NOT NULL COMMENT '章节标题';

-- 3.2 修改content字段类型（从TEXT改为LONGTEXT）
ALTER TABLE `chapter`
    MODIFY COLUMN `content` LONGTEXT COMMENT '章节正文内容';

-- 3.3 添加缺失字段
ALTER TABLE `chapter`
    ADD COLUMN `price` DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '本章价格' AFTER `word_count`,
    ADD COLUMN `is_free` TINYINT NOT NULL DEFAULT 1 COMMENT '是否免费：0-付费 1-免费' AFTER `price`,
    ADD COLUMN `word_count_status` TINYINT NOT NULL DEFAULT 0 COMMENT '字数统计状态：0-未统计 1-已统计' AFTER `status`,
    ADD COLUMN `publish_time` DATETIME DEFAULT NULL COMMENT '发布时间' AFTER `offline_time`,
    ADD COLUMN `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除' AFTER `publish_time`;

-- 3.4 修改review_reason字段类型（从TEXT改为VARCHAR(500)）
ALTER TABLE `chapter`
    MODIFY COLUMN `review_reason` VARCHAR(500) DEFAULT NULL COMMENT '审核原因';

-- 3.5 添加缺失索引
ALTER TABLE `chapter`
    ADD INDEX `idx_publish_time` (`publish_time`),
    DROP INDEX `idx_chapter_order`,
    ADD INDEX `idx_novel_order` (`novel_id`, `chapter_order`);

-- ============================================================
-- 第四部分：purchase表调整
-- ============================================================

-- 4.1 添加缺失字段
ALTER TABLE `purchase`
    ADD COLUMN `order_no` VARCHAR(64) NOT NULL COMMENT '订单编号（唯一）' AFTER `id`,
    ADD COLUMN `purchase_type` TINYINT NOT NULL DEFAULT 1 COMMENT '购买类型：1-单章 2-包月' AFTER `chapter_id`,
    ADD COLUMN `payment_method` VARCHAR(20) DEFAULT NULL COMMENT '支付方式：BALANCE/ALIPAY/WX' AFTER `gift_amount`,
    ADD COLUMN `third_party_order_no` VARCHAR(100) DEFAULT NULL COMMENT '第三方订单号' AFTER `payment_method`,
    ADD COLUMN `operate_id` BIGINT DEFAULT NULL COMMENT '操作人ID（管理员操作时）' AFTER `cancel_reason`,
    ADD COLUMN `payment_time` DATETIME DEFAULT NULL COMMENT '支付时间' AFTER `operate_id`,
    ADD COLUMN `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除' AFTER `update_time`;

-- 4.2 修改status字段类型（从INT改为TINYINT）
ALTER TABLE `purchase`
    MODIFY COLUMN `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态：0-待支付 1-已支付 2-已退款 3-已取消';

-- 4.3 修改update_time字段类型（从TIMESTAMP改为DATETIME）
ALTER TABLE `purchase`
    MODIFY COLUMN `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间';

-- 4.4 为order_no生成唯一值（基于现有数据）
UPDATE `purchase` SET `order_no` = CONCAT('ORD', LPAD(`id`, 10, '0'), UNIX_TIMESTAMP(`create_time`)) WHERE `order_no` IS NULL OR `order_no` = '';

-- 4.5 添加缺失索引和约束
ALTER TABLE `purchase`
    ADD UNIQUE KEY `uk_order_no` (`order_no`),
    ADD UNIQUE KEY `uk_user_chapter` (`user_id`, `chapter_id`, `deleted`),
    ADD INDEX `idx_chapter_id` (`chapter_id`),
    ADD INDEX `idx_user_novel` (`user_id`, `novel_id`),
    ADD INDEX `idx_status` (`status`),
    ADD INDEX `idx_create_time` (`create_time`),
    ADD CONSTRAINT `fk_purchase_chapter` FOREIGN KEY (`chapter_id`) REFERENCES `chapter` (`id`);

-- ============================================================
-- 第五部分：comment表调整
-- ============================================================

-- 5.1 修改字符集为utf8mb4_general_ci（保持一致性）
ALTER TABLE `comment`
    CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;

-- 5.2 添加缺失字段
ALTER TABLE `comment`
    ADD COLUMN `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除' AFTER `update_time`;

-- 5.3 添加外键约束
ALTER TABLE `comment`
    ADD CONSTRAINT `fk_comment_novel` FOREIGN KEY (`novel_id`) REFERENCES `novel` (`id`),
    ADD CONSTRAINT `fk_comment_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`);

-- ============================================================
-- 第六部分：favorite表调整
-- ============================================================

-- 6.1 添加缺失字段
ALTER TABLE `favorite`
    ADD COLUMN `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除' AFTER `create_time`;

-- ============================================================
-- 第七部分：其他表的调整（根据需要添加缺失字段）
-- ============================================================

-- 7.1 rating表 - 添加deleted字段
ALTER TABLE `rating`
    ADD COLUMN `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除' AFTER `update_time`;

-- 7.2 recharge表 - 添加deleted字段
ALTER TABLE `recharge`
    ADD COLUMN `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除' AFTER `update_time`;

-- 7.3 reading_history表 - 添加deleted字段
ALTER TABLE `reading_history`
    ADD COLUMN `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除' AFTER `update_time`;

-- 7.4 subscription表 - 添加deleted字段
ALTER TABLE `subscription`
    ADD COLUMN `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除' AFTER `create_time`;

-- 7.5 withdrawal表 - 添加deleted字段
ALTER TABLE `withdrawal`
    ADD COLUMN `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除' AFTER `update_time`;

-- 7.6 feedback表 - 确保有deleted字段（已有则跳过）
-- ALTER TABLE `feedback`
--     ADD COLUMN `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除';

-- 7.7 notification表 - 添加deleted字段
ALTER TABLE `notification`
    ADD COLUMN `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除';

-- 7.8 news表 - 添加deleted字段
ALTER TABLE `news`
    ADD COLUMN `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除' AFTER `update_time`;

-- 7.9 author_apply表 - 添加deleted字段
ALTER TABLE `author_apply`
    ADD COLUMN `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除' AFTER `update_time`;

-- 7.10 review表 - 添加deleted字段
ALTER TABLE `review`
    ADD COLUMN `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除' AFTER `createTime`;

-- 7.11 author_income表 - 添加deleted字段
ALTER TABLE `author_income`
    ADD COLUMN `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除' AFTER `createTime`;

-- 7.12 ai_conversation表 - 添加deleted字段
ALTER TABLE `ai_conversation`
    ADD COLUMN `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除' AFTER `updatedTime`;

-- 7.13 comment_like表 - 添加deleted字段
ALTER TABLE `comment_like`
    ADD COLUMN `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除' AFTER `createTime`;

-- ============================================================
-- 第八部分：数据迁移和修复
-- ============================================================

-- 8.1 迁移user.role数据（从字符串转换为数字）
UPDATE `user` SET `role` = CASE
    WHEN `role` = 'USER' THEN 0
    WHEN `role` = 'AUTHOR' THEN 1
    WHEN `role` = 'ADMIN' THEN 2
    ELSE 0
END WHERE `role` REGEXP '[^0-9]';

-- 8.2 初始化login_count（基于当前数据）
UPDATE `user` SET `login_count` = 1 WHERE `last_login_time` IS NOT NULL;

-- 8.3 确保所有表的deleted字段默认值为0
UPDATE `user` SET `deleted` = 0 WHERE `deleted` IS NULL;
UPDATE `novel` SET `deleted` = 0 WHERE `deleted` IS NULL;
UPDATE `chapter` SET `deleted` = 0 WHERE `deleted` IS NULL;
UPDATE `purchase` SET `deleted` = 0 WHERE `deleted` IS NULL;
UPDATE `comment` SET `deleted` = 0 WHERE `deleted` IS NULL;
UPDATE `favorite` SET `deleted` = 0 WHERE `deleted` IS NULL;

-- ============================================================
-- 脚本执行完成提示
-- ============================================================
SELECT '数据库结构调整脚本执行完成！' AS message;
SELECT COUNT(*) AS total_tables FROM information_schema.TABLES WHERE TABLE_SCHEMA = 'novel_system';
