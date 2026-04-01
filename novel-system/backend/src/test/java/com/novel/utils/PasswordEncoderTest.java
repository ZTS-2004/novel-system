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
}
