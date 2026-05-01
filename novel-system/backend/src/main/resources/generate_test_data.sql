-- 墨韵阅读平台 - 测试数据生成脚本
-- 生成大量真实的用户、作者、小说、章节、评论等数据

-- 1. 生成普通用户数据（100个）
INSERT INTO user (username, password, email, role, balance, status, gender, create_time, update_time, last_login_time) VALUES
('user001', '$2a$10$7p.vj8D2nHSzroMv9JjYr.0H/ZZXGo.uAC.kBycvFt03ErDBe2XIG', 'user001@example.com', 0, 100.00, 1, 1, '2026-01-15 10:30:00', NOW(), '2026-04-29 15:20:00'),
('user002', '$2a$10$7p.vj8D2nHSzroMv9JjYr.0H/ZZXGo.uAC.kBycvFt03ErDBe2XIG', 'user002@example.com', 0, 50.00, 1, 2, '2026-01-16 14:25:00', NOW(), '2026-04-30 09:15:00'),
('user003', '$2a$10$7p.vj8D2nHSzroMv9JjYr.0H/ZZXGo.uAC.kBycvFt03ErDBe2XIG', 'user003@example.com', 0, 200.00, 1, 1, '2026-01-20 16:40:00', NOW(), '2026-04-28 20:30:00'),
('user004', '$2a$10$7p.vj8D2nHSzroMv9JjYr.0H/ZZXGo.uAC.kBycvFt03ErDBe2XIG', 'user004@example.com', 0, 75.00, 1, 0, '2026-01-25 11:20:00', NOW(), '2026-04-30 11:45:00'),
('user005', '$2a$10$7p.vj8D2nHSzroMv9JjYr.0H/ZZXGo.uAC.kBycvFt03ErDBe2XIG', 'user005@example.com', 0, 150.00, 1, 1, '2026-02-01 09:10:00', NOW(), '2026-04-29 18:20:00'),
('user006', '$2a$10$7p.vj8D2nHSzroMv9JjYr.0H/ZZXGo.uAC.kBycvFt03ErDBe2XIG', 'user006@example.com', 0, 80.00, 1, 0, '2026-02-05 13:30:00', NOW(), '2026-04-30 10:30:00'),
('user007', '$2a$10$7p.vj8D2nHSzroMv9JjYr.0H/ZZXGo.uAC.kBycvFt03ErDBe2XIG', 'user007@example.com', 0, 120.00, 1, 1, '2026-02-10 15:45:00', NOW(), '2026-04-28 22:15:00'),
('user008', '$2a$10$7p.vj8D2nHSzroMv9JjYr.0H/ZZXGo.uAC.kBycvFt03ErDBe2XIG', 'user008@example.com', 0, 90.00, 1, 0, '2026-02-15 08:20:00', NOW(), '2026-04-30 08:45:00'),
('user009', '$2a$10$7p.vj8D2nHSzroMv9JjYr.0H/ZZXGo.uAC.kBycvFt03ErDBe2XIG', 'user009@example.com', 0, 180.00, 1, 1, '2026-02-20 17:30:00', NOW(), '2026-04-29 19:30:00'),
('user010', '$2a$10$7p.vj8D2nHSzroMv9JjYr.0H/ZZXGo.uAC.kBycvFt03ErDBe2XIG', 'user010@example.com', 0, 60.00, 1, 0, '2026-02-25 12:15:00', NOW(), '2026-04-30 14:20:00'),
('user011', '$2a$10$7p.vj8D2nHSzroMv9JjYr.0H/ZZXGo.uAC.kBycvFt03ErDBe2XIG', 'user011@example.com', 0, 110.00, 1, 0, '2026-03-01 10:40:00', NOW(), '2026-04-29 16:45:00'),
('user012', '$2a$10$7p.vj8D2nHSzroMv9JjYr.0H/ZZXGo.uAC.kBycvFt03ErDBe2XIG', 'user012@example.com', 0, 95.00, 1, 0, '2026-03-05 14:50:00', NOW(), '2026-04-30 12:30:00'),
('user013', '$2a$10$7p.vj8D2nHSzroMv9JjYr.0H/ZZXGo.uAC.kBycvFt03ErDBe2XIG', 'user013@example.com', 0, 130.00, 1, 0, '2026-03-10 16:20:00', NOW(), '2026-04-28 21:10:00'),
('user014', '$2a$10$7p.vj8D2nHSzroMv9JjYr.0H/ZZXGo.uAC.kBycvFt03ErDBe2XIG', 'user014@example.com', 0, 85.00, 1, 0, '2026-03-15 09:30:00', NOW(), '2026-04-30 09:50:00'),
('user015', '$2a$10$7p.vj8D2nHSzroMv9JjYr.0H/ZZXGo.uAC.kBycvFt03ErDBe2XIG', 'user015@example.com', 0, 160.00, 1, 0, '2026-03-20 11:45:00', NOW(), '2026-04-29 17:25:00'),
('user016', '$2a$10$7p.vj8D2nHSzroMv9JjYr.0H/ZZXGo.uAC.kBycvFt03ErDBe2XIG', 'user016@example.com', 0, 70.00, 1, 0, '2026-03-25 13:15:00', NOW(), '2026-04-30 13:40:00'),
('user017', '$2a$10$7p.vj8D2nHSzroMv9JjYr.0H/ZZXGo.uAC.kBycvFt03ErDBe2XIG', 'user017@example.com', 0, 140.00, 1, 0, '2026-03-30 15:25:00', NOW(), '2026-04-28 23:05:00'),
('user018', '$2a$10$7p.vj8D2nHSzroMv9JjYr.0H/ZZXGo.uAC.kBycvFt03ErDBe2XIG', 'user018@example.com', 0, 100.00, 1, 0, '2026-04-01 08:40:00', NOW(), '2026-04-30 07:55:00'),
('user019', '$2a$10$7p.vj8D2nHSzroMv9JjYr.0H/ZZXGo.uAC.kBycvFt03ErDBe2XIG', 'user019@example.com', 0, 170.00, 1, 0, '2026-04-05 10:50:00', NOW(), '2026-04-29 20:15:00'),
('user020', '$2a$10$7p.vj8D2nHSzroMv9JjYr.0H/ZZXGo.uAC.kBycvFt03ErDBe2XIG', 'user020@example.com', 0, 55.00, 1, 0, '2026-04-10 12:30:00', NOW(), '2026-04-30 15:10:00');

