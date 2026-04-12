package com.novel.security;

import com.novel.common.Constants;
import com.novel.common.enums.ErrorCode;
import com.novel.entity.User;
import com.novel.exception.BizException;
import com.novel.mapper.UserMapper;
import com.novel.utils.RedisCacheUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.concurrent.TimeUnit;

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
        if (request.getMethod().equals("OPTIONS")) {
            return true;
        }

        String token = request.getHeader(Constants.JWT_HEADER);

        if (!StringUtils.hasText(token)) {
            throw new BizException(ErrorCode.UNAUTHORIZED);
        }

        if (token.startsWith(Constants.JWT_PREFIX)) {
            token = token.substring(Constants.JWT_PREFIX.length());
        }

        if (jwtUtil.isTokenExpired(token)) {
            throw new BizException(ErrorCode.TOKEN_EXPIRED);
        }

        if (isTokenBlacklisted(token)) {
            throw new BizException(ErrorCode.TOKEN_INVALID);
        }

        Long userId = jwtUtil.getUserIdFromToken(token);

        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BizException(ErrorCode.USER_NOT_FOUND);
        }
        if (user.getStatus() != null && user.getStatus() == 0) {
            throw new BizException(ErrorCode.USER_DISABLED);
        }

        request.setAttribute("userId", userId);
        String tokenRole = jwtUtil.getRoleFromToken(token);
        request.setAttribute("role", tokenRole);
        request.setAttribute("rawToken", token);

        return true;
    }

    private boolean isTokenBlacklisted(String token) {
        if (redisCacheUtil == null) {
            return false;
        }
        try {
            String jti = getTokenIdentifier(token);
            Object blacklisted = redisCacheUtil.get(TOKEN_BLACKLIST_PREFIX + jti);
            return blacklisted != null;
        } catch (Exception e) {
            return false;
        }
    }

    public static String getTokenIdentifier(String token) {
        return String.valueOf(token.hashCode());
    }

    public void blacklistToken(String token) {
        if (redisCacheUtil == null || token == null || token.isEmpty()) {
            return;
        }
        try {
            long remainingMs = jwtUtil.getTokenRemainingMillis(token);
            if (remainingMs > 0) {
                String jti = getTokenIdentifier(token);
                redisCacheUtil.set(TOKEN_BLACKLIST_PREFIX + jti, "1",
                        remainingMs, TimeUnit.MILLISECONDS);
            }
        } catch (Exception e) {
        }
    }
}