-- =====================================================
-- 墨韵书阁数据库优化设计方案
-- 版本: V2.0
-- 日期: 2026-04-01
-- 作者: DBA团队
-- 说明: 基于业务需求和性能优化的数据库重构方案
-- =====================================================

-- 设置字符集
SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- =====================================================
-- 1. 用户表 (user)
-- 优化点:
-- - 新增手机号字段及唯一索引
-- - 新增email唯一索引
-- - 新增安全审计字段(最后登录时间/IP)
-- - pen_name添加唯一索引
-- - 优化索引设计
-- =====================================================
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    `username` VARCHAR(50) NOT NULL COMMENT '用户名',
    `password` VARCHAR(255) NOT NULL COMMENT '密码(BCrypt加密)',
    `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
    `email` VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
    `role` VARCHAR(20) NOT NULL DEFAULT 'USER' COMMENT '角色: USER/AUTHOR/ADMIN',
    `balance` DECIMAL(12,2) NOT NULL DEFAULT 0.00 COMMENT '账户余额',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态: 0-禁用 1-正常',
    `gender` TINYINT DEFAULT 0 COMMENT '性别: 0-保密 1-男 2-女',
    `avatar` VARCHAR(255) DEFAULT NULL COMMENT '头像URL',
    `pen_name` VARCHAR(50) DEFAULT NULL COMMENT '作者笔名',
    `signature` VARCHAR(200) DEFAULT NULL COMMENT '个性签名',
    `last_login_time` DATETIME DEFAULT NULL COMMENT '最后登录时间',
    `last_login_ip` VARCHAR(50) DEFAULT NULL COMMENT '最后登录IP',
    `login_count` INT DEFAULT 0 COMMENT '登录次数',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`),
    UNIQUE KEY `uk_phone` (`phone`),
    UNIQUE KEY `uk_email` (`email`),
    UNIQUE KEY `uk_pen_name` (`pen_name`),
    KEY `idx_role` (`role`),
    KEY `idx_status` (`status`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='用户表';

-- =====================================================
-- 2. 小说表 (novel)
-- 优化点:
-- - 移除冗余字段author_name
-- - 新增签约状态字段
-- - 新增推荐位和推荐权重字段
-- - 新增完结状态字段
-- - 优化评分字段精度
-- - 新增最后更新章节时间
-- - 添加全文索引支持标题搜索
-- =====================================================
DROP TABLE IF EXISTS `novel`;
CREATE TABLE `novel` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '小说ID',
    `title` VARCHAR(100) NOT NULL COMMENT '小说标题',
    `author_id` BIGINT NOT NULL COMMENT '作者ID',
    `category` VARCHAR(20) NOT NULL COMMENT '分类: 玄幻/仙侠/都市/武侠/历史/科幻/悬疑/言情/穿越',
    `intro` TEXT COMMENT '简介',
    `cover` VARCHAR(255) DEFAULT NULL COMMENT '封面URL',
    `price` DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '价格(元/千字)',
    `word_count` INT NOT NULL DEFAULT 0 COMMENT '总字数',
    `chapter_count` INT NOT NULL DEFAULT 0 COMMENT '章节总数',
    `status` TINYINT NOT NULL DEFAULT 0 COMMENT '审核状态: 0-待审核 1-已通过 2-已拒绝 3-已下架',
    `is_signed` TINYINT DEFAULT 0 COMMENT '签约状态: 0-未签约 1-已签约',
    `is_completed` TINYINT DEFAULT 0 COMMENT '完结状态: 0-连载中 1-已完结',
    `is_vip` TINYINT DEFAULT 0 COMMENT 'VIP作品: 0-否 1-是',
    `read_count` INT NOT NULL DEFAULT 0 COMMENT '阅读量',
    `collect_count` INT NOT NULL DEFAULT 0 COMMENT '收藏数',
    `recommend_count` INT NOT NULL DEFAULT 0 COMMENT '推荐票数',
    `monthly_ticket_count` INT NOT NULL DEFAULT 0 COMMENT '月票数',
    `rating` DECIMAL(2,1) DEFAULT 0.0 COMMENT '评分(5分制)',
    `rating_count` INT NOT NULL DEFAULT 0 COMMENT '评分人数',
    `review_reason` TEXT COMMENT '审核意见',
    `recommend_level` INT DEFAULT 0 COMMENT '推荐等级: 0-无 1-轮播 2-首页推荐 3-分类推荐',
    `recommend_weight` INT DEFAULT 0 COMMENT '推荐权重(数字越大越靠前)',
    `last_chapter_id` BIGINT DEFAULT NULL COMMENT '最新章节ID',
    `last_chapter_title` VARCHAR(100) DEFAULT NULL COMMENT '最新章节标题',
    `last_update_time` DATETIME DEFAULT NULL COMMENT '最后更新时间',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_title_author` (`title`, `author_id`),
    KEY `idx_author_id` (`author_id`),
    KEY `idx_category` (`category`),
    KEY `idx_status` (`status`),
    KEY `idx_is_signed` (`is_signed`),
    KEY `idx_is_completed` (`is_completed`),
    KEY `idx_read_count` (`read_count` DESC),
    KEY `idx_monthly_ticket_count` (`monthly_ticket_count` DESC),
    KEY `idx_rating` (`rating` DESC),
    KEY `idx_recommend` (`recommend_level`, `recommend_weight` DESC),
    KEY `idx_last_update_time` (`last_update_time` DESC),
    KEY `idx_create_time` (`create_time` DESC),
    FULLTEXT KEY `ft_title` (`title`) WITH PARSER ngram,
    CONSTRAINT `fk_novel_author` FOREIGN KEY (`author_id`) REFERENCES `user` (`id`) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='小说表';

-- =====================================================
-- 3. 章节表 (chapter)
-- 优化点:
-- - content改为LONGTEXT支持大章节
-- - 新增是否免费字段
-- - 新增章节价格字段
-- - 新增字数审核状态
-- - 新增发布时间字段
-- - 优化索引设计
-- =====================================================
DROP TABLE IF EXISTS `chapter`;
CREATE TABLE `chapter` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '章节ID',
    `novel_id` BIGINT NOT NULL COMMENT '小说ID',
    `title` VARCHAR(100) NOT NULL COMMENT '章节标题',
    `content` LONGTEXT COMMENT '章节内容',
    `chapter_order` INT NOT NULL DEFAULT 0 COMMENT '章节序号',
    `word_count` INT NOT NULL DEFAULT 0 COMMENT '字数',
    `price` DECIMAL(10,2) DEFAULT 0.00 COMMENT '章节价格(元)',
    `is_free` TINYINT DEFAULT 0 COMMENT '是否免费: 0-否 1-是',
    `status` TINYINT NOT NULL DEFAULT 0 COMMENT '审核状态: 0-待审核 1-已通过 2-已拒绝',
    `word_count_status` TINYINT DEFAULT 1 COMMENT '字数审核: 0-异常 1-正常',
    `review_reason` TEXT COMMENT '审核意见',
    `publish_time` DATETIME DEFAULT NULL COMMENT '发布时间',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_novel_order` (`novel_id`, `chapter_order`),
    KEY `idx_novel_id` (`novel_id`),
    KEY `idx_status` (`status`),
    KEY `idx_publish_time` (`publish_time` DESC),
    KEY `idx_create_time` (`create_time`),
    CONSTRAINT `fk_chapter_novel` FOREIGN KEY (`novel_id`) REFERENCES `novel` (`id`) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='章节表';

-- =====================================================
-- 4. 购买记录表 (purchase)
-- 优化点:
-- - 新增订单号字段
-- - 新增支付方式字段
-- - 新增购买类型字段
-- - 新增支付时间字段
-- - 优化唯一索引设计
-- - 新增第三方订单号字段
-- =====================================================
DROP TABLE IF EXISTS `purchase`;
CREATE TABLE `purchase` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '购买ID',
    `order_no` VARCHAR(32) NOT NULL COMMENT '订单号',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `novel_id` BIGINT NOT NULL COMMENT '小说ID',
    `chapter_id` BIGINT DEFAULT NULL COMMENT '章节ID(整本购买为NULL)',
    `purchase_type` TINYINT NOT NULL DEFAULT 1 COMMENT '购买类型: 1-单章购买 2-整本购买',
    `amount` DECIMAL(10,2) NOT NULL COMMENT '支付金额',
    `payment_method` VARCHAR(20) DEFAULT 'BALANCE' COMMENT '支付方式: BALANCE-余额 ALIPAY-支付宝 WECHAT-微信',
    `third_party_order_no` VARCHAR(64) DEFAULT NULL COMMENT '第三方订单号',
    `status` TINYINT DEFAULT 1 COMMENT '状态: 0-已取消 1-正常 2-已退款',
    `cancel_reason` VARCHAR(500) DEFAULT NULL COMMENT '取消原因',
    `operate_id` BIGINT DEFAULT NULL COMMENT '操作人ID',
    `payment_time` DATETIME DEFAULT NULL COMMENT '支付时间',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_order_no` (`order_no`),
    UNIQUE KEY `uk_user_novel_chapter` (`user_id`, `novel_id`, `chapter_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_novel_id` (`novel_id`),
    KEY `idx_status` (`status`),
    KEY `idx_payment_method` (`payment_method`),
    KEY `idx_create_time` (`create_time` DESC),
    KEY `idx_payment_time` (`payment_time` DESC),
    CONSTRAINT `fk_purchase_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE SET NULL,
    CONSTRAINT `fk_purchase_novel` FOREIGN KEY (`novel_id`) REFERENCES `novel` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='购买记录表';

-- =====================================================
-- 5. 充值记录表 (recharge)
-- 优化点:
-- - 新增支付方式字段
-- - 新增支付时间字段
-- - 新增第三方订单号字段
-- - 新增支付渠道字段
-- - 新增实际支付金额字段
-- - 新增充值套餐ID字段
-- =====================================================
DROP TABLE IF EXISTS `recharge`;
CREATE TABLE `recharge` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '充值ID',
    `order_no` VARCHAR(32) NOT NULL COMMENT '订单号',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `package_id` BIGINT DEFAULT NULL COMMENT '充值套餐ID',
    `amount` DECIMAL(10,2) NOT NULL COMMENT '充值金额',
    `actual_amount` DECIMAL(10,2) NOT NULL COMMENT '实际支付金额',
    `bonus` DECIMAL(10,2) DEFAULT 0.00 COMMENT '赠送金额',
    `payment_method` VARCHAR(20) NOT NULL COMMENT '支付方式: ALIPAY-支付宝 WECHAT-微信',
    `payment_channel` VARCHAR(20) DEFAULT NULL COMMENT '支付渠道: APP/H5/NATIVE',
    `third_party_order_no` VARCHAR(64) DEFAULT NULL COMMENT '第三方订单号',
    `status` TINYINT DEFAULT 0 COMMENT '状态: 0-待支付 1-已支付 2-已取消 3-已退款',
    `payment_time` DATETIME DEFAULT NULL COMMENT '支付时间',
    `expire_time` DATETIME DEFAULT NULL COMMENT '过期时间',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_order_no` (`order_no`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_status` (`status`),
    KEY `idx_payment_method` (`payment_method`),
    KEY `idx_create_time` (`create_time` DESC),
    KEY `idx_payment_time` (`payment_time` DESC),
    CONSTRAINT `fk_recharge_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='充值记录表';

-- =====================================================
-- 6. 评论表 (comment)
-- 优化点:
-- - 新增评论类型字段
-- - 新增审核状态字段
-- - 新增IP地址字段
-- - 新增举报次数字段
-- - 新增设备信息字段
-- - 优化索引设计
-- =====================================================
DROP TABLE IF EXISTS `comment`;
CREATE TABLE `comment` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '评论ID',
    `novel_id` BIGINT NOT NULL COMMENT '小说ID',
    `chapter_id` BIGINT DEFAULT NULL COMMENT '章节ID(书评为NULL)',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `parent_id` BIGINT DEFAULT NULL COMMENT '父评论ID',
    `reply_user_id` BIGINT DEFAULT NULL COMMENT '回复用户ID',
    `comment_type` TINYINT DEFAULT 1 COMMENT '评论类型: 1-章节评论 2-书评',
    `content` TEXT NOT NULL COMMENT '评论内容',
    `like_count` INT DEFAULT 0 COMMENT '点赞数',
    `reply_count` INT DEFAULT 0 COMMENT '回复数',
    `report_count` INT DEFAULT 0 COMMENT '举报次数',
    `status` TINYINT DEFAULT 1 COMMENT '状态: 0-待审核 1-正常 2-已删除 3-已屏蔽',
    `audit_status` TINYINT DEFAULT 1 COMMENT '审核状态: 0-待审核 1-已通过 2-已拒绝',
    `audit_reason` VARCHAR(200) DEFAULT NULL COMMENT '审核意见',
    `ip_address` VARCHAR(50) DEFAULT NULL COMMENT 'IP地址',
    `device_info` VARCHAR(200) DEFAULT NULL COMMENT '设备信息',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_novel_id` (`novel_id`),
    KEY `idx_chapter_id` (`chapter_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_parent_id` (`parent_id`),
    KEY `idx_status` (`status`),
    KEY `idx_create_time` (`create_time` DESC),
    KEY `idx_comment_type` (`comment_type`),
    CONSTRAINT `fk_comment_novel` FOREIGN KEY (`novel_id`) REFERENCES `novel` (`id`) ON DELETE SET NULL,
    CONSTRAINT `fk_comment_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='评论表';

-- =====================================================
-- 7. 评论点赞表 (comment_like)
-- 优化点:
-- - 新增唯一索引防止重复点赞
-- - 优化索引设计
-- =====================================================
DROP TABLE IF EXISTS `comment_like`;
CREATE TABLE `comment_like` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '点赞ID',
    `comment_id` BIGINT NOT NULL COMMENT '评论ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_comment_user` (`comment_id`, `user_id`),
    KEY `idx_user_id` (`user_id`),
    CONSTRAINT `fk_like_comment` FOREIGN KEY (`comment_id`) REFERENCES `comment` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_like_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='评论点赞表';

-- =====================================================
-- 8. 收藏表 (favorite)
-- 优化点:
-- - 新增唯一索引防止重复收藏
-- - 新增收藏状态字段
-- - 优化索引设计
-- =====================================================
DROP TABLE IF EXISTS `favorite`;
CREATE TABLE `favorite` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '收藏ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `novel_id` BIGINT NOT NULL COMMENT '小说ID',
    `status` TINYINT DEFAULT 1 COMMENT '状态: 0-已取消 1-正常',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_novel` (`user_id`, `novel_id`),
    KEY `idx_novel_id` (`novel_id`),
    CONSTRAINT `fk_favorite_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_favorite_novel` FOREIGN KEY (`novel_id`) REFERENCES `novel` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='收藏表';

-- =====================================================
-- 9. 评分表 (rating)
-- 优化点:
-- - 新增唯一索引防止重复评分
-- - 优化评分字段范围
-- - 新增评分来源字段
-- =====================================================
DROP TABLE IF EXISTS `rating`;
CREATE TABLE `rating` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '评分ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `novel_id` BIGINT NOT NULL COMMENT '小说ID',
    `score` TINYINT NOT NULL COMMENT '评分(1-5分)',
    `source` VARCHAR(20) DEFAULT 'WEB' COMMENT '评分来源: WEB/APP/H5',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_novel` (`user_id`, `novel_id`),
    KEY `idx_novel_id` (`novel_id`),
    KEY `idx_score` (`score`),
    CONSTRAINT `fk_rating_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_rating_novel` FOREIGN KEY (`novel_id`) REFERENCES `novel` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='评分表';

-- =====================================================
-- 10. 阅读历史表 (reading_history)
-- 优化点:
-- - 新增唯一索引
-- - 新增阅读时长字段
-- - 新增设备信息字段
-- - 优化索引设计
-- =====================================================
DROP TABLE IF EXISTS `reading_history`;
CREATE TABLE `reading_history` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '历史ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `novel_id` BIGINT NOT NULL COMMENT '小说ID',
    `chapter_id` BIGINT NOT NULL COMMENT '章节ID',
    `chapter_order` INT NOT NULL COMMENT '章节序号',
    `progress` INT DEFAULT 0 COMMENT '阅读进度(百分比)',
    `read_duration` INT DEFAULT 0 COMMENT '阅读时长(秒)',
    `device_type` VARCHAR(20) DEFAULT NULL COMMENT '设备类型: WEB/APP/H5',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_novel` (`user_id`, `novel_id`),
    KEY `idx_novel_id` (`novel_id`),
    KEY `idx_update_time` (`update_time` DESC),
    CONSTRAINT `fk_history_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_history_novel` FOREIGN KEY (`novel_id`) REFERENCES `novel` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='阅读历史表';

-- =====================================================
-- 11. 订阅表 (subscription)
-- 优化点:
-- - 新增订阅状态字段
-- - 新增订阅时间字段
-- - 优化索引设计
-- =====================================================
DROP TABLE IF EXISTS `subscription`;
CREATE TABLE `subscription` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '订阅ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `novel_id` BIGINT NOT NULL COMMENT '小说ID',
    `status` TINYINT DEFAULT 1 COMMENT '状态: 0-已取消 1-正常',
    `subscribe_time` DATETIME DEFAULT NULL COMMENT '订阅时间',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_novel` (`user_id`, `novel_id`),
    KEY `idx_novel_id` (`novel_id`),
    CONSTRAINT `fk_subscription_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_subscription_novel` FOREIGN KEY (`novel_id`) REFERENCES `novel` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='订阅表';

-- =====================================================
-- 12. 月票表 (monthly_ticket)
-- 优化点:
-- - 规范字段命名
-- - 新增投票来源字段
-- - 新增IP地址字段
-- - 优化索引设计
-- =====================================================
DROP TABLE IF EXISTS `monthly_ticket`;
CREATE TABLE `monthly_ticket` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '月票ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `novel_id` BIGINT NOT NULL COMMENT '小说ID',
    `ticket_month` VARCHAR(7) NOT NULL COMMENT '月份(YYYY-MM)',
    `ticket_count` INT NOT NULL DEFAULT 1 COMMENT '票数',
    `source` VARCHAR(20) DEFAULT 'MANUAL' COMMENT '来源: MANUAL-手动 ACTIVITY-活动',
    `ip_address` VARCHAR(50) DEFAULT NULL COMMENT 'IP地址',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_novel_month` (`user_id`, `novel_id`, `ticket_month`),
    KEY `idx_novel_id` (`novel_id`),
    KEY `idx_ticket_month` (`ticket_month`),
    CONSTRAINT `fk_ticket_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_ticket_novel` FOREIGN KEY (`novel_id`) REFERENCES `novel` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='月票表';

-- =====================================================
-- 13. 用户月票余额表 (user_monthly_ticket)
-- 优化点:
-- - 规范字段命名
-- - 新增来源字段
-- - 新增过期时间字段
-- =====================================================
DROP TABLE IF EXISTS `user_monthly_ticket`;
CREATE TABLE `user_monthly_ticket` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `year_month` VARCHAR(7) NOT NULL COMMENT '月份(YYYY-MM)',
    `balance` INT NOT NULL DEFAULT 0 COMMENT '余额',
    `source` VARCHAR(20) DEFAULT 'SYSTEM' COMMENT '来源: SYSTEM-系统赠送 ACTIVITY-活动',
    `expire_time` DATETIME DEFAULT NULL COMMENT '过期时间',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_month` (`user_id`, `year_month`),
    KEY `idx_expire_time` (`expire_time`),
    CONSTRAINT `fk_user_ticket_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='用户月票余额表';

-- =====================================================
-- 14. 作者申请表 (author_apply)
-- 优化点:
-- - 新增审核状态字段
-- - 新增申请来源字段
-- - 优化索引设计
-- =====================================================
DROP TABLE IF EXISTS `author_apply`;
CREATE TABLE `author_apply` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '申请ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `pen_name` VARCHAR(50) NOT NULL COMMENT '申请笔名',
    `reason` TEXT COMMENT '申请理由',
    `status` TINYINT DEFAULT 0 COMMENT '状态: 0-待审核 1-已通过 2-已拒绝',
    `reject_reason` VARCHAR(200) DEFAULT NULL COMMENT '拒绝理由',
    `admin_id` BIGINT DEFAULT NULL COMMENT '审核管理员ID',
    `handle_time` DATETIME DEFAULT NULL COMMENT '处理时间',
    `source` VARCHAR(20) DEFAULT 'WEB' COMMENT '申请来源: WEB/APP',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_id` (`user_id`),
    KEY `idx_status` (`status`),
    KEY `idx_create_time` (`create_time` DESC),
    CONSTRAINT `fk_apply_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='作者申请表';

-- =====================================================
-- 15. 作者收入表 (author_income)
-- 优化点:
-- - 新增订单号字段
-- - 新增结算周期字段
-- - 新增收入明细字段
-- - 优化索引设计
-- =====================================================
DROP TABLE IF EXISTS `author_income`;
CREATE TABLE `author_income` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '收入ID',
    `author_id` BIGINT NOT NULL COMMENT '作者ID',
    `novel_id` BIGINT NOT NULL COMMENT '小说ID',
    `order_id` BIGINT DEFAULT NULL COMMENT '订单ID',
    `order_no` VARCHAR(32) DEFAULT NULL COMMENT '订单号',
    `amount` DECIMAL(10,2) NOT NULL COMMENT '收入金额',
    `type` VARCHAR(20) NOT NULL COMMENT '类型: SALE-销售 REWARD-打赏 MONTHLY_TICKET-月票',
    `settlement_period` VARCHAR(7) DEFAULT NULL COMMENT '结算周期(YYYY-MM)',
    `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态: 0-待结算 1-已结算 2-已提现',
    `remark` VARCHAR(200) DEFAULT NULL COMMENT '备注',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_author_id` (`author_id`),
    KEY `idx_novel_id` (`novel_id`),
    KEY `idx_order_id` (`order_id`),
    KEY `idx_status` (`status`),
    KEY `idx_type` (`type`),
    KEY `idx_settlement_period` (`settlement_period`),
    KEY `idx_create_time` (`create_time` DESC),
    CONSTRAINT `fk_income_author` FOREIGN KEY (`author_id`) REFERENCES `user` (`id`) ON DELETE SET NULL,
    CONSTRAINT `fk_income_novel` FOREIGN KEY (`novel_id`) REFERENCES `novel` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='作者收入表';

-- =====================================================
-- 16. 作者月度结算表 (author_monthly_settlement)
-- 优化点:
-- - 新增结算详情字段
-- - 新增审核状态字段
-- - 优化索引设计
-- =====================================================
DROP TABLE IF EXISTS `author_monthly_settlement`;
CREATE TABLE `author_monthly_settlement` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '结算ID',
    `author_id` BIGINT NOT NULL COMMENT '作者ID',
    `novel_id` BIGINT NOT NULL COMMENT '小说ID',
    `year_month` VARCHAR(7) NOT NULL COMMENT '结算月份(YYYY-MM)',
    `ticket_count` INT DEFAULT 0 COMMENT '月票数',
    `sale_amount` DECIMAL(10,2) DEFAULT 0.00 COMMENT '销售金额',
    `reward_amount` DECIMAL(10,2) DEFAULT 0.00 COMMENT '打赏金额',
    `settlement_amount` DECIMAL(10,2) NOT NULL COMMENT '结算金额',
    `status` TINYINT DEFAULT 0 COMMENT '状态: 0-待结算 1-已结算 2-已支付',
    `settle_time` DATETIME DEFAULT NULL COMMENT '结算时间',
    `pay_time` DATETIME DEFAULT NULL COMMENT '支付时间',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_author_novel_month` (`author_id`, `novel_id`, `year_month`),
    KEY `idx_novel_id` (`novel_id`),
    KEY `idx_year_month` (`year_month`),
    KEY `idx_status` (`status`),
    CONSTRAINT `fk_settlement_author` FOREIGN KEY (`author_id`) REFERENCES `user` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_settlement_novel` FOREIGN KEY (`novel_id`) REFERENCES `novel` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='作者月度结算表';

-- =====================================================
-- 17. 提现表 (withdrawal)
-- 优化点:
-- - 新增订单号字段
-- - 新增提现类型字段
-- - 新增到账时间字段
-- - 新增银行卡信息字段
-- =====================================================
DROP TABLE IF EXISTS `withdrawal`;
CREATE TABLE `withdrawal` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '提现ID',
    `order_no` VARCHAR(32) NOT NULL COMMENT '提现订单号',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `withdrawal_type` VARCHAR(20) DEFAULT 'BANK' COMMENT '提现类型: BANK-银行卡 ALIPAY-支付宝 WECHAT-微信',
    `amount` DECIMAL(10,2) NOT NULL COMMENT '提现金额',
    `bank_name` VARCHAR(50) DEFAULT NULL COMMENT '银行名称',
    `bank_account` VARCHAR(50) DEFAULT NULL COMMENT '银行账号',
    `real_name` VARCHAR(50) DEFAULT NULL COMMENT '真实姓名',
    `alipay_account` VARCHAR(50) DEFAULT NULL COMMENT '支付宝账号',
    `wechat_account` VARCHAR(50) DEFAULT NULL COMMENT '微信账号',
    `status` TINYINT DEFAULT 0 COMMENT '状态: 0-待审核 1-已通过 2-已拒绝 3-已支付',
    `reason` VARCHAR(200) DEFAULT NULL COMMENT '拒绝理由',
    `admin_id` BIGINT DEFAULT NULL COMMENT '审核管理员ID',
    `audit_time` DATETIME DEFAULT NULL COMMENT '审核时间',
    `pay_time` DATETIME DEFAULT NULL COMMENT '支付时间',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_order_no` (`order_no`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_status` (`status`),
    KEY `idx_create_time` (`create_time` DESC),
    CONSTRAINT `fk_withdrawal_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='提现表';

-- =====================================================
-- 18. 审核记录表 (review)
-- 优化点:
-- - 新增审核详情字段
-- - 新增审核前状态字段
-- - 新增审核后状态字段
-- =====================================================
DROP TABLE IF EXISTS `review`;
CREATE TABLE `review` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '审核ID',
    `target_type` VARCHAR(20) NOT NULL COMMENT '目标类型: NOVEL/CHAPTER/AUTHOR_APPLY',
    `target_id` BIGINT NOT NULL COMMENT '目标ID',
    `reviewer_id` BIGINT NOT NULL COMMENT '审核人ID',
    `before_status` TINYINT DEFAULT NULL COMMENT '审核前状态',
    `after_status` TINYINT NOT NULL COMMENT '审核后状态',
    `result` TINYINT NOT NULL COMMENT '审核结果: 1-通过 2-拒绝',
    `reason` TEXT COMMENT '审核意见',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_target` (`target_type`, `target_id`),
    KEY `idx_reviewer_id` (`reviewer_id`),
    KEY `idx_create_time` (`create_time` DESC),
    CONSTRAINT `fk_review_reviewer` FOREIGN KEY (`reviewer_id`) REFERENCES `user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='审核记录表';

-- =====================================================
-- 19. 新闻表 (news)
-- 优化点:
-- - 新增作者字段
-- - 新增来源字段
-- - 新增标签字段
-- - 优化索引设计
-- =====================================================
DROP TABLE IF EXISTS `news`;
CREATE TABLE `news` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '新闻ID',
    `title` VARCHAR(200) NOT NULL COMMENT '标题',
    `content` LONGTEXT COMMENT '内容',
    `summary` VARCHAR(500) DEFAULT NULL COMMENT '摘要',
    `cover_image` VARCHAR(255) DEFAULT NULL COMMENT '封面图片',
    `category` VARCHAR(50) DEFAULT NULL COMMENT '分类',
    `tags` VARCHAR(200) DEFAULT NULL COMMENT '标签(逗号分隔)',
    `author` VARCHAR(50) DEFAULT NULL COMMENT '作者',
    `source` VARCHAR(100) DEFAULT NULL COMMENT '来源',
    `publish_time` DATETIME DEFAULT NULL COMMENT '发布时间',
    `view_count` INT DEFAULT 0 COMMENT '浏览量',
    `status` TINYINT DEFAULT 1 COMMENT '状态: 0-下架 1-已发布 2-草稿',
    `is_carousel` TINYINT DEFAULT 0 COMMENT '是否轮播: 0-否 1-是',
    `carousel_order` INT DEFAULT 99 COMMENT '轮播排序(数字越小越靠前)',
    `redirect_url` VARCHAR(500) DEFAULT NULL COMMENT '跳转链接',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_status` (`status`),
    KEY `idx_publish_time` (`publish_time` DESC),
    KEY `idx_is_carousel` (`is_carousel`, `carousel_order`),
    KEY `idx_category` (`category`),
    KEY `idx_view_count` (`view_count` DESC)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='新闻表';

-- =====================================================
-- 20. 通知表 (notification)
-- 优化点:
-- - 新增通知类型枚举
-- - 新增推送状态字段
-- - 新增推送时间字段
-- - 优化索引设计
-- =====================================================
DROP TABLE IF EXISTS `notification`;
CREATE TABLE `notification` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '通知ID',
    `user_id` BIGINT DEFAULT NULL COMMENT '用户ID(为NULL表示全体通知)',
    `type` VARCHAR(20) NOT NULL COMMENT '类型: SYSTEM-系统 NOVEL-小说 CHAPTER-章节 ACTIVITY-活动',
    `title` VARCHAR(100) NOT NULL COMMENT '标题',
    `content` TEXT COMMENT '内容',
    `cover_image` VARCHAR(255) DEFAULT NULL COMMENT '封面图片',
    `priority` INT DEFAULT 0 COMMENT '优先级(数字越大越优先)',
    `status` TINYINT DEFAULT 1 COMMENT '状态: 0-禁用 1-启用',
    `is_read` TINYINT DEFAULT 0 COMMENT '是否已读: 0-未读 1-已读',
    `read_time` DATETIME DEFAULT NULL COMMENT '阅读时间',
    `push_status` TINYINT DEFAULT 0 COMMENT '推送状态: 0-未推送 1-已推送 2-推送失败',
    `push_time` DATETIME DEFAULT NULL COMMENT '推送时间',
    `retry_count` INT DEFAULT 0 COMMENT '重试次数',
    `last_error` VARCHAR(200) DEFAULT NULL COMMENT '最后错误信息',
    `target_type` VARCHAR(20) DEFAULT NULL COMMENT '目标类型',
    `target_value` VARCHAR(100) DEFAULT NULL COMMENT '目标值',
    `related_id` BIGINT DEFAULT NULL COMMENT '关联ID',
    `related_type` VARCHAR(20) DEFAULT NULL COMMENT '关联类型',
    `novel_id` BIGINT DEFAULT NULL COMMENT '小说ID',
    `chapter_id` BIGINT DEFAULT NULL COMMENT '章节ID',
    `jump_path` VARCHAR(200) DEFAULT NULL COMMENT '跳转路径',
    `ext_params` TEXT COMMENT '扩展参数(JSON)',
    `publish_time` DATETIME DEFAULT NULL COMMENT '发布时间',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_type` (`type`),
    KEY `idx_status` (`status`),
    KEY `idx_is_read` (`is_read`),
    KEY `idx_push_status` (`push_status`),
    KEY `idx_publish_time` (`publish_time` DESC),
    KEY `idx_create_time` (`create_time` DESC)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='通知表';

-- =====================================================
-- 21. 反馈表 (feedback)
-- 优化点:
-- - 新增反馈类型枚举
-- - 新增处理状态字段
-- - 新增图片字段(JSON数组)
-- - 新增设备信息字段
-- =====================================================
DROP TABLE IF EXISTS `feedback`;
CREATE TABLE `feedback` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '反馈ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `user_nickname` VARCHAR(50) DEFAULT NULL COMMENT '用户昵称',
    `type` VARCHAR(20) NOT NULL COMMENT '类型: BUG-错误报告 SUGGEST-建议 OTHER-其他',
    `target_id` BIGINT DEFAULT NULL COMMENT '目标ID',
    `target_title` VARCHAR(100) DEFAULT NULL COMMENT '目标标题',
    `priority` INT DEFAULT 0 COMMENT '优先级: 0-低 1-中 2-高',
    `content` TEXT NOT NULL COMMENT '反馈内容',
    `images` TEXT COMMENT '图片URL列表(JSON数组)',
    `device_info` VARCHAR(200) DEFAULT NULL COMMENT '设备信息',
    `status` TINYINT DEFAULT 0 COMMENT '状态: 0-待处理 1-处理中 2-已解决 3-已关闭',
    `handler_id` BIGINT DEFAULT NULL COMMENT '处理人ID',
    `handler_name` VARCHAR(50) DEFAULT NULL COMMENT '处理人姓名',
    `handle_result` TEXT COMMENT '处理结果',
    `handle_time` DATETIME DEFAULT NULL COMMENT '处理时间',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标记: 0-正常 1-已删除',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_type` (`type`),
    KEY `idx_status` (`status`),
    KEY `idx_priority` (`priority`),
    KEY `idx_create_time` (`create_time` DESC),
    CONSTRAINT `fk_feedback_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='反馈表';

-- =====================================================
-- 22. 反馈日志表 (feedback_log)
-- 优化点:
-- - 新增操作详情字段
-- - 优化索引设计
-- =====================================================
DROP TABLE IF EXISTS `feedback_log`;
CREATE TABLE `feedback_log` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '日志ID',
    `feedback_id` BIGINT NOT NULL COMMENT '反馈ID',
    `operator_id` BIGINT NOT NULL COMMENT '操作人ID',
    `operator_name` VARCHAR(50) DEFAULT NULL COMMENT '操作人姓名',
    `operator_role` VARCHAR(20) DEFAULT NULL COMMENT '操作人角色',
    `action` VARCHAR(50) NOT NULL COMMENT '操作: CREATE/UPDATE/REPLY/CLOSE',
    `before_status` TINYINT DEFAULT NULL COMMENT '操作前状态',
    `after_status` TINYINT DEFAULT NULL COMMENT '操作后状态',
    `content` TEXT COMMENT '操作内容',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_feedback_id` (`feedback_id`),
    KEY `idx_operator_id` (`operator_id`),
    KEY `idx_create_time` (`create_time` DESC),
    CONSTRAINT `fk_log_feedback` FOREIGN KEY (`feedback_id`) REFERENCES `feedback` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_log_operator` FOREIGN KEY (`operator_id`) REFERENCES `user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='反馈日志表';

-- =====================================================
-- 23. AI配置表 (ai_config)
-- 优化点:
-- - 新增配置名称字段
-- - 新增配置参数字段
-- - 新增限流配置字段
-- =====================================================
DROP TABLE IF EXISTS `ai_config`;
CREATE TABLE `ai_config` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '配置ID',
    `config_name` VARCHAR(50) DEFAULT NULL COMMENT '配置名称',
    `provider` VARCHAR(50) NOT NULL COMMENT 'AI提供商',
    `api_key` VARCHAR(500) NOT NULL COMMENT 'API密钥',
    `api_url` VARCHAR(500) DEFAULT NULL COMMENT 'API地址',
    `model` VARCHAR(100) DEFAULT NULL COMMENT '模型名称',
    `max_tokens` INT DEFAULT 2000 COMMENT '最大token数',
    `temperature` DECIMAL(2,1) DEFAULT 0.7 COMMENT '温度参数',
    `rate_limit` INT DEFAULT 60 COMMENT '限流(次/分钟)',
    `is_default` TINYINT DEFAULT 0 COMMENT '是否默认: 0-否 1-是',
    `status` TINYINT DEFAULT 1 COMMENT '状态: 0-禁用 1-启用',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_provider` (`provider`),
    KEY `idx_is_default` (`is_default`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='AI配置表';

-- =====================================================
-- 24. AI知识库分类表 (ai_knowledge_category)
-- 优化点:
-- - 新增分类图标字段
-- - 新增分类描述字段
-- - 优化树形结构设计
-- =====================================================
DROP TABLE IF EXISTS `ai_knowledge_category`;
CREATE TABLE `ai_knowledge_category` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '分类ID',
    `name` VARCHAR(50) NOT NULL COMMENT '分类名称',
    `parent_id` BIGINT DEFAULT 0 COMMENT '父分类ID(0表示顶级)',
    `icon` VARCHAR(100) DEFAULT NULL COMMENT '分类图标',
    `description` VARCHAR(200) DEFAULT NULL COMMENT '分类描述',
    `sort_order` INT DEFAULT 0 COMMENT '排序(数字越小越靠前)',
    `status` TINYINT DEFAULT 1 COMMENT '状态: 0-禁用 1-启用',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_parent_id` (`parent_id`),
    KEY `idx_status` (`status`),
    KEY `idx_sort_order` (`sort_order`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='AI知识库分类表';

-- =====================================================
-- 25. AI知识库表 (ai_knowledge)
-- 优化点:
-- - 新增关键词索引
-- - 新增匹配规则字段
-- - 新增有效期字段
-- =====================================================
DROP TABLE IF EXISTS `ai_knowledge`;
CREATE TABLE `ai_knowledge` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '知识ID',
    `category_id` BIGINT DEFAULT NULL COMMENT '分类ID',
    `question` VARCHAR(500) NOT NULL COMMENT '问题',
    `question_keywords` VARCHAR(200) DEFAULT NULL COMMENT '问题关键词',
    `answer` TEXT NOT NULL COMMENT '答案',
    `similar_questions` TEXT COMMENT '相似问题(JSON数组)',
    `match_rule` VARCHAR(20) DEFAULT 'EXACT' COMMENT '匹配规则: EXACT-精确 FUZZY-模糊 KEYWORD-关键词',
    `priority` INT DEFAULT 0 COMMENT '优先级(数字越大越优先)',
    `hit_count` INT DEFAULT 0 COMMENT '命中次数',
    `status` TINYINT DEFAULT 1 COMMENT '状态: 0-禁用 1-启用',
    `expire_time` DATETIME DEFAULT NULL COMMENT '过期时间',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_category_id` (`category_id`),
    KEY `idx_status` (`status`),
    KEY `idx_priority` (`priority` DESC),
    KEY `idx_hit_count` (`hit_count` DESC),
    FULLTEXT KEY `ft_question` (`question`, `question_keywords`) WITH PARSER ngram,
    CONSTRAINT `fk_knowledge_category` FOREIGN KEY (`category_id`) REFERENCES `ai_knowledge_category` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='AI知识库表';

-- =====================================================
-- 26. AI代理表 (ai_agent)
-- 优化点:
-- - 新增代理类型字段
-- - 新增技能标签字段
-- - 新增服务时间字段
-- =====================================================
DROP TABLE IF EXISTS `ai_agent`;
CREATE TABLE `ai_agent` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '代理ID',
    `user_id` BIGINT DEFAULT NULL COMMENT '关联用户ID',
    `agent_name` VARCHAR(50) NOT NULL COMMENT '代理名称',
    `avatar` VARCHAR(255) DEFAULT NULL COMMENT '头像',
    `agent_type` VARCHAR(20) DEFAULT 'HUMAN' COMMENT '类型: HUMAN-人工 AI-AI助手',
    `skills` VARCHAR(200) DEFAULT NULL COMMENT '技能标签(逗号分隔)',
    `status` TINYINT DEFAULT 1 COMMENT '状态: 0-离线 1-在线 2-忙碌',
    `max_conversations` INT DEFAULT 10 COMMENT '最大会话数',
    `current_conversations` INT DEFAULT 0 COMMENT '当前会话数',
    `total_served` INT DEFAULT 0 COMMENT '总服务数',
    `avg_rating` DECIMAL(2,1) DEFAULT 0.0 COMMENT '平均评分',
    `service_start_time` TIME DEFAULT NULL COMMENT '服务开始时间',
    `service_end_time` TIME DEFAULT NULL COMMENT '服务结束时间',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_status` (`status`),
    KEY `idx_agent_type` (`agent_type`),
    CONSTRAINT `fk_agent_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='AI代理表';

-- =====================================================
-- 27. AI会话表 (ai_conversation)
-- 优化点:
-- - 新增会话状态字段
-- - 新增满意度评分字段
-- - 新增会话时长字段
-- =====================================================
DROP TABLE IF EXISTS `ai_conversation`;
CREATE TABLE `ai_conversation` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '会话ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `session_id` VARCHAR(64) NOT NULL COMMENT '会话标识',
    `agent_id` BIGINT DEFAULT NULL COMMENT '代理ID',
    `intent_type` VARCHAR(50) DEFAULT NULL COMMENT '意图类型',
    `source` VARCHAR(20) DEFAULT 'WEB' COMMENT '来源: WEB/APP/H5',
    `status` TINYINT DEFAULT 1 COMMENT '状态: 0-已结束 1-进行中 2-已转接',
    `satisfaction_rating` TINYINT DEFAULT NULL COMMENT '满意度评分(1-5)',
    `start_time` DATETIME NOT NULL COMMENT '开始时间',
    `end_time` DATETIME DEFAULT NULL COMMENT '结束时间',
    `duration` INT DEFAULT 0 COMMENT '会话时长(秒)',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_session_id` (`session_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_agent_id` (`agent_id`),
    KEY `idx_status` (`status`),
    KEY `idx_start_time` (`start_time` DESC),
    CONSTRAINT `fk_conversation_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_conversation_agent` FOREIGN KEY (`agent_id`) REFERENCES `ai_agent` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='AI会话表';

-- =====================================================
-- 28. AI消息表 (ai_message)
-- 优化点:
-- - 新增消息类型字段
-- - 新增消息状态字段
-- - 新增响应时间字段
-- =====================================================
DROP TABLE IF EXISTS `ai_message`;
CREATE TABLE `ai_message` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '消息ID',
    `conversation_id` BIGINT NOT NULL COMMENT '会话ID',
    `sender_type` VARCHAR(20) NOT NULL COMMENT '发送者类型: USER-用户 AGENT-代理 SYSTEM-系统',
    `message_type` VARCHAR(20) DEFAULT 'TEXT' COMMENT '消息类型: TEXT-文本 IMAGE-图片 CARD-卡片',
    `content` TEXT NOT NULL COMMENT '消息内容',
    `encrypted` TINYINT DEFAULT 0 COMMENT '是否加密: 0-否 1-是',
    `metadata` TEXT COMMENT '元数据(JSON)',
    `status` TINYINT DEFAULT 1 COMMENT '状态: 0-发送中 1-已发送 2-已读',
    `response_time` INT DEFAULT 0 COMMENT '响应时间(毫秒)',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_conversation_id` (`conversation_id`),
    KEY `idx_sender_type` (`sender_type`),
    KEY `idx_create_time` (`create_time`),
    CONSTRAINT `fk_message_conversation` FOREIGN KEY (`conversation_id`) REFERENCES `ai_conversation` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='AI消息表';

-- =====================================================
-- 29. AI快捷回复表 (ai_quick_reply)
-- 优化点:
-- - 新增启用状态字段
-- - 新增使用次数字段
-- =====================================================
DROP TABLE IF EXISTS `ai_quick_reply`;
CREATE TABLE `ai_quick_reply` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '快捷回复ID',
    `keyword` VARCHAR(50) NOT NULL COMMENT '关键词',
    `content` VARCHAR(500) NOT NULL COMMENT '回复内容',
    `category` VARCHAR(50) DEFAULT NULL COMMENT '分类',
    `sort_order` INT DEFAULT 0 COMMENT '排序',
    `use_count` INT DEFAULT 0 COMMENT '使用次数',
    `status` TINYINT DEFAULT 1 COMMENT '状态: 0-禁用 1-启用',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_keyword` (`keyword`),
    KEY `idx_category` (`category`),
    KEY `idx_status` (`status`),
    KEY `idx_sort_order` (`sort_order`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='AI快捷回复表';

-- =====================================================
-- 30. AI转接日志表 (ai_transfer_log)
-- 优化点:
-- - 新增转接状态字段
-- - 新增转接原因详情字段
-- =====================================================
DROP TABLE IF EXISTS `ai_transfer_log`;
CREATE TABLE `ai_transfer_log` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '转接日志ID',
    `conversation_id` BIGINT NOT NULL COMMENT '会话ID',
    `from_source` VARCHAR(20) NOT NULL COMMENT '来源: AI/HUMAN',
    `to_source` VARCHAR(20) NOT NULL COMMENT '目标: AI/HUMAN',
    `from_agent_id` BIGINT DEFAULT NULL COMMENT '原代理ID',
    `to_agent_id` BIGINT DEFAULT NULL COMMENT '目标代理ID',
    `transfer_reason` VARCHAR(200) DEFAULT NULL COMMENT '转接原因',
    `transfer_status` TINYINT DEFAULT 1 COMMENT '状态: 0-失败 1-成功',
    `transfer_time` DATETIME NOT NULL COMMENT '转接时间',
    PRIMARY KEY (`id`),
    KEY `idx_conversation_id` (`conversation_id`),
    KEY `idx_transfer_time` (`transfer_time` DESC),
    CONSTRAINT `fk_transfer_conversation` FOREIGN KEY (`conversation_id`) REFERENCES `ai_conversation` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='AI转接日志表';

-- =====================================================
-- 31. 月票发放记录表 (monthly_ticket_grant)
-- 优化点:
-- - 新增发放类型字段
-- - 新增发放原因字段
-- =====================================================
DROP TABLE IF EXISTS `monthly_ticket_grant`;
CREATE TABLE `monthly_ticket_grant` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '发放ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `year_month` VARCHAR(7) NOT NULL COMMENT '月份(YYYY-MM)',
    `ticket_count` INT NOT NULL COMMENT '发放数量',
    `grant_type` VARCHAR(20) DEFAULT 'MONTHLY' COMMENT '类型: MONTHLY-月度 ACTIVITY-活动',
    `grant_reason` VARCHAR(200) DEFAULT NULL COMMENT '发放原因',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_year_month` (`year_month`),
    CONSTRAINT `fk_grant_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='月票发放记录表';

SET FOREIGN_KEY_CHECKS = 1;
