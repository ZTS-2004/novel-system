-- 用户反馈模块数据库表结构
-- 反馈表：存储用户提交的反馈信息

CREATE TABLE IF NOT EXISTS `feedback` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '反馈ID',
    `user_id` BIGINT NOT NULL COMMENT '提交用户ID',
    `user_nickname` VARCHAR(50) DEFAULT NULL COMMENT '提交用户昵称',
    `type` VARCHAR(20) NOT NULL COMMENT '反馈类型：NOVEL-小说，CHAPTER-章节，COMMENT-评论，ORDER-订单',
    `target_id` BIGINT NOT NULL COMMENT '反馈对象ID（小说ID/章节ID/评论ID/订单ID）',
    `target_title` VARCHAR(200) DEFAULT NULL COMMENT '反馈对象标题（小说名/章节名/评论内容摘要/订单号）',
    `priority` INT DEFAULT 2 COMMENT '优先级：1-紧急，2-普通，3-低',
    `content` TEXT NOT NULL COMMENT '反馈内容描述',
    `images` TEXT COMMENT '反馈截图图片URL，逗号分隔多张',
    `status` INT DEFAULT 0 COMMENT '处理状态：0-待处理，1-处理中，2-已处理，3-已驳回',
    `handler_id` BIGINT DEFAULT NULL COMMENT '处理人ID',
    `handler_name` VARCHAR(50) DEFAULT NULL COMMENT '处理人名称',
    `handle_result` TEXT COMMENT '处理结果',
    `handle_time` DATETIME DEFAULT NULL COMMENT '处理时间',
    `created_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除标记',
    PRIMARY KEY (`id`),
    INDEX `idx_user_id` (`user_id`),
    INDEX `idx_type` (`type`),
    INDEX `idx_status` (`status`),
    INDEX `idx_priority` (`priority`),
    INDEX `idx_target` (`type`, `target_id`),
    INDEX `idx_created_time` (`created_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户反馈表';

-- 反馈操作日志表：记录所有反馈操作日志，支持追溯管理
CREATE TABLE IF NOT EXISTS `feedback_log` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '日志ID',
    `feedback_id` BIGINT NOT NULL COMMENT '反馈ID',
    `operator_id` BIGINT DEFAULT NULL COMMENT '操作人ID',
    `operator_name` VARCHAR(50) DEFAULT NULL COMMENT '操作人名称',
    `operator_role` VARCHAR(20) DEFAULT NULL COMMENT '操作人角色',
    `action` VARCHAR(30) NOT NULL COMMENT '操作类型：CREATE-创建，UPDATE-更新状态，HANDLE-处理，DELETE-删除',
    `before_status` INT DEFAULT NULL COMMENT '操作前状态',
    `after_status` INT DEFAULT NULL COMMENT '操作后状态',
    `content` TEXT COMMENT '操作详情描述',
    `created_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
    PRIMARY KEY (`id`),
    INDEX `idx_feedback_id` (`feedback_id`),
    INDEX `idx_operator_id` (`operator_id`),
    INDEX `idx_created_time` (`created_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='反馈操作日志表';
