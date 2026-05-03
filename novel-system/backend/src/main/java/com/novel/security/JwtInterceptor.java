package com.novel.security;

import com.novel.common.Constants;
import com.novel.common.enums.ErrorCode;
import com.novel.entity.User;
import com.novel.exception.BizException;
import com.novel.mapper.UserMapper;
import com.novel.utils.RedisCacheUtil;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
public class JwtInterceptor implements HandlerInterceptor {

    private static final String TOKEN_BLACKLIST_PREFIX = "jwt:blacklist:";

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private UserMapper userMapper;

    @Autowired(required = false)
    private RedisCacheUtil redisCacheUtil;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        String token = request.getHeader(Constants.JWT_HEADER);

        if (!StringUtils.hasText(token)) {
            throw new BizException(ErrorCode.UNAUTHORIZED);
        }

        if (token.startsWith(Constants.JWT_PREFIX)) {
            token = token.substring(Constants.JWT_PREFIX.length());
        }

        // 只解析一次 Token，复用 Claims 对象，避免重复做 HMAC 签名验证
        Claims claims;
        try {
            claims = jwtUtil.parseToken(token);
        } catch (Exception e) {
            throw new BizException(ErrorCode.TOKEN_INVALID);
        }

        // 检查是否过期
        if (claims.getExpiration().before(new java.util.Date())) {
            throw new BizException(ErrorCode.TOKEN_EXPIRED);
        }

        // 检查是否在黑名单中
        if (isTokenBlacklisted(token)) {
            throw new BizException(ErrorCode.TOKEN_INVALID);
        }

        // 从 Claims 中直接获取用户信息，无需再次解析
        Long userId = Long.parseLong(claims.getSubject());
        String role = claims.get("role", String.class);

        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BizException(ErrorCode.USER_NOT_FOUND);
        }
        if (user.getStatus() != null && user.getStatus() == 0) {
            throw new BizException(ErrorCode.USER_DISABLED);
        }

        request.setAttribute("userId", userId);
        request.setAttribute("role", role);
        request.setAttribute("rawToken", token);

        return true;
    }

    /**
     * 检查 Token 是否在黑名单中
     * 使用 SHA-256 摘要作为 Redis key，避免 hashCode 碰撞问题
     */
    private boolean isTokenBlacklisted(String token) {
        if (redisCacheUtil == null) {
            return false;
        }
        try {
            String tokenHash = sha256(token);
            Object blacklisted = redisCacheUtil.get(TOKEN_BLACKLIST_PREFIX + tokenHash);
            return blacklisted != null;
        } catch (Exception e) {
            log.warn("检查 Token 黑名单时发生异常", e);
            return false;
        }
    }

    /**
     * 计算字符串的 SHA-256 摘要（十六进制表示）
     */
    private static String sha256(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hashBytes) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (Exception e) {
            // 降级使用 hashCode，但取绝对值避免负数
            return String.valueOf(Math.abs(input.hashCode()));
        }
    }

    /**
     * 将 Token 加入黑名单（用于登出场景）
     */
    public void blacklistToken(String token) {
        if (redisCacheUtil == null || token == null || token.isEmpty()) {
            return;
        }
        try {
            long remainingMs = jwtUtil.getTokenRemainingMillis(token);
            if (remainingMs > 0) {
                String tokenHash = sha256(token);
                redisCacheUtil.set(TOKEN_BLACKLIST_PREFIX + tokenHash, "1",
                        remainingMs, TimeUnit.MILLISECONDS);
            }
        } catch (Exception e) {
            log.warn("Token 加入黑名单时发生异常，token: {}", token.substring(0, Math.min(10, token.length())), e);
        }
    }
}