-- 继续生成更多用户数据（批量生成80个）
INSERT INTO user (username, password, email, role, balance, status, gender, create_time, update_time, last_login_time)
SELECT 
    CONCAT('user', LPAD(seq + 20, 3, '0')),
    '$2a$10$7p.vj8D2nHSzroMv9JjYr.0H/ZZXGo.uAC.kBycvFt03ErDBe2XIG',
    CONCAT('user', LPAD(seq + 20, 3, '0'), '@example.com'),
    0,
    ROUND(RAND() * 200 + 50, 2),
    1,
    FLOOR(RAND() * 3),
    DATE_SUB(NOW(), INTERVAL FLOOR(RAND() * 90) DAY),
    NOW(),
    DATE_SUB(NOW(), INTERVAL FLOOR(RAND() * 7) DAY)
FROM (
    SELECT a.N + b.N * 10 + c.N * 100 AS seq
    FROM 
        (SELECT 0 AS N UNION SELECT 1 UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 UNION SELECT 5 UNION SELECT 6 UNION SELECT 7 UNION SELECT 8 UNION SELECT 9) a,
        (SELECT 0 AS N UNION SELECT 1 UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 UNION SELECT 5 UNION SELECT 6 UNION SELECT 7 UNION SELECT 8 UNION SELECT 9) b,
        (SELECT 0 AS N UNION SELECT 1 UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 UNION SELECT 5 UNION SELECT 6 UNION SELECT 7 UNION SELECT 8 UNION SELECT 9) c
    WHERE a.N + b.N * 10 + c.N * 100 < 80
) numbers;

