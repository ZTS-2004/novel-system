-- 性能优化：添加复合索引解决 filesort 问题
-- 优化小说列表查询：WHERE status = ? AND category = ? ORDER BY create_time DESC

-- 1. 小说表复合索引（核心优化）
ALTER TABLE novel DROP INDEX idx_status_category_create_time;
ALTER TABLE novel ADD INDEX idx_status_category_create_time (status, category, create_time DESC);

-- 2. 章节表查询优化索引
ALTER TABLE chapter DROP INDEX idx_novel_status_order;
ALTER TABLE chapter ADD INDEX idx_novel_status_order (novel_id, status, chapter_order);

-- 3. 购买记录查询优化索引
ALTER TABLE purchase DROP INDEX idx_user_novel_chapter;
ALTER TABLE purchase ADD INDEX idx_user_novel_chapter (user_id, novel_id, chapter_id);

-- 4. 评论表查询优化索引
ALTER TABLE comment DROP INDEX idx_novel_status_create;
ALTER TABLE comment ADD INDEX idx_novel_status_create (novel_id, status, create_time);

-- 5. 收益表查询优化索引
ALTER TABLE author_income DROP INDEX idx_author_status_settle;
ALTER TABLE author_income ADD INDEX idx_author_status_settle (author_id, status, settle_status, create_time);

-- 6. 充值表查询优化索引
ALTER TABLE recharge DROP INDEX idx_user_status_create;
ALTER TABLE recharge ADD INDEX idx_user_status_create (user_id, status, create_time);

-- 7. 提现表查询优化索引
ALTER TABLE withdrawal DROP INDEX idx_user_status_create;
ALTER TABLE withdrawal ADD INDEX idx_user_status_create (user_id, status, create_time);

-- 8. 用户表角色索引
ALTER TABLE user DROP INDEX idx_role_status;
ALTER TABLE user ADD INDEX idx_role_status (role, status);
