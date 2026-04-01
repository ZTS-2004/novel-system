package com.novel.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class RatingTableInitializer implements CommandLineRunner {

    @Autowired(required = false)
    private JdbcTemplate jdbcTemplate;

    @Override
    public void run(String... args) {
        if (jdbcTemplate == null) {
            return;
        }
        try {
            jdbcTemplate.execute(
                "CREATE TABLE IF NOT EXISTS rating (" +
                "id BIGINT NOT NULL AUTO_INCREMENT, " +
                "user_id BIGINT NOT NULL, " +
                "novel_id BIGINT NOT NULL, " +
                "score INT NOT NULL, " +
                "create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP, " +
                "update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP, " +
                "PRIMARY KEY (id), " +
                "UNIQUE KEY uk_user_novel (user_id, novel_id), " +
                "KEY idx_novel_id (novel_id)" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci"
            );
            
            try {
                jdbcTemplate.execute("ALTER TABLE novel ADD COLUMN rating DECIMAL(2,1) NULL DEFAULT 0.0");
            } catch (Exception ignored) {}
            
            try {
                jdbcTemplate.execute("ALTER TABLE novel ADD COLUMN rating_count INT NOT NULL DEFAULT 0");
            } catch (Exception ignored) {}
        } catch (Exception e) {
        }
    }
}