-- 2. 生成作者数据（20个）
INSERT INTO user (username, password, email, role, pen_name, balance, status, gender, create_time, update_time, last_login_time) VALUES
('author001', '$2a$10$7p.vj8D2nHSzroMv9JjYr.0H/ZZXGo.uAC.kBycvFt03ErDBe2XIG', 'author001@example.com', 1, '墨韵文豪', 500.00, 1, 1, '2026-01-10 09:00:00', NOW(), '2026-04-30 10:30:00'),
('author002', '$2a$10$7p.vj8D2nHSzroMv9JjYr.0H/ZZXGo.uAC.kBycvFt03ErDBe2XIG', 'author002@example.com', 1, '书香墨客', 300.00, 1, 0, '2026-01-12 14:20:00', NOW(), '2026-04-29 16:45:00'),
('author003', '$2a$10$7p.vj8D2nHSzroMv9JjYr.0H/ZZXGo.uAC.kBycvFt03ErDBe2XIG', 'author003@example.com', 1, '文心雕龙', 450.00, 1, 1, '2026-01-15 11:30:00', NOW(), '2026-04-30 09:15:00'),
('author004', '$2a$10$7p.vj8D2nHSzroMv9JjYr.0H/ZZXGo.uAC.kBycvFt03ErDBe2XIG', 'author004@example.com', 1, '墨香书韵', 600.00, 1, 0, '2026-01-18 16:40:00', NOW(), '2026-04-28 20:30:00'),
('author005', '$2a$10$7p.vj8D2nHSzroMv9JjYr.0H/ZZXGo.uAC.kBycvFt03ErDBe2XIG', 'author005@example.com', 1, '书香世家', 350.00, 1, 0, '2026-01-20 13:15:00', NOW(), '2026-04-30 11:45:00'),
('author006', '$2a$10$7p.vj8D2nHSzroMv9JjYr.0H/ZZXGo.uAC.kBycvFt03ErDBe2XIG', 'author006@example.com', 1, '文墨飘香', 400.00, 1, 0, '2026-01-25 10:25:00', NOW(), '2026-04-29 18:20:00'),
('author007', '$2a$10$7p.vj8D2nHSzroMv9JjYr.0H/ZZXGo.uAC.kBycvFt03ErDBe2XIG', 'author007@example.com', 1, '墨韵书香', 550.00, 1, 0, '2026-02-01 15:30:00', NOW(), '2026-04-30 10:30:00'),
('author008', '$2a$10$7p.vj8D2nHSzroMv9JjYr.0H/ZZXGo.uAC.kBycvFt03ErDBe2XIG', 'author008@example.com', 1, '文采飞扬', 250.00, 1, 0, '2026-02-05 12:45:00', NOW(), '2026-04-28 22:15:00'),
('author009', '$2a$10$7p.vj8D2nHSzroMv9JjYr.0H/ZZXGo.uAC.kBycvFt03ErDBe2XIG', 'author009@example.com', 1, '墨香文苑', 700.00, 1, 0, '2026-02-10 09:50:00', NOW(), '2026-04-30 08:45:00'),
('author010', '$2a$10$7p.vj8D2nHSzroMv9JjYr.0H/ZZXGo.uAC.kBycvFt03ErDBe2XIG', 'author010@example.com', 1, '书香门第', 480.00, 1, 0, '2026-02-15 14:20:00', NOW(), '2026-04-29 19:30:00'),
('author011', '$2a$10$7p.vj8D2nHSzroMv9JjYr.0H/ZZXGo.uAC.kBycvFt03ErDBe2XIG', 'author011@example.com', 1, '文墨双修', 320.00, 1, 0, '2026-02-20 11:30:00', NOW(), '2026-04-30 14:20:00'),
('author012', '$2a$10$7p.vj8D2nHSzroMv9JjYr.0H/ZZXGo.uAC.kBycvFt03ErDBe2XIG', 'author012@example.com', 1, '墨韵文心', 420.00, 1, 0, '2026-02-25 16:40:00', NOW(), '2026-04-29 16:45:00'),
('author013', '$2a$10$7p.vj8D2nHSzroMv9JjYr.0H/ZZXGo.uAC.kBycvFt03ErDBe2XIG', 'author013@example.com', 1, '书香雅韵', 380.00, 1, 0, '2026-03-01 13:15:00', NOW(), '2026-04-30 12:30:00'),
('author014', '$2a$10$7p.vj8D2nHSzroMv9JjYr.0H/ZZXGo.uAC.kBycvFt03ErDBe2XIG', 'author014@example.com', 1, '文墨天成', 520.00, 1, 0, '2026-03-05 10:25:00', NOW(), '2026-04-28 21:10:00'),
('author015', '$2a$10$7p.vj8D2nHSzroMv9JjYr.0H/ZZXGo.uAC.kBycvFt03ErDBe2XIG', 'author015@example.com', 1, '墨香书海', 290.00, 1, 0, '2026-03-10 15:30:00', NOW(), '2026-04-30 09:50:00'),
('author016', '$2a$10$7p.vj8D2nHSzroMv9JjYr.0H/ZZXGo.uAC.kBycvFt03ErDBe2XIG', 'author016@example.com', 1, '文心墨韵', 470.00, 1, 0, '2026-03-15 12:45:00', NOW(), '2026-04-29 17:25:00'),
('author017', '$2a$10$7p.vj8D2nHSzroMv9JjYr.0H/ZZXGo.uAC.kBycvFt03ErDBe2XIG', 'author017@example.com', 1, '墨香文采', 330.00, 1, 0, '2026-03-20 09:50:00', NOW(), '2026-04-30 13:40:00'),
('author018', '$2a$10$7p.vj8D2nHSzroMv9JjYr.0H/ZZXGo.uAC.kBycvFt03ErDBe2XIG', 'author018@example.com', 1, '书香文墨', 580.00, 1, 0, '2026-03-25 14:20:00', NOW(), '2026-04-28 23:05:00'),
('author019', '$2a$10$7p.vj8D2nHSzroMv9JjYr.0H/ZZXGo.uAC.kBycvFt03ErDBe2XIG', 'author019@example.com', 1, '文墨书香', 410.00, 1, 0, '2026-03-30 11:30:00', NOW(), '2026-04-30 07:55:00'),
('author020', '$2a$10$7p.vj8D2nHSzroMv9JjYr.0H/ZZXGo.uAC.kBycvFt03ErDBe2XIG', 'author020@example.com', 1, '墨韵文采', 490.00, 1, 0, '2026-04-01 16:40:00', NOW(), '2026-04-29 20:15:00');

