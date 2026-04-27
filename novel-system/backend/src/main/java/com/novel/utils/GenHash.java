package com.novel.utils;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class GenHash {
    public static void main(String[] args) {
        BCryptPasswordEncoder e = new BCryptPasswordEncoder();
        System.out.println("admin123=" + e.encode("admin123"));
        System.out.println("123456=" + e.encode("123456"));
    }
}