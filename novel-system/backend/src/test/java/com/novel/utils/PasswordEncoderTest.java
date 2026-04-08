package com.novel.utils;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PasswordEncoderTest {

    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void setUp() {
        passwordEncoder = new PasswordEncoder();
    }

    @Test
    @DisplayName("密码加密 - 成功")
    void testEncode() {
        String rawPassword = "123456";
        String encodedPassword = passwordEncoder.encode(rawPassword);
        
        assertNotNull(encodedPassword);
        assertNotEquals(rawPassword, encodedPassword);
        assertTrue(encodedPassword.startsWith("$2a$"));
    }

    @Test
    @DisplayName("密码匹配 - 成功")
    void testMatchesSuccess() {
        String rawPassword = "123456";
        String encodedPassword = passwordEncoder.encode(rawPassword);
        
        assertTrue(passwordEncoder.matches(rawPassword, encodedPassword));
    }

    @Test
    @DisplayName("密码匹配 - 失败")
    void testMatchesFail() {
        String rawPassword = "123456";
        String wrongPassword = "654321";
        String encodedPassword = passwordEncoder.encode(rawPassword);
        
        assertFalse(passwordEncoder.matches(wrongPassword, encodedPassword));
    }

    @Test
    @DisplayName("密码加密 - 相同密码生成不同哈希")
    void testEncodeDifferentHash() {
        String rawPassword = "123456";
        String encoded1 = passwordEncoder.encode(rawPassword);
        String encoded2 = passwordEncoder.encode(rawPassword);
        
        assertNotEquals(encoded1, encoded2);
    }

    @Test
    @DisplayName("密码匹配 - 空密码")
    void testMatchesEmptyPassword() {
        String encodedPassword = passwordEncoder.encode("123456");

        assertFalse(passwordEncoder.matches("", encodedPassword));
    }

    @Test
    @DisplayName("验证admin123密码")
    void testAdminPassword() {
        String dbHash = "$2a$10$ZKoqRfZNK4pqbYW4v0.ua.i7nZqhsyZlRlX5MPqbu22f3CEv1aig6";
        System.out.println("Testing admin123 against: " + dbHash);
        boolean matches = passwordEncoder.matches("admin123", dbHash);
        System.out.println("admin123 matches: " + matches);

        String newHash = passwordEncoder.encode("admin123");
        System.out.println("New hash for admin123: " + newHash);
        System.out.println("admin123 matches new hash: " + passwordEncoder.matches("admin123", newHash));
    }
}
