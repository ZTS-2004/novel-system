package com.novel.utils;

public class GeneratePasswordTest {
    public static void main(String[] args) {
        PasswordEncoder encoder = new PasswordEncoder();
        
        // 生成 6 位密码的哈希
        String password = "111111";
        String encoded = encoder.encode(password);
        
        System.out.println("密码：" + password);
        System.out.println("BCrypt 哈希：" + encoded);
    }
}
