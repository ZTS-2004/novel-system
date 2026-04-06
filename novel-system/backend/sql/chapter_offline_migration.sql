-- 章节下架功能 - 数据库结构变更脚本
-- 执行时间: 2026-04-06
-- 说明: 为 chapter 表添加下架相关字段

ALTER TABLE `chapter`
ADD COLUMN `offline_reason` VARCHAR(500) DEFAULT NULL COMMENT '下架原因' AFTER `review_reason`,
ADD COLUMN `offline_operator_id` BIGINT DEFAULT NULL COMMENT '下架操作人ID' AFTER `offline_reason`,
ADD COLUMN `offline_time` DATETIME DEFAULT NULL COMMENT '下架时间' AFTER `offline_operator_id`;

-- chapter_status: 0-待审核 1-已通过 2-已拒绝 3-已下架