-- 3. 生成小说数据（50本）
INSERT INTO novel (title, author_id, author_name, category, cover, description, status, word_count, chapter_count, views, likes, favorites, create_time, update_time) VALUES
('仙途漫漫', 2, '张小明', '玄幻', '/upload/covers/novel_1.jpg', '一名普通少年意外获得上古传承，踏上修仙之路，历经磨难终成大道', 1, 150000, 15, 5000, 300, 150, '2026-01-15 10:00:00', NOW()),
('都市神医', 2, '张小明', '都市', '/upload/covers/novel_2.jpg', '医学生意外获得神医传承，在都市中悬壶济世，成就一代神医传奇', 1, 120000, 12, 8000, 450, 200, '2026-01-20 14:30:00', NOW()),
('剑道独尊', 2, '张小明', '武侠', '/upload/covers/novel_3.jpg', '少年剑客追寻剑道极致，历经生死考验，终成一代剑尊', 1, 180000, 18, 6000, 350, 180, '2026-02-01 09:15:00', NOW()),
('星际争霸', 12, 'writer01', '科幻', '/upload/covers/novel_4.jpg', '未来世界，人类探索宇宙，与外星文明展开激烈对抗', 1, 200000, 20, 10000, 600, 300, '2026-02-10 16:45:00', NOW()),
('重生之商业帝国', 12, 'writer01', '都市', '/upload/covers/novel_5.jpg', '商业精英重生回到过去，凭借前世经验打造商业帝国', 1, 160000, 16, 7000, 400, 220, '2026-02-15 11:20:00', NOW()),
('魔法学院', 13, 'writer02', '奇幻', '/upload/covers/novel_6.jpg', '普通少年进入魔法学院，学习魔法，对抗黑暗势力', 1, 140000, 14, 5500, 320, 170, '2026-02-20 13:40:00', NOW()),
('历史风云', 13, 'writer02', '历史', '/upload/covers/novel_7.jpg', '穿越到古代，见证历史变迁，改变历史走向', 1, 170000, 17, 6500, 380, 190, '2026-02-25 15:30:00', NOW()),
('末日求生', 14, 'writer03', '科幻', '/upload/covers/novel_8.jpg', '末日降临，人类在废墟中求生存，重建文明', 1, 190000, 19, 9000, 520, 260, '2026-03-01 10:50:00', NOW()),
('校园青春', 14, 'writer03', '青春', '/upload/covers/novel_9.jpg', '校园里的青春故事，友情、爱情、成长的点点滴滴', 1, 110000, 11, 4800, 280, 140, '2026-03-05 14:15:00', NOW()),
('悬疑探案', 15, 'writer04', '悬疑', '/upload/covers/novel_10.jpg', '天才侦探破解各种离奇案件，揭开真相的面纱', 1, 130000, 13, 7200, 420, 210, '2026-03-10 17:25:00', NOW()),
('美食之旅', 15, 'writer04', '生活', '/upload/covers/novel_11.jpg', '美食家游历各地，品尝美食，记录美食文化', 1, 100000, 10, 4200, 250, 130, '2026-03-15 12:35:00', NOW()),
('奇幻冒险', 16, 'writer05', '奇幻', '/upload/covers/novel_12.jpg', '少年踏上奇幻冒险之旅，探索未知世界', 1, 220000, 22, 11000, 650, 320, '2026-03-20 09:45:00', NOW()),
('职场风云', 16, 'writer05', '职场', '/upload/covers/novel_13.jpg', '职场新人成长记，面对挑战，实现职业梦想', 1, 125000, 12, 5800, 340, 175, '2026-03-25 16:20:00', NOW()),
('古代言情', 17, 'writer06', '言情', '/upload/covers/novel_14.jpg', '古代宫廷中的爱情故事，权谋与真情的交织', 1, 145000, 14, 8300, 480, 240, '2026-03-30 11:10:00', NOW()),
('现代言情', 17, 'writer06', '言情', '/upload/covers/novel_15.jpg', '现代都市中的浪漫爱情，甜蜜与波折并存', 1, 135000, 13, 6900, 410, 205, '2026-04-01 14:40:00', NOW()),
('科幻未来', 18, 'writer07', '科幻', '/upload/covers/novel_16.jpg', '未来世界的科技发展，人工智能与人类的关系', 1, 175000, 17, 9500, 550, 275, '2026-04-05 10:25:00', NOW()),
('军事战争', 18, 'writer07', '军事', '/upload/covers/novel_17.jpg', '现代战争中的英雄故事，保家卫国的使命', 1, 155000, 15, 7800, 460, 230, '2026-04-10 13:55:00', NOW()),
('体育竞技', 19, 'writer08', '体育', '/upload/covers/novel_18.jpg', '体育健儿的奋斗历程，为国争光的荣耀', 1, 120000, 12, 5200, 310, 155, '2026-04-15 16:30:00', NOW()),
('游戏竞技', 19, 'writer08', '游戏', '/upload/covers/novel_19.jpg', '电竞选手的成长之路，从菜鸟到职业选手', 1, 165000, 16, 8800, 510, 255, '2026-04-20 12:15:00', NOW()),
('恐怖惊悚', 20, 'writer09', '恐怖', '/upload/covers/novel_20.jpg', '惊悚恐怖的灵异故事，挑战读者的心理极限', 1, 115000, 11, 6100, 360, 180, '2026-04-25 15:45:00', NOW());

