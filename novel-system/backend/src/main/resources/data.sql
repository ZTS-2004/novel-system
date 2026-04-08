-- =====================================================
-- 墨韵书阁 初始化数据脚本 V2.0
-- 适配 schema_optimized.sql 表结构
-- =====================================================

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- 管理员账号：admin / 111111 (6 位密码)
-- 使用 BCrypt 加密，密码：111111
INSERT INTO user (id, username, password, role, balance, recharge_balance, gift_balance, status, gender, pen_name, signature, create_time, update_time) VALUES
(1, 'admin', '$2a$10$ZKoqRfZNK4pqbYW4v0.ua.i7nZqhsyZlRlX5MPqbu22f3CEv1aig6', 'ADMIN', 0.00, 0.00, 0.00, 1, 1, '系统管理员', '墨韵书阁官方账号', NOW(), NOW()),
(2, 'reader01', '$2a$10$ZKoqRfZNK4pqbYW4v0.ua.i7nZqhsyZlRlX5MPqbu22f3CEv1aig6', 'USER', 100.00, 80.00, 20.00, 1, 0, NULL, '热爱阅读的普通用户', NOW(), NOW()),
(3, 'reader02', '$2a$10$ZKoqRfZNK4pqbYW4v0.ua.i7nZqhsyZlRlX5MPqbu22f3CEv1aig6', 'USER', 200.00, 150.00, 50.00, 1, 2, 'author1', '玄幻小说爱好者', NOW(), NOW()),
(4, 'reader03', '$2a$10$ZKoqRfZNK4pqbYW4v0.ua.i7nZqhsyZlRlX5MPqbu22f3CEv1aig6', 'AUTHOR', 150.00, 100.00, 50.00, 1, 1, 'author2', '都市言情作者', NOW(), NOW()),
(5, 'reader04', '$2a$10$ZKoqRfZNK4pqbYW4v0.ua.i7nZqhsyZlRlX5MPqbu22f3CEv1aig6', 'AUTHOR', 180.00, 130.00, 50.00, 1, 1, 'author3', '武侠科幻双栖作者', NOW(), NOW())
ON DUPLICATE KEY UPDATE role=VALUES(role), pen_name=VALUES(pen_name);

INSERT INTO user (id, username, password, role, balance, recharge_balance, gift_balance, status, gender, pen_name, signature, create_time, update_time) VALUES
(6, 'reader05', '$2a$10$ZKoqRfZNK4pqbYW4v0.ua.i7nZqhsyZlRlX5MPqbu22f3CEv1aig6', 'AUTHOR', 120.00, 100.00, 20.00, 1, 2, 'author4', '历史悬疑作者', NOW(), NOW())
ON DUPLICATE KEY UPDATE role=VALUES(role), pen_name=VALUES(pen_name);

