USE novel_system;

INSERT INTO comment (novel_id, user_id, username, content, likes, status, create_time, update_time) VALUES
(1, 101, 'user_zhang_san', 'Excellent novel! The protagonist growth from genius to waste and back to peak is amazing. Highly recommended!', 156, 1, NOW(), NOW()),
(1, 102, 'user_li_si', 'The three year promise chapter made me cry. The romance between Xiao Yan and Yun Yun is so tragic.', 89, 1, NOW(), NOW()),
(2, 103, 'user_wang_wu', 'This is the most realistic cultivation novel. Han Li relies on his caution and hard work, not cheat abilities.', 178, 1, NOW(), NOW()),
(6, 104, 'user_zhao_liu', 'Most shocking sci-fi ever! From Operation Guzheng to the Droplet attack, every concept is mind-blowing.', 312, 1, NOW(), NOW()),
(10, 105, 'user_sun_qi', 'Amazing worldbuilding! The 22 divine pathways and sequence advancement mechanics are fascinating.', 289, 1, NOW(), NOW());

INSERT INTO rating (user_id, novel_id, score, create_time) VALUES
(101, 1, 9.5, NOW()),
(102, 1, 9.0, NOW()),
(103, 2, 9.3, NOW()),
(104, 6, 10.0, NOW()),
(105, 10, 9.6, NOW());

INSERT INTO favorite (user_id, novel_id, create_time) VALUES
(101, 1, NOW()),
(101, 2, NOW()),
(102, 1, NOW()),
(102, 10, NOW()),
(103, 2, NOW()),
(104, 6, NOW()),
(105, 10, NOW());

INSERT INTO reading_history (user_id, novel_id, chapter_id, progress, create_time, update_time) VALUES
(101, 1, 1, 100, NOW(), NOW()),
(101, 2, 1, 80, NOW(), NOW()),
(102, 1, 1, 100, NOW(), NOW()),
(102, 10, 1, 60, NOW(), NOW()),
(103, 2, 1, 100, NOW(), NOW());
