package com.novel.utils;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 密码编码器单元测试
 * 覆盖密码加密和验证功能
 */
@DisplayName("密码编码器测试")
class PasswordEncoderTest {

    private final PasswordEncoder passwordEncoder = new PasswordEncoder();

    @Test
    @DisplayName("加密密码 - 成功")
    void encode_Success() {
        String rawPassword = "password123";

        String encodedPassword = passwordEncoder.encode(rawPassword);

        assertNotNull(encodedPassword);
        assertNotEquals(rawPassword, encodedPassword);
        assertTrue(encodedPassword.startsWith("$2a$"));
    }

    @Test
    @DisplayName("加密密码 - 相同密码生成不同哈希")
    void encode_SamePasswordDifferentHash() {
        String rawPassword = "password123";

        String hash1 = passwordEncoder.encode(rawPassword);
        String hash2 = passwordEncoder.encode(rawPassword);

        assertNotEquals(hash1, hash2);
    }

    @Test
    @DisplayName("验证密码 - 正确密码")
    void matches_CorrectPassword() {
        String rawPassword = "password123";
        String encodedPassword = passwordEncoder.encode(rawPassword);

        assertTrue(passwordEncoder.matches(rawPassword, encodedPassword));
    }

    @Test
    @DisplayName("验证密码 - 错误密码")
    void matches_WrongPassword() {
        String rawPassword = "password123";
        String wrongPassword = "wrongpassword";
        String encodedPassword = passwordEncoder.encode(rawPassword);

        assertFalse(passwordEncoder.matches(wrongPassword, encodedPassword));
    }

    @Test
    @DisplayName("验证密码 - 空密码")
    void matches_EmptyPassword() {
        String encodedPassword = passwordEncoder.encode("password123");

        assertFalse(passwordEncoder.matches("", encodedPassword));
    }

    @Test
    @DisplayName("验证密码 - 空编码")
    void matches_EmptyEncoded() {
        assertFalse(passwordEncoder.matches("password123", ""));
    }

    @Test
    @DisplayName("加密密码 - 特殊字符")
    void encode_SpecialCharacters() {
        String rawPassword = "P@ssw0rd!#$%^&*()";

        String encodedPassword = passwordEncoder.encode(rawPassword);

        assertTrue(passwordEncoder.matches(rawPassword, encodedPassword));
    }

    @Test
    @DisplayName("加密密码 - 长密码")
    void encode_LongPassword() {
        String rawPassword = "A".repeat(100);

        String encodedPassword = passwordEncoder.encode(rawPassword);

        assertTrue(passwordEncoder.matches(rawPassword, encodedPassword));
    }

    @Test
    @DisplayName("加密密码 - Unicode字符")
    void encode_UnicodeCharacters() {
        String rawPassword = "密码123🔒";

        String encodedPassword = passwordEncoder.encode(rawPassword);

        assertTrue(passwordEncoder.matches(rawPassword, encodedPassword));
    }
}