INSERT INTO novel (id, title, author_id, author_name, category, intro, cover, price, word_count, chapter_count, status, is_signed, is_completed, is_vip, read_count, collect_count, recommend_count, monthly_ticket_count, rating, rating_count, recommend_level, last_update_time, create_time, update_time) VALUES
(1, '斗破苍穹', 3, 'author1', '玄幻', '这里是属于斗气的世界，没有花俏艳丽的魔法，有的，仅仅是繁衍到巅峰的斗气！少年萧炎，曾是家族百年难遇的天才，却在九岁那年莫名失去了一切修炼能力，沦为家族废柴。三年沉寂，一朝觉醒，当那枚神秘的戒指从手指上苏醒，命运的齿轮开始转动。', NULL, 0.00, 5300000, 50, 4, 1, 0, 0, 12580, 890, 320, 156, 4.5, 1258, 2, NOW(), NOW(), NOW()),
(2, '凡人修仙传', 3, 'author1', '仙侠', '一个普通的山村穷小子，偶然之下，跨入到一个江湖小门派，虽然资质平庸，但依靠自身努力和合理算计最后修炼成仙的故事。修仙界尔虞我诈、弱肉强食，韩立凭借谨慎的性格和过人的智慧，在危机四伏的修仙界中一步步走向巅峰。', NULL, 50.00, 4200000, 180, 4, 1, 0, 1, 8960, 650, 210, 98, 4.6, 892, 2, NOW(), NOW(), NOW()),
(3, '都市最强仙尊', 4, 'author2', '都市', '一代仙尊重返都市，开启了一段传奇人生。前世，他是叱咤仙界的无上仙尊，因渡劫失败，灵魂重生回到了地球少年时代。这一世，他要弥补前世遗憾，守护至亲，纵横都市，重登巅峰。', NULL, 30.00, 2800000, 85, 4, 1, 0, 0, 5620, 420, 145, 67, 4.3, 562, 1, NOW(), NOW(), NOW()),
(4, '天龙八部', 5, 'author3', '武侠', '北宋年间，外族纷纷觊觎大宋国土，形成汉、胡对立的局面。丐帮帮主乔峰为人仗义，带领丐帮抗击外敌。然而命运弄人，一场阴谋让他身败名裂，更发现自己竟是契丹人后裔。在江湖恩怨与民族大义之间，他将何去何从？', NULL, 0.00, 1500000, 60, 4, 1, 1, 0, 18920, 1120, 380, 189, 4.7, 1892, 3, NOW(), NOW(), NOW()),
(5, '庆余年', 6, 'author4', '历史', '一个年轻的病人，穿越到了一个陌生的时代，成为了一个婴儿。他带着现代人的记忆，在这个似是而非的古代世界里，开始了全新的人生。范闲，这个从现代穿越而来的灵魂，将如何在权力的漩涡中，书写属于自己的传奇？', NULL, 0.00, 3800000, 95, 4, 1, 0, 0, 15680, 980, 290, 134, 4.4, 1568, 2, NOW(), NOW(), NOW()),
(6, '三体', 5, 'author3', '科幻', '文化大革命如火如荼进行的同时，军方探寻外星文明的绝秘计划"红岸工程"取得了突破性进展。但在按下发射键的那一刻，历经劫难且对人类完全失去信心的叶文洁没有意识到，她彻底改变了人类的命运。四光年外，三体文明正苦苦挣扎，三颗无规则运行的太阳主导下的百余次毁灭与重生逼迫他们逃离母星。', NULL, 0.00, 2100000, 45, 4, 1, 1, 0, 25430, 1580, 520, 267, 4.8, 2543, 3, NOW(), NOW(), NOW()),
(7, '白夜追凶', 6, 'author4', '悬疑', '一场灭门惨案，让原本逍遥浪荡的关宏宇成为了在逃通缉嫌犯。作为刑侦支队队长的双胞胎哥哥关宏峰，誓要查出真相，还弟弟清白。然而，案件远比想象中复杂，一个隐藏在暗处的庞大犯罪网络正在浮出水面。兄弟二人，一明一暗，联手破案，却不知真正的危险正在逼近。', NULL, 0.00, 1800000, 40, 4, 1, 0, 0, 9870, 720, 198, 87, 4.5, 987, 1, NOW(), NOW(), NOW()),
(8, '何以笙箫默', 4, 'author2', '言情', '一段年少时的爱恋，牵引出一生的纠缠。大学时代的赵默笙阳光灿烂，对法学系大才子何以琛一见倾心，开朗直率的她拔足倒追，终于如愿以偿。然而，命运弄人，一场误会让他们分离七年。七年后，重逢的他们，能否跨越时间的鸿沟，重新走到一起？', NULL, 0.00, 960000, 35, 4, 1, 1, 0, 11250, 680, 165, 65, 4.2, 1125, 0, NOW(), NOW(), NOW()),
(9, '雪中悍刀行', 3, 'author1', '玄幻', '北凉王世子徐凤年，不想当王，只想做个纨绔子弟。然而，天下大势，由不得他做主。老爹徐骁马踏江湖，留下无数仇家；朝堂之上，皇帝虎视眈眈。徐凤年被迫踏上江湖路，一路刀光剑影，一路恩怨情仇。且看这位纨绔世子，如何在这乱世之中，悍刀行天下！', NULL, 0.00, 4500000, 110, 4, 1, 0, 0, 14560, 1050, 310, 142, 4.6, 1456, 2, NOW(), NOW(), NOW()),
(10, '诡秘之主', 6, 'author4', '玄幻', '蒸汽与机械的浪潮中，谁能触及非凡？历史和黑暗中，又是谁在低语？我从诡秘中醒来，步入这个陌生而神秘的世界。克苏鲁风格的奇幻史诗，一个关于"扮演"的全新设定，带你探索未知的神秘世界。', NULL, 0.00, 6800000, 130, 4, 1, 0, 1, 21350, 1350, 420, 213, 4.9, 2135, 3, NOW(), NOW(), NOW()),
(11, '回到明朝当王爷', 3, 'author1', '穿越', '阴差阳错，乌龙九世，一个普通上班族穿越到了明朝正德年间，成为了一个小秀才。凭借现代人的知识和智慧，他在这个波澜壮阔的大时代中，从一个默默无闻的小人物，一步步成长为权倾朝野的王爷。且看他如何在这个男儿当自强的时代，书写属于自己的传奇！', NULL, 0.00, 5200000, 75, 4, 1, 0, 0, 18560, 870, 260, 118, 4.4, 1856, 1, NOW(), NOW(), NOW()),
(12, '穿越之商业帝国', 4, 'author2', '穿越', '一个现代商业精英，意外穿越到了一个类似古代的平行世界。这里没有现代科技，却有着巨大的商机。凭借超前的商业理念和现代管理知识，他白手起家，建立了一个横跨多个行业的商业帝国。商海沉浮，尔虞我诈，他能否在这个陌生的世界里，重现现代商业的辉煌？', NULL, 30.00, 3200000, 55, 4, 1, 0, 0, 9870, 560, 148, 59, 4.3, 987, 0, NOW(), NOW(), NOW()),
(13, '大唐第一皇子', 5, 'author3', '穿越', '历史系研究生李承乾，意外穿越到了大唐贞观年间，成为了太子李承乾。熟知历史的他，知道这位太子最终会因为谋反而被废黜。为了改变命运，他开始利用现代知识，在大唐掀起了一场场变革。朝堂博弈，宫廷阴谋，他能否改写历史，成为一代明君？', NULL, 0.00, 4800000, 68, 4, 1, 0, 0, 14230, 780, 220, 97, 4.5, 1423, 1, NOW(), NOW(), NOW())
ON DUPLICATE KEY UPDATE title=VALUES(title), status=VALUES(status);

