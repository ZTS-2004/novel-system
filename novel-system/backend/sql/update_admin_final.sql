UPDATE user SET password = '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi' WHERE username = '管理员001';
SELECT username, SUBSTRING(password, 1, 15) as pwd_start FROM user WHERE username = '管理员001';