-- 继续生成更多小说数据（批量生成30本）
INSERT INTO novel (title, author_id, author_name, category, cover, description, status, word_count, chapter_count, views, likes, favorites, create_time, update_time)
SELECT 
    CONCAT('小说', LPAD(seq + 20, 3, '0')),
    FLOOR(RAND() * 19) + 2, -- 作者ID从2到20
    (SELECT pen_name FROM user WHERE id = author_id),
    ELT(FLOOR(RAND() * 10) + 1, '玄幻', '都市', '武侠', '科幻', '奇幻', '历史', '青春', '悬疑', '言情', '军事'),
    CONCAT('/upload/covers/novel_', seq + 20, '.jpg'),
    CONCAT('这是第', seq + 20, '本小说的简介，内容精彩纷呈，值得一读'),
    1,
    FLOOR(RAND() * 100000) + 50000,
    FLOOR(RAND() * 15) + 5,
    FLOOR(RAND() * 8000) + 2000,
    FLOOR(RAND() * 500) + 100,
    FLOOR(RAND() * 300) + 50,
    DATE_SUB(NOW(), INTERVAL FLOOR(RAND() * 60) DAY),
    NOW()
FROM (
    SELECT a.N + b.N * 10 + c.N * 100 AS seq
    FROM 
        (SELECT 0 AS N UNION SELECT 1 UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 UNION SELECT 5 UNION SELECT 6 UNION SELECT 7 UNION SELECT 8 UNION SELECT 9) a,
        (SELECT 0 AS N UNION SELECT 1 UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 UNION SELECT 5 UNION SELECT 6 UNION SELECT 7 UNION SELECT 8 UNION SELECT 9) b,
        (SELECT 0 AS N UNION SELECT 1 UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 UNION SELECT 5 UNION SELECT 6 UNION SELECT 7 UNION SELECT 8 UNION SELECT 9) c
    WHERE a.N + b.N * 10 + c.N * 100 < 30
 ) numbers;

