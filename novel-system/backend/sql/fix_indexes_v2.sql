-- 索引优化修复：添加小说列表排序索引，删除purchase表冗余索引
-- 修复问题6：小说列表按read_count排序时使用filesort，添加复合索引
-- 修复问题7：purchase表存在冗余索引，删除重复索引

-- 1. 添加小说列表按阅读量排序的复合索引（修复问题6）
-- 用于优化：WHERE status = ? ORDER BY read_count DESC LIMIT ?
ALTER TABLE novel ADD INDEX idx_status_read_count (status, read_count DESC);

-- 2. 删除purchase表冗余索引（修复问题7）
-- uk_user_novel_chapter 和 idx_user_novel_chapter 索引列完全相同，删除冗余的普通索引
ALTER TABLE purchase DROP INDEX idx_user_novel_chapter;

-- 3. 删除purchase表其他冗余索引
-- uk_user_chapter 和 idx_user_novel_chapter 有重叠，优化索引结构
-- idx_novel_id 和 idx_user_novel 也有部分重叠，但idx_novel_id用于单字段查询，保留