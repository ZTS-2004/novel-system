USE novel_system;

ALTER TABLE user ADD COLUMN pen_name VARCHAR(50) NULL COMMENT 'Author pen name' AFTER email;

ALTER TABLE author_apply ADD COLUMN pen_name VARCHAR(50) NOT NULL COMMENT 'Apply pen name' AFTER reason;

SELECT 'User table structure:' AS 'Table';
DESC user;
SELECT 'Author_apply table structure:' AS 'Table';
DESC author_apply;
