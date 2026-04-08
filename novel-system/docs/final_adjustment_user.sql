-- ============================================================
-- user表最终调整脚本（仅包含必要修改）
-- ============================================================

USE novel_system;

-- 1. 迁移role数据（从字符串转换为数字）
UPDATE `user` SET `role` = CASE
    WHEN UPPER(TRIM(`role`)) = 'USER' THEN '0'
    WHEN UPPER(TRIM(`role`)) = 'AUTHOR' THEN '1'
    WHEN UPPER(TRIM(`role`)) = 'ADMIN' THEN '2'
    ELSE '0'
END WHERE `role` REGEXP '[^0-9]';

-- 2. 修改role字段类型
ALTER TABLE `user`
    MODIFY COLUMN `role` TINYINT NOT NULL DEFAULT 0 COMMENT '角色：0-普通用户(USER) 1-作者(AUTHOR) 2-管理员(ADMIN)';

-- 3. 修改balance字段精度
ALTER TABLE `user`
    MODIFY COLUMN `balance` DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '总余额',
    MODIFY COLUMN `recharge_balance` DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '充值余额',
    MODIFY COLUMN `gift_balance` DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '赠送余额';

-- 4. 修改avatar字段长度
ALTER TABLE `user`
    MODIFY COLUMN `avatar` VARCHAR(500) DEFAULT NULL COMMENT '头像URL';

-- 5. 添加缺失的索引（如果不存在）
ALTER TABLE `user`
    ADD INDEX `idx_phone` (`phone`);

SELECT 'user表调整完成' AS status;
