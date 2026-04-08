-- ============================================================
-- 第五步：comment表调整
-- ============================================================

USE novel_system;

-- 5.1 修改字符集为utf8mb4_general_ci（保持与其他表一致）
ALTER TABLE `comment`
    CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;

-- 5.2 添加缺失字段
ALTER TABLE `comment`
    ADD COLUMN IF NOT EXISTS `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除' AFTER `update_time`;

-- 5.3 添加外键约束（如果不存在）
ALTER TABLE `comment`
    ADD CONSTRAINT IF NOT EXISTS `fk_comment_novel` FOREIGN KEY (`novel_id`) REFERENCES `novel` (`id`),
    ADD CONSTRAINT IF NOT EXISTS `fk_comment_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`);
