-- 墨韵阅读平台 - 最小化测试数据生成脚本
-- 只添加少量数据，避免语法错误

-- 1. 生成少量普通用户数据（5个）
INSERT INTO user (username, password, email, role, balance, status, gender, create_time, update_time, last_login_time) VALUES
('testreader001', '$2a$10$7p.vj8D2nHSzroMv9JjYr.0H/ZZXGo.uAC.kBycvFt03ErDBe2XIG', 'testreader001@example.com', 0, 100.00, 1, 1, '2026-01-15 10:30:00', NOW(), '2026-04-29 15:20:00'),
('testreader002', '$2a$10$7p.vj8D2nHSzroMv9JjYr.0H/ZZXGo.uAC.kBycvFt03ErDBe2XIG', 'testreader002@example.com', 0, 50.00, 1, 0, '2026-01-16 14:25:00', NOW(), '2026-04-30 09:15:00'),
('testreader003', '$2a$10$7p.vj8D2nHSzroMv9JjYr.0H/ZZXGo.uAC.kBycvFt03ErDBe2XIG', 'testreader003@example.com', 0, 200.00, 1, 1, '2026-01-20 16:40:00', NOW(), '2026-04-28 20:30:00'),
('testreader004', '$2a$10$7p.vj8D2nHSzroMv9JjYr.0H/ZZXGo.uAC.kBycvFt03ErDBe2XIG', 'testreader004@example.com', 0, 75.00, 1, 0, '2026-01-25 11:20:00', NOW(), '2026-04-30 11:45:00'),
('testreader005', '$2a$10$7p.vj8D2nHSzroMv9JjYr.0H/ZZXGo.uAC.kBycvFt03ErDBe2XIG', 'testreader005@example.com', 0, 150.00, 1, 1, '2026-02-01 09:10:00', NOW(), '2026-04-29 18:20:00');

-- 2. 生成少量作者数据（3个）
INSERT INTO user (username, password, email, role, pen_name, balance, status, gender, create_time, update_time, last_login_time) VALUES
('testwriter001', '$2a$10$7p.vj8D2nHSzroMv9JjYr.0H/ZZXGo.uAC.kBycvFt03ErDBe2XIG', 'testwriter001@example.com', 1, '墨韵文豪', 500.00, 1, 1, '2026-01-10 09:00:00', NOW(), '2026-04-30 10:30:00'),
('testwriter002', '$2a$10$7p.vj8D2nHSzroMv9JjYr.0H/ZZXGo.uAC.kBycvFt03ErDBe2XIG', 'testwriter002@example.com', 1, '书香墨客', 300.00, 1, 0, '2026-01-12 14:20:00', NOW(), '2026-04-29 16:45:00'),
('testwriter003', '$2a$10$7p.vj8D2nHSzroMv9JjYr.0H/ZZXGo.uAC.kBycvFt03ErDBe2XIG', 'testwriter003@example.com', 1, '文心雕龙', 450.00, 1, 1, '2026-01-15 11:30:00', NOW(), '2026-04-30 09:15:00');

-- 3. 生成少量小说数据（5本）
INSERT INTO novel (title, author_id, author_name, category, cover, description, status, word_count, chapter_count, views, likes, favorites, create_time, update_time) VALUES
('仙途漫漫', 2, '张小明', '玄幻', '/upload/covers/novel_1.jpg', '一名普通少年意外获得上古传承，踏上修仙之路', 1, 150000, 15, 5000, 300, 150, '2026-01-15 10:00:00', NOW()),
('都市神医', 2, '张小明', '都市', '/upload/covers/novel_2.jpg', '医学生意外获得神医传承，在都市中悬壶济世', 1, 120000, 12, 8000, 450, 200, '2026-01-20 14:30:00', NOW()),
('剑道独尊', 2, '张小明', '武侠', '/upload/covers/novel_3.jpg', '少年剑客追寻剑道极致，历经生死考验', 1, 180000, 18, 6000, 350, 180, '2026-02-01 09:15:00', NOW()),
('星际争霸', 12, 'writer01', '科幻', '/upload/covers/novel_4.jpg', '未来世界，人类探索宇宙，与外星文明展开激烈对抗', 1, 200000, 20, 10000, 600, 300, '2026-02-10 16:45:00', NOW()),
('重生之商业帝国', 12, 'writer01', '都市', '/upload/covers/novel_5.jpg', '商业精英重生回到过去，凭借前世经验打造商业帝国', 1, 160000, 16, 7000, 400, 220, '2026-02-15 11:20:00', NOW());