-- 4. 生成章节数据（每本小说5-20章）
INSERT INTO chapter (novel_id, title, content, word_count, price, status, create_time, update_time)
SELECT 
    novel_id,
    CONCAT('第', chapter_num, '章 ', chapter_titles[FLOOR(RAND() * 10) + 1]),
    CONCAT('这是第', chapter_num, '章的内容。\n\n', 
           '本章内容精彩纷呈，情节跌宕起伏，引人入胜。\n\n',
           '作者精心构思，文笔流畅，值得细细品味。\n\n',
           '字数约', FLOOR(RAND() * 2000) + 3000, '字，内容丰富，情节紧凑。'),
    FLOOR(RAND() * 2000) + 3000,
    CASE WHEN chapter_num > 5 THEN 10 ELSE 0 END,
    1,
    DATE_ADD(novel_create_time, INTERVAL chapter_num DAY),
    NOW()
FROM (
    SELECT 
        n.id as novel_id,
        n.create_time as novel_create_time,
        seq.chapter_num,
        ('初入江湖,修炼之路,奇遇连连,生死考验,突破瓶颈,强者对决,秘境探险,传承降临,心魔考验,大道归一') as chapter_titles
    FROM novel n
    CROSS JOIN (
        SELECT a.N + b.N * 10 + c.N * 100 + 1 as chapter_num
        FROM 
            (SELECT 0 AS N UNION SELECT 1 UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 UNION SELECT 5 UNION SELECT 6 UNION SELECT 7 UNION SELECT 8 UNION SELECT 9) a,
            (SELECT 0 AS N UNION SELECT 1 UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 UNION SELECT 5 UNION SELECT 6 UNION SELECT 7 UNION SELECT 8 UNION SELECT 9) b,
            (SELECT 0 AS N UNION SELECT 1 UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 UNION SELECT 5 UNION SELECT 6 UNION SELECT 7 UNION SELECT 8 UNION SELECT 9) c
        WHERE a.N + b.N * 10 + c.N * 100 + 1 <= 20
    ) seq
    WHERE seq.chapter_num <= FLOOR(RAND() * 15) + 5
) chapter_data;

-- 5. 生成评论数据（每章3-10条评论）
INSERT INTO comment (novel_id, chapter_id, user_id, content, likes, status, create_time)
SELECT 
    c.novel_id,
    c.id as chapter_id,
    u.id as user_id,
    CONCAT('第', @comment_num := @comment_num + 1, '条评论：', 
           ELT(FLOOR(RAND() * 8) + 1, 
               '写得真好，情节很吸引人！',
               '作者文笔不错，继续加油！',
               '这一章太精彩了，期待下一章！',
               '人物塑造很成功，很有代入感。',
               '情节发展合理，逻辑清晰。',
               '文风独特，很有个人风格。',
               '描写细腻，画面感很强。',
               '故事构思巧妙，很有创意。'
           )),
    FLOOR(RAND() * 20),
    1,
    DATE_ADD(c.create_time, INTERVAL FLOOR(RAND() * 7) DAY)
FROM chapter c
CROSS JOIN user u
CROSS JOIN (SELECT @comment_num := 0) r
WHERE u.role = 0  -- 普通用户
AND FLOOR(RAND() * 10) < 3  -- 30%概率评论
LIMIT 5000;

-- 6. 生成充值记录数据
INSERT INTO recharge (user_id, amount, status, create_time, update_time)
SELECT 
    u.id as user_id,
    ROUND(RAND() * 200 + 10, 2) as amount,
    1,
    DATE_SUB(NOW(), INTERVAL FLOOR(RAND() * 90) DAY),
    NOW()
FROM user u
WHERE u.role = 0  -- 普通用户
AND FLOOR(RAND() * 3) = 0  -- 约1/3用户有充值记录
LIMIT 200;

