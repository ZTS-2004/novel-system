package com.novel.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;

class JwtUtilTest {

    private JwtUtil jwtUtil;

    private static final String TEST_SECRET = "test-jwt-secret-key-for-unit-testing-min-32-chars";
    private static final Long TEST_EXPIRATION = 86400000L;
    private static final Long TEST_ADMIN_EXPIRATION = 28800000L;

    @BeforeEach
    void setUp() {
        jwtUtil = new JwtUtil();
        ReflectionTestUtils.setField(jwtUtil, "secret", TEST_SECRET);
        ReflectionTestUtils.setField(jwtUtil, "expiration", TEST_EXPIRATION);
        ReflectionTestUtils.setField(jwtUtil, "adminExpiration", TEST_ADMIN_EXPIRATION);
    }

    @Test
    @DisplayName("生成用户Token - 成功")
    void testGenerateUserToken() {
        String token = jwtUtil.generateToken(1L, "USER");
        
        assertNotNull(token);
        assertFalse(token.isEmpty());
    }

    @Test
    @DisplayName("生成管理员Token - 成功")
    void testGenerateAdminToken() {
        String token = jwtUtil.generateToken(1L, "ADMIN");
        
        assertNotNull(token);
        assertFalse(token.isEmpty());
    }

    @Test
    @DisplayName("解析Token获取用户ID - 成功")
    void testGetUserIdFromToken() {
        Long userId = 123L;
        String token = jwtUtil.generateToken(userId, "USER");
        
        Long extractedUserId = jwtUtil.getUserIdFromToken(token);
        
        assertEquals(userId, extractedUserId);
    }

    @Test
    @DisplayName("解析Token获取角色 - 成功")
    void testGetRoleFromToken() {
        String role = "ADMIN";
        String token = jwtUtil.generateToken(1L, role);
        
        String extractedRole = jwtUtil.getRoleFromToken(token);
        
        assertEquals(role, extractedRole);
    }

    @Test
    @DisplayName("验证Token未过期 - 成功")
    void testIsTokenNotExpired() {
        String token = jwtUtil.generateToken(1L, "USER");
        
        assertFalse(jwtUtil.isTokenExpired(token));
    }

    @Test
    @DisplayName("验证无效Token过期检测 - 成功")
    void testIsTokenExpiredWithInvalidToken() {
        String invalidToken = "invalid.token.here";
        
        assertTrue(jwtUtil.isTokenExpired(invalidToken));
    }

    @Test
    @DisplayName("解析Token - 成功")
    void testParseToken() {
        Long userId = 456L;
        String role = "AUTHOR";
        String token = jwtUtil.generateToken(userId, role);
        
        var claims = jwtUtil.parseToken(token);
        
        assertEquals(String.valueOf(userId), claims.getSubject());
        assertEquals(role, claims.get("role", String.class));
    }

    @Test
    @DisplayName("密钥长度不足 - 抛出异常")
    void testShortSecretKey() {
        JwtUtil shortKeyJwtUtil = new JwtUtil();
        ReflectionTestUtils.setField(shortKeyJwtUtil, "secret", "short-key");
        ReflectionTestUtils.setField(shortKeyJwtUtil, "expiration", TEST_EXPIRATION);
        ReflectionTestUtils.setField(shortKeyJwtUtil, "adminExpiration", TEST_ADMIN_EXPIRATION);
        
        assertThrows(IllegalStateException.class, () -> {
            shortKeyJwtUtil.generateToken(1L, "USER");
        });
    }
}
