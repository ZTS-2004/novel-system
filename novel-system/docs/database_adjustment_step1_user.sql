-- ============================================================
-- 墨韵书阁数据库结构调整脚本（分步执行版）
-- 根据数据库设计说明书进行全面调整
-- 执行日期：2026-04-08
-- ============================================================

USE novel_system;

-- ============================================================
-- 第一步：user表调整 - 先迁移数据再改结构
-- ============================================================

-- 1.1 添加缺失字段（不包含需要特殊处理的字段）
ALTER TABLE `user`
    ADD COLUMN IF NOT EXISTS `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号' AFTER `password`,
    ADD COLUMN IF NOT EXISTS `signature` VARCHAR(200) DEFAULT NULL COMMENT '个性签名' AFTER `pen_name`,
    ADD COLUMN IF NOT EXISTS `last_login_time` DATETIME DEFAULT NULL COMMENT '最后登录时间' AFTER `signature`,
    ADD COLUMN IF NOT EXISTS `last_login_ip` VARCHAR(50) DEFAULT NULL COMMENT '最后登录IP' AFTER `last_login_time`,
    ADD COLUMN IF NOT EXISTS `login_count` INT NOT NULL DEFAULT 0 COMMENT '登录次数' AFTER `last_login_ip`;

-- 1.2 迁移role数据（从字符串转换为数字）- 在修改字段类型之前
UPDATE `user` SET `role` = CASE
    WHEN UPPER(TRIM(`role`)) = 'USER' THEN '0'
    WHEN UPPER(TRIM(`role`)) = 'AUTHOR' THEN '1'
    WHEN UPPER(TRIM(`role`)) = 'ADMIN' THEN '2'
    ELSE '0'
END WHERE `role` REGEXP '[^0-9]';

-- 1.3 修改role字段类型（从VARCHAR改为TINYINT）
ALTER TABLE `user`
    MODIFY COLUMN `role` TINYINT NOT NULL DEFAULT 0 COMMENT '角色：0-普通用户(USER) 1-作者(AUTHOR) 2-管理员(ADMIN)';

-- 1.4 修改balance字段精度
ALTER TABLE `user`
    MODIFY COLUMN `balance` DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '总余额',
    MODIFY COLUMN `recharge_balance` DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '充值余额',
    MODIFY COLUMN `gift_balance` DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '赠送余额';

-- 1.5 修改avatar字段长度
ALTER TABLE `user`
    MODIFY COLUMN `avatar` VARCHAR(500) DEFAULT NULL COMMENT '头像URL';

-- 1.6 添加deleted字段和索引
ALTER TABLE `user`
    ADD COLUMN IF NOT EXISTS `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-正常 1-已删除' AFTER `update_time`,
    ADD INDEX IF NOT EXISTS `idx_phone` (`phone`);

-- 1.7 初始化login_count
UPDATE `user` SET `login_count` = 1 WHERE `last_login_time` IS NOT NULL AND `login_count` = 0;
