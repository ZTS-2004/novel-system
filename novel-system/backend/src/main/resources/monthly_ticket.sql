-- 月票表：记录用户给小说投月票的情况
CREATE TABLE IF NOT EXISTS monthly_ticket (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '月票记录ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    novel_id BIGINT NOT NULL COMMENT '小说ID',
    ticket_month VARCHAR(7) NOT NULL COMMENT '投票月份，格式YYYY-MM',
    ticket_count INT NOT NULL DEFAULT 1 COMMENT '投票数量',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '投票时间',
    UNIQUE KEY uk_user_novel_month (user_id, novel_id, ticket_month),
    INDEX idx_novel_id (novel_id),
    INDEX idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='月票投票表';

-- 给小说表添加月票计数字段
ALTER TABLE novel ADD COLUMN IF NOT EXISTS monthly_ticket_count INT NOT NULL DEFAULT 0 COMMENT '月票总数';
