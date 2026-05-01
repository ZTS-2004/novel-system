-- 墨韵阅读平台 - 测试数据生成脚本（修复版）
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