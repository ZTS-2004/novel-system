USE novel_system;
UPDATE user SET password='$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi' WHERE username='reader01';
SELECT id, username, LEFT(password, 20) as pwd_prefix FROM user WHERE username='reader01';
