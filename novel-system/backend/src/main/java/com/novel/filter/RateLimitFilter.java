package com.novel.filter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.novel.common.Result;
import com.novel.utils.RedisCacheUtil;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.annotation.Order;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Component
@Order(0)
@Slf4j
public class RateLimitFilter implements Filter {

    @Autowired(required = false)
    private RedisCacheUtil redisCacheUtil;

    @Autowired(required = false)
    private RedisTemplate<String, Object> redisTemplate;

    @Value("${rate-limit.enabled:true}")
    private boolean enabled;

    @Value("${rate-limit.requests-per-minute:120}")
    private int requestsPerMinute;

    @Value("${rate-limit.login-requests-per-minute:5}")
    private int loginRequestsPerMinute;

    @Value("${rate-limit.sensitive-requests-per-minute:30}")
    private int sensitiveRequestsPerMinute;

    @Value("${rate-limit.comment-requests-per-minute:10}")
    private int commentRequestsPerMinute;

    private static final List<String> LOGIN_PATHS = List.of(
            "/users/login", "/admin/login", "/users/register"
    );
    private static final List<String> SENSITIVE_PATHS = List.of(
            "/users/me/wallet", "/users/me/recharges",
            "/purchases/", "/recharges/",
            "/admin/"
    );
    private static final List<String> COMMENT_PATHS = List.of(
            "/novels/", "/comments"
    );

    private static final String RATE_LIMIT_LUA_SCRIPT =
            "local current = redis.call('INCR', KEYS[1]) " +
            "if current == 1 then " +
            "    redis.call('EXPIRE', KEYS[1], tonumber(ARGV[1])) " +
            "end " +
            "return current";

    private final DefaultRedisScript<Long> rateLimitScript = new DefaultRedisScript<>(
            RATE_LIMIT_LUA_SCRIPT, Long.class
    );

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        
        if (!enabled || (redisCacheUtil == null && redisTemplate == null)) {
            chain.doFilter(request, response);
            return;
        }

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        String clientIp = getClientIp(httpRequest);
        String path = httpRequest.getRequestURI();

        int limit;
        String limitType;
        
        if (LOGIN_PATHS.stream().anyMatch(path::contains)) {
            limit = loginRequestsPerMinute;
            limitType = "login";
        } else if (SENSITIVE_PATHS.stream().anyMatch(path::contains)) {
            limit = sensitiveRequestsPerMinute;
            limitType = "sensitive";
        } else if (COMMENT_PATHS.stream().anyMatch(path::contains) && path.contains("/comments")) {
            limit = commentRequestsPerMinute;
            limitType = "comment";
        } else {
            limit = requestsPerMinute;
            limitType = "normal";
        }
        
        String key = "rate_limit:" + limitType + ":" + clientIp;

        try {
            long count = atomicIncrement(key, 60);

            if (count > limit) {
                log.warn("请求频率超限 - IP: {}, 类型: {}, 限制: {}/min, 当前: {}", 
                        clientIp, limitType, limit, count);
                httpResponse.setStatus(429);
                httpResponse.setContentType("application/json;charset=UTF-8");
                Result<?> result = Result.error(429, "请求过于频繁，请稍后再试");
                httpResponse.getWriter().write(objectMapper.writeValueAsString(result));
                return;
            }

            chain.doFilter(request, response);
        } catch (Exception e) {
            log.error("限流检查异常: {}", e.getMessage());
            chain.doFilter(request, response);
        }
    }

    private long atomicIncrement(String key, int windowSeconds) {
        if (redisTemplate != null) {
            try {
                Long result = redisTemplate.execute(
                        rateLimitScript,
                        Collections.singletonList(key),
                        String.valueOf(windowSeconds)
                );
                return result != null ? result : 1L;
            } catch (Exception e) {
                log.warn("Redis Lua限流执行失败，降级处理: {}", e.getMessage());
            }
        }

        if (redisCacheUtil != null) {
            Object countObj = redisCacheUtil.get(key);
            int count = countObj != null ? ((Number) countObj).intValue() + 1 : 1;
            redisCacheUtil.set(key, count, windowSeconds, TimeUnit.SECONDS);
            return count;
        }

        return 1;
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip != null ? ip : "unknown";
    }
}