CREATE TABLE IF NOT EXISTS ai_config (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    provider VARCHAR(50) NOT NULL COMMENT 'AI提供商',
    api_key VARCHAR(500) NOT NULL COMMENT 'API密钥',
    api_url VARCHAR(500) COMMENT 'API地址',
    model VARCHAR(100) COMMENT '模型名称',
    is_default TINYINT DEFAULT 0 COMMENT '是否默认 0-否 1-是',
    status TINYINT DEFAULT 1 COMMENT '状态 0-禁用 1-启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AI配置表';

INSERT INTO ai_config (provider, api_key, api_url, model, is_default, status) VALUES
('qwen', 'your-api-key-here', 'https://dashscope.aliyuncs.com/compatible-mode/v1/chat/completions', 'qwen-plus', 1, 1);

INSERT INTO chapter (id, novel_id, title, content, chapter_order, word_count, price, is_free, status, word_count_status, publish_time, create_time, update_time) VALUES
(1, 1, '第一章 陨落的天才', '"斗之气，三段！"\n\n望着测验魔石碑上面闪亮得甚至有些刺眼的五个大字，少年面无表情...', 1, 3500, 0.00, 1, 1, 1, NOW(), NOW(), NOW()),
(2, 1, '第二章 家族', '萧家，乌坦城三大家族之一，家族历史并不长，只有一百多年...', 2, 2800, 0.00, 1, 1, 1, NOW(), NOW(), NOW()),
(3, 2, '第一章 山村少年', '青牛镇，位于越国境内，是一个偏僻的小镇...', 1, 3000, 0.00, 1, 1, 1, NOW(), NOW(), NOW());

SET FOREIGN_KEY_CHECKS = 1;
