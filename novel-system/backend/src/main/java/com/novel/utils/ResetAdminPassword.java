package com.novel.utils;

import com.novel.mapper.UserMapper;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@SpringBootApplication(scanBasePackages = "com.novel")
public class ResetAdminPassword implements CommandLineRunner {

    public static void main(String[] args) {
        ConfigurableApplicationContext ctx = SpringApplication.run(ResetAdminPassword.class, args);
        ctx.close();
    }

    @Override
    public void run(String... args) throws Exception {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        String newPassword = encoder.encode("admin123");
        System.out.println("新密码 admin123 的 hash: " + newPassword);
        System.out.println("请手动执行以下SQL更新密码:");
        System.out.println("UPDATE user SET password = '" + newPassword + "' WHERE username = 'admin';");
    }
}