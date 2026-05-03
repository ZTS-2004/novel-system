package com.novel.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;

/**
 * JWT工具类单元测试
 * 覆盖Token生成、解析、验证等核心功能
 */
@DisplayName("JWT工具类测试")
class JwtUtilTest {

    private JwtUtil jwtUtil;

    @BeforeEach
    void setUp() {
        jwtUtil = new JwtUtil();
        ReflectionTestUtils.setField(jwtUtil, "secret", "NovelSystem2026DevSecretKeyForJWTTokenGenerationMustBeAtLeast32BytesLongForHS256Algorithm");
        ReflectionTestUtils.setField(jwtUtil, "expiration", 86400000L);
        ReflectionTestUtils.setField(jwtUtil, "adminExpiration", 28800000L);
        jwtUtil.init();
    }

    @Test
    @DisplayName("生成Token - 普通用户")
    void generateToken_User() {
        String token = jwtUtil.generateToken(1L, "USER");

        assertNotNull(token);
        assertTrue(token.length() > 0);
    }

    @Test
    @DisplayName("生成Token - 管理员")
    void generateToken_Admin() {
        String token = jwtUtil.generateToken(1L, "ADMIN");

        assertNotNull(token);
        assertTrue(token.length() > 0);
    }

    @Test
    @DisplayName("解析Token - 成功")
    void parseToken_Success() {
        String token = jwtUtil.generateToken(1L, "USER");

        Claims claims = jwtUtil.parseToken(token);

        assertNotNull(claims);
        assertEquals("1", claims.getSubject());
        assertEquals("USER", claims.get("role", String.class));
    }

    @Test
    @DisplayName("从Token获取用户ID")
    void getUserIdFromToken() {
        String token = jwtUtil.generateToken(123L, "USER");

        Long userId = jwtUtil.getUserIdFromToken(token);

        assertEquals(123L, userId);
    }

    @Test
    @DisplayName("从Token获取角色")
    void getRoleFromToken() {
        String token = jwtUtil.generateToken(1L, "AUTHOR");

        String role = jwtUtil.getRoleFromToken(token);

        assertEquals("AUTHOR", role);
    }

    @Test
    @DisplayName("Token未过期检查")
    void isTokenExpired_NotExpired() {
        String token = jwtUtil.generateToken(1L, "USER");

        assertFalse(jwtUtil.isTokenExpired(token));
    }

    @Test
    @DisplayName("获取Token剩余时间")
    void getTokenRemainingMillis() {
        String token = jwtUtil.generateToken(1L, "USER");

        long remaining = jwtUtil.getTokenRemainingMillis(token);

        assertTrue(remaining > 0);
        assertTrue(remaining <= 86400000L);
    }

    @Test
    @DisplayName("解析无效Token - 抛出异常")
    void parseToken_InvalidToken() {
        String invalidToken = "invalid.token.here";

        assertThrows(Exception.class, () -> jwtUtil.parseToken(invalidToken));
    }

    @Test
    @DisplayName("解析空Token - 抛出异常")
    void parseToken_NullToken() {
        assertThrows(Exception.class, () -> jwtUtil.parseToken(null));
    }

    @Test
    @DisplayName("Token包含正确的时间戳")
    void generateToken_CorrectTimestamps() {
        String token = jwtUtil.generateToken(1L, "USER");

        Claims claims = jwtUtil.parseToken(token);

        assertNotNull(claims.getIssuedAt());
        assertNotNull(claims.getExpiration());
        assertTrue(claims.getExpiration().after(claims.getIssuedAt()));
    }

    @Test
    @DisplayName("不同用户生成不同Token")
    void generateToken_DifferentUsers() {
        String token1 = jwtUtil.generateToken(1L, "USER");
        String token2 = jwtUtil.generateToken(2L, "USER");

        assertNotEquals(token1, token2);
    }

    @Test
    @DisplayName("同一用户多次生成不同Token")
    void generateToken_SameUserDifferentTokens() {
        String token1 = jwtUtil.generateToken(1L, "USER");
        String token2 = jwtUtil.generateToken(1L, "USER");

        assertNotEquals(token1, token2);
    }

    @Test
    @DisplayName("管理员Token有效期更短")
    void generateToken_AdminExpiration() {
        String userToken = jwtUtil.generateToken(1L, "USER");
        String adminToken = jwtUtil.generateToken(1L, "ADMIN");

        Claims userClaims = jwtUtil.parseToken(userToken);
        Claims adminClaims = jwtUtil.parseToken(adminToken);

        long userRemaining = userClaims.getExpiration().getTime() - System.currentTimeMillis();
        long adminRemaining = adminClaims.getExpiration().getTime() - System.currentTimeMillis();

        assertTrue(adminRemaining < userRemaining);
    }

    @Test
    @DisplayName("初始化 - Secret为空抛出异常")
    void init_EmptySecret() {
        JwtUtil jwtUtilWithEmptySecret = new JwtUtil();
        ReflectionTestUtils.setField(jwtUtilWithEmptySecret, "secret", "");

        assertThrows(IllegalStateException.class, () -> jwtUtilWithEmptySecret.init());
    }

    @Test
    @DisplayName("初始化 - Secret过短抛出异常")
    void init_ShortSecret() {
        JwtUtil jwtUtilWithShortSecret = new JwtUtil();
        ReflectionTestUtils.setField(jwtUtilWithShortSecret, "secret", "short");

        assertThrows(IllegalStateException.class, () -> jwtUtilWithShortSecret.init());
    }
}