-- 4. 生成少量章节数据
INSERT INTO chapter (novel_id, title, content, word_count, price, status, create_time, update_time) VALUES
(1, '第1章 初入江湖', '这是第1章的内容。本章内容精彩纷呈，情节跌宕起伏，引人入胜。', 3000, 0, 1, '2026-01-15 10:00:00', NOW()),
(1, '第2章 修炼之路', '这是第2章的内容。本章内容精彩纷呈，情节跌宕起伏，引人入胜。', 3500, 0, 1, '2026-01-16 10:00:00', NOW()),
(1, '第3章 奇遇连连', '这是第3章的内容。本章内容精彩纷呈，情节跌宕起伏，引人入胜。', 3200, 0, 1, '2026-01-17 10:00:00', NOW()),
(2, '第1章 神医传承', '这是第1章的内容。本章内容精彩纷呈，情节跌宕起伏，引人入胜。', 3000, 0, 1, '2026-01-20 14:30:00', NOW()),
(2, '第2章 都市行医', '这是第2章的内容。本章内容精彩纷呈，情节跌宕起伏，引人入胜。', 3500, 0, 1, '2026-01-21 14:30:00', NOW());

-- 5. 生成少量评论数据
INSERT INTO comment (novel_id, chapter_id, user_id, content, likes, status, create_time) VALUES
(1, 1, 3, '写得真好，情节很吸引人！', 5, 1, '2026-01-16 11:00:00'),
(1, 1, 4, '作者文笔不错，继续加油！', 3, 1, '2026-01-16 14:30:00'),
(1, 2, 5, '这一章太精彩了，期待下一章！', 8, 1, '2026-01-17 10:20:00'),
(2, 1, 6, '神医题材很新颖，期待后续！', 4, 1, '2026-01-21 16:30:00'),
(2, 2, 7, '都市背景很真实，代入感强。', 3, 1, '2026-01-22 10:15:00');

-- 6. 生成少量充值记录数据
INSERT INTO recharge (user_id, amount, status, create_time, update_time) VALUES
(3, 100.00, 1, '2026-01-20 10:30:00', NOW()),
(4, 50.00, 1, '2026-01-22 14:20:00', NOW()),
(5, 200.00, 1, '2026-01-25 16:45:00', NOW());

-- 7. 生成少量购买记录数据
INSERT INTO purchase (user_id, novel_id, chapter_id, amount, status, create_time) VALUES
(3, 1, 1, 10.00, 1, '2026-01-20 11:00:00'),
(4, 2, 1, 10.00, 1, '2026-01-23 15:20:00'),
(5, 1, 2, 10.00, 1, '2026-01-26 10:45:00');

-- 数据生成完成，显示统计信息
SELECT '数据生成完成！' as message;
SELECT CONCAT('用户总数：', COUNT(*)) as info FROM user;
SELECT CONCAT('作者数量：', COUNT(*)) as info FROM user WHERE role = 1;
SELECT CONCAT('小说数量：', COUNT(*)) as info FROM novel;
SELECT CONCAT('章节总数：', COUNT(*)) as info FROM chapter;
SELECT CONCAT('评论总数：', COUNT(*)) as info FROM comment;
SELECT CONCAT('充值总额：', COALESCE(SUM(amount), 0)) as info FROM recharge WHERE status = 1;
SELECT CONCAT('购买记录：', COUNT(*)) as info FROM purchase WHERE status = 1;