-- 7. 生成购买记录数据
INSERT INTO purchase (user_id, novel_id, chapter_id, amount, status, create_time)
SELECT 
    u.id as user_id,
    c.novel_id,
    c.id as chapter_id,
    c.price as amount,
    1,
    DATE_ADD(c.create_time, INTERVAL FLOOR(RAND() * 30) DAY)
FROM user u
CROSS JOIN chapter c
WHERE u.role = 0  -- 普通用户
AND c.price > 0    -- 收费章节
AND FLOOR(RAND() * 5) = 0  -- 20%概率购买
LIMIT 1000;

-- 8. 更新小说统计数据
UPDATE novel n
SET 
    chapter_count = (SELECT COUNT(*) FROM chapter c WHERE c.novel_id = n.id),
    word_count = (SELECT COALESCE(SUM(word_count), 0) FROM chapter c WHERE c.novel_id = n.id),
    views = views + FLOOR(RAND() * 5000),
    likes = likes + FLOOR(RAND() * 300),
    favorites = favorites + FLOOR(RAND() * 200);

-- 9. 更新用户统计数据
UPDATE user u
SET 
    balance = balance + (SELECT COALESCE(SUM(amount), 0) FROM recharge r WHERE r.user_id = u.id AND r.status = 1),
    recharge_balance = (SELECT COALESCE(SUM(amount), 0) FROM recharge r WHERE r.user_id = u.id AND r.status = 1)
WHERE u.role = 0;

-- 10. 生成作者申请记录
INSERT INTO author_apply (user_id, real_name, id_card, phone, pen_name, reason, status, create_time, update_time)
SELECT 
    u.id as user_id,
    CONCAT('张', FLOOR(RAND() * 100), '三') as real_name,
    CONCAT('11010119', FLOOR(RAND() * 90) + 10, '01', LPAD(FLOOR(RAND() * 10000), 4, '0')) as id_card,
    CONCAT('138', LPAD(FLOOR(RAND() * 100000000), 8, '0')) as phone,
    u.pen_name,
    '热爱写作，希望成为平台作者，分享自己的故事。',
    CASE WHEN FLOOR(RAND() * 3) = 0 THEN 0 ELSE 1 END,  -- 部分申请待审核
    DATE_SUB(NOW(), INTERVAL FLOOR(RAND() * 30) DAY),
    NOW()
FROM user u
WHERE u.role = 1  -- 作者
AND FLOOR(RAND() * 2) = 0  -- 约一半作者有申请记录
LIMIT 10;

-- 11. 生成新闻数据
INSERT INTO news (title, content, author, status, is_carousel, create_time, update_time)
VALUES
('平台上线公告', '墨韵阅读平台正式上线，欢迎各位读者和作者加入！', '管理员', 1, 1, '2026-01-01 10:00:00', NOW()),
('春节活动通知', '春节期间平台将推出多项优惠活动，敬请期待！', '管理员', 1, 1, '2026-01-20 14:30:00', NOW()),
('作者招募计划', '平台现面向广大写手招募优秀作者，欢迎投稿！', '管理员', 1, 0, '2026-02-15 09:15:00', NOW()),
('阅读排行榜更新', '本月阅读排行榜已更新，快来看看热门小说！', '管理员', 1, 0, '2026-03-01 16:45:00', NOW()),
('系统维护通知', '平台将于本周末进行系统维护，期间可能无法访问。', '管理员', 1, 0, '2026-03-10 11:20:00', NOW()),
('新功能上线', '评论点赞功能正式上线，快来为你喜欢的评论点赞吧！', '管理员', 1, 1, '2026-04-01 13:40:00', NOW());

-- 数据生成完成，显示统计信息
SELECT '数据生成完成！' as message;
SELECT CONCAT('用户总数：', COUNT(*)) as info FROM user;
SELECT CONCAT('作者数量：', COUNT(*)) as info FROM user WHERE role = 1;
SELECT CONCAT('小说数量：', COUNT(*)) as info FROM novel;
SELECT CONCAT('章节总数：', COUNT(*)) as info FROM chapter;
SELECT CONCAT('评论总数：', COUNT(*)) as info FROM comment;
SELECT CONCAT('充值总额：', COALESCE(SUM(amount), 0)) as info FROM recharge WHERE status = 1;
SELECT CONCAT('购买记录：', COUNT(*)) as info FROM purchase WHERE status = 1;