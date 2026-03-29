USE novel_system;

-- 清理乱码数据
DELETE FROM author_apply WHERE (reason LIKE '%?%' OR reason IS NULL OR TRIM(reason) = '');
DELETE FROM comment WHERE (content LIKE '%?%' OR LENGTH(TRIM(content)) = 0 OR TRIM(content) = '你好' OR TRIM(content) = '测试');
UPDATE novel SET intro = '这是一部精彩的小说，讲述了一个扣人心弦的故事。情节跌宕起伏，人物形象鲜明，值得一读。' WHERE (intro LIKE '%?%' OR TRIM(intro) = '');

-- 规范用户名
UPDATE user SET username = 'reader_01' WHERE id = 2 AND username = 'reader01';
UPDATE user SET username = 'reader_02' WHERE id = 3 AND username = 'reader02';
UPDATE user SET username = 'reader_03' WHERE id = 4 AND username = 'reader03';
UPDATE user SET username = 'reader_04' WHERE id = 5 AND username = 'reader04';

-- 规范作者名
UPDATE novel SET author_name = '作者_01' WHERE author_id = 3;
UPDATE novel SET author_name = '作者_02' WHERE author_id = 4;
UPDATE novel SET author_name = '作者_03' WHERE author_id = 5;
UPDATE novel SET author_name = '作者_04' WHERE author_id = 6;
