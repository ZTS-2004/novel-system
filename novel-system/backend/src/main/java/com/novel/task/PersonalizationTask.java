package com.novel.task;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

// @Component
public class PersonalizationTask implements CommandLineRunner {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    public void run(String... args) throws Exception {
        // 禁用：不再每次启动时执行个性化SQL脚本
        // executeSqlScript("sql/personalization.sql");
        // System.out.println("个性化数据更新完成！");
    }

    private void executeSqlScript(String scriptPath) throws IOException {
        ClassPathResource resource = new ClassPathResource(scriptPath);
        try (InputStream inputStream = resource.getInputStream();
             BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream))) {

            StringBuilder sqlBuilder = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                // 跳过注释和空行
                line = line.trim();
                if (line.isEmpty() || line.startsWith("--")) {
                    continue;
                }
                sqlBuilder.append(line);
                // 遇到分号执行SQL
                if (line.endsWith(";")) {
                    String sql = sqlBuilder.toString();
                    try {
                        jdbcTemplate.execute(sql);
                        System.out.println("执行SQL: " + sql);
                    } catch (Exception e) {
                        System.err.println("执行SQL失败: " + sql);
                        e.printStackTrace();
                    }
                    sqlBuilder.setLength(0);
                }
            }
        }
    }
}
