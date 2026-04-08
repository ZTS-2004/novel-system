-- ============================================================
-- comment表最终调整脚本（无外键版本）
-- ============================================================

USE novel_system;

-- 1. 修改字符集为utf8mb4_general_ci（保持一致性）
ALTER TABLE `comment`
    CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;

-- 2. 添加缺失字段
ALTER TABLE `comment`
    ADD COLUMN `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除' AFTER `update_time`;

-- 注意：外键约束需要数据清理后再添加

SELECT 'comment表基本调整完成（外键待添加）' AS status;
