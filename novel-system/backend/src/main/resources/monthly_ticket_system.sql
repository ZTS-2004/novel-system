CREATE TABLE user_monthly_ticket (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    ym VARCHAR(7) NOT NULL,
    balance INT NOT NULL DEFAULT 0,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_user_month (user_id, ym),
    INDEX idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE monthly_ticket_grant (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    grant_count INT NOT NULL DEFAULT 0,
    ym VARCHAR(7) NOT NULL,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_user_id (user_id),
    INDEX idx_year_month (ym)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE author_monthly_settlement (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    novel_id BIGINT NOT NULL,
    author_id BIGINT NOT NULL,
    ym VARCHAR(7) NOT NULL,
    ticket_count INT NOT NULL DEFAULT 0,
    settlement_amount DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    status TINYINT NOT NULL DEFAULT 0,
    settle_time DATETIME,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_novel_month (novel_id, ym),
    INDEX idx_author_id (author_id),
    INDEX idx_year_month (ym)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
