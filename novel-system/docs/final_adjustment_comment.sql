-- ============================================================
-- comment表最终调整脚本
-- ============================================================

USE novel_system;

-- 1. 修改字符集为utf8mb4_general_ci（保持一致性）
ALTER TABLE `comment`
    CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;

-- 2. 添加缺失字段
ALTER TABLE `comment`
    ADD COLUMN `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除' AFTER `update_time`;

-- 3. 添加外键约束
ALTER TABLE `comment`
    ADD CONSTRAINT `fk_comment_novel` FOREIGN KEY (`novel_id`) REFERENCES `novel` (`id`),
    ADD CONSTRAINT `fk_comment_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`);

SELECT 'comment表调整完成' AS status;
