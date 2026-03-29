USE novel_system;

-- 去掉小说名后面的数字
UPDATE novel 
SET title = TRIM(TRAILING ' ' FROM SUBSTRING_INDEX(title, ' ', 1))
WHERE title REGEXP '[0-9]+$';

-- 验证更新结果
SELECT id, title FROM novel WHERE id <= 20;
