USE novel_system;

INSERT INTO user (id, username, password, role, balance, status, create_time, update_time) VALUES
(101, 'user_zhang_san', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'USER', 500.00, 1, NOW(), NOW()),
(102, 'user_li_si', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'USER', 800.00, 1, NOW(), NOW()),
(103, 'user_wang_wu', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'USER', 1200.00, 1, NOW(), NOW()),
(104, 'user_zhao_liu', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'USER', 600.00, 1, NOW(), NOW()),
(105, 'user_sun_qi', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'USER', 900.00, 1, NOW(), NOW()),
(106, 'user_zhou_ba', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'USER', 1500.00, 1, NOW(), NOW()),
(107, 'user_wu_jiu', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'USER', 700.00, 1, NOW(), NOW()),
(108, 'user_zheng_shi', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'USER', 1100.00, 1, NOW(), NOW()),
(109, 'user_qian_shi', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'USER', 850.00, 1, NOW(), NOW()),
(110, 'user_feng_shi', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'USER', 950.00, 1, NOW(), NOW())
ON DUPLICATE KEY UPDATE username=VALUES(username);
