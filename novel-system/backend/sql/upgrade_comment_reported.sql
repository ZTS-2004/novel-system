-- 为评论表添加举报字段
-- 用途：标记评论是否被用户举报，需要管理员审核
ALTER TABLE comment ADD COLUMN reported INT NOT NULL DEFAULT 0 COMMENT '是否被举报：0-否，1-是';

-- 添加索引优化举报评论查询
ALTER TABLE comment ADD INDEX idx_reported (reported);
