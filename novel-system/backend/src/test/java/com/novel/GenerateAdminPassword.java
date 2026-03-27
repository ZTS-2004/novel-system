package com.novel;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class GenerateAdminPassword {
    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        
        // 生成 6 位密码的哈希
        String password = "111111";
        String encoded = encoder.encode(password);
        
        System.out.println("密码：" + password);
        System.out.println("BCrypt 哈希：" + encoded);
        
        // 验证
        boolean matches = encoder.matches(password, encoded);
        System.out.println("验证结果：" + matches);
    }
}
