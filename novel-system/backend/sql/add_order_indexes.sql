-- 订单管理模块索引优化脚本
-- 为 purchase 和 recharge 表添加查询索引，提升管理后台列表查询性能

-- purchase 表索引
-- 用户ID + 状态组合索引（按用户筛选订单）
ALTER TABLE purchase ADD INDEX idx_user_status (user_id, status);
-- 小说ID + 状态组合索引（按小说筛选订单）
ALTER TABLE purchase ADD INDEX idx_novel_status (novel_id, status);
-- 创建时间索引（按时间范围查询）
ALTER TABLE purchase ADD INDEX idx_create_time (create_time);
-- 状态索引（按状态筛选）
ALTER TABLE purchase ADD INDEX idx_status (status);

-- recharge 表索引
-- 用户ID + 状态组合索引（按用户筛选充值记录）
ALTER TABLE recharge ADD INDEX idx_user_status (user_id, status);
-- 创建时间索引（按时间范围查询）
ALTER TABLE recharge ADD INDEX idx_create_time (create_time);
-- 状态索引（按状态筛选）
ALTER TABLE recharge ADD INDEX idx_status (status);
