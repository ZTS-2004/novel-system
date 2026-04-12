package com.novel.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Date;

@Slf4j
@Component
public class JwtUtil {

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expiration}")
    private Long expiration;

    @Value("${jwt.admin-expiration}")
    private Long adminExpiration;

    private static final int MIN_KEY_LENGTH = 32;

    @PostConstruct
    public void init() {
        if (secret == null || secret.isBlank()) {
            SecureRandom random = new SecureRandom();
            byte[] keyBytes = new byte[64];
            random.nextBytes(keyBytes);
            secret = Base64.getEncoder().encodeToString(keyBytes);
            log.warn("========================================");
            log.warn("JWT密钥未配置，已自动生成临时密钥！");
            log.warn("生产环境请设置环境变量 JWT_SECRET");
            log.warn("生成命令: openssl rand -base64 64");
            log.warn("========================================");
        } else if (secret.length() < MIN_KEY_LENGTH) {
            throw new IllegalStateException("JWT secret key must be at least " + MIN_KEY_LENGTH + " bytes for HS256, current: " + secret.length());
        }
    }

    private SecretKey getSigningKey() {
        byte[] keyBytes = secret.getBytes(StandardCharsets.UTF_8);
        if (keyBytes.length < MIN_KEY_LENGTH) {
            throw new IllegalStateException("JWT secret key must be at least " + MIN_KEY_LENGTH + " bytes for HS256");
        }
        return Keys.hmacShaKeyFor(keyBytes);
    }

    public String generateToken(Long userId, String role) {
        Date now = new Date();
        Date expirationDate = new Date(now.getTime() + expiration);

        if ("ADMIN".equals(role)) {
            expirationDate = new Date(now.getTime() + adminExpiration);
        }

        return Jwts.builder()
                .subject(String.valueOf(userId))
                .claim("role", role)
                .issuedAt(now)
                .expiration(expirationDate)
                .signWith(getSigningKey())
                .compact();
    }

    public Claims parseToken(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public boolean isTokenExpired(String token) {
        try {
            Claims claims = parseToken(token);
            return claims.getExpiration().before(new Date());
        } catch (Exception e) {
            return true;
        }
    }

    public Long getUserIdFromToken(String token) {
        Claims claims = parseToken(token);
        return Long.parseLong(claims.getSubject());
    }

    public String getRoleFromToken(String token) {
        Claims claims = parseToken(token);
        return claims.get("role", String.class);
    }

    public long getTokenRemainingMillis(String token) {
        Claims claims = parseToken(token);
        Date expiration = claims.getExpiration();
        long remaining = expiration.getTime() - System.currentTimeMillis();
        return Math.max(remaining, 0);
    }
}
