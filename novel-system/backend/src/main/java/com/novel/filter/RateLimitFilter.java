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
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

@Component
@Order(0)
@Slf4j
public class RateLimitFilter implements Filter {

    @Autowired(required = false)
    private RedisCacheUtil redisCacheUtil;

    @Value("${rate-limit.enabled:false}")
    private boolean enabled;

    @Value("${rate-limit.requests-per-minute:60}")
    private int requestsPerMinute;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        
        if (!enabled || redisCacheUtil == null) {
            chain.doFilter(request, response);
            return;
        }

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        String clientIp = getClientIp(httpRequest);
        String key = "rate_limit:" + clientIp;

        try {
            Object countObj = redisCacheUtil.get(key);
            int count = 0;
            if (countObj != null) {
                count = ((Number) countObj).intValue();
            }

            if (count >= requestsPerMinute) {
                log.warn("请求频率超限，IP: {}, 当前请求数: {}", clientIp, count);
                httpResponse.setStatus(429);
                httpResponse.setContentType("application/json;charset=UTF-8");
                Result<?> result = Result.error(429, "请求过于频繁，请稍后再试");
                httpResponse.getWriter().write(objectMapper.writeValueAsString(result));
                return;
            }

            if (count == 0) {
                redisCacheUtil.set(key, 1, 1, TimeUnit.MINUTES);
            } else {
                redisCacheUtil.set(key, count + 1, 1, TimeUnit.MINUTES);
            }

            chain.doFilter(request, response);
        } catch (Exception e) {
            log.error("限流检查异常", e);
            chain.doFilter(request, response);
        }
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
