USE novel_system;
DELETE FROM comment WHERE LENGTH(TRIM(content)) = 0 OR TRIM(content) = '你好' OR TRIM(content) = '测试';
