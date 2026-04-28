package com.novel.filter;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.net.URI;
import java.util.Arrays;
import java.util.List;
import java.util.Set;

/**
 * CSRF过滤器（已禁用）
 * 
 * 禁用原因：
 * 本项目采用JWT无状态认证方案，Token通过Authorization请求头传递，
 * 而非浏览器自动携带的Cookie。CSRF攻击的前提是浏览器自动发送认证凭据，
 * 因此JWT认证天然免疫CSRF攻击，无需额外防护。
 * 
 * 如果未来改为Cookie-based认证，请取消@Component注解并启用此过滤器。
 */
// @Component  // 已禁用，JWT认证天然免疫CSRF
@Order(2)
public class CsrfFilter extends OncePerRequestFilter {

    private static final Logger logger = LoggerFactory.getLogger(CsrfFilter.class);

    private static final List<String> SAFE_METHODS = Arrays.asList("GET", "HEAD", "OPTIONS");
    private static final String CSRF_HEADER = "X-CSRF-Token";
    private static final List<String> EXCLUDED_PATHS = List.of(
            "/users/login",
            "/users/register",
            "/users/refresh-token",
            "/users/password",
            "/users/me/profile",
            "/users/me/wallet",
            "/users/me/purchases",
            "/users/me/favorites",
            "/users/me/comments",
            "/admin/login",
            "/admin/",
            "/upload",
            "/ai",
            "/customer",
            "/novels/",
            "/chapters/",
            "/comments",
            "/ratings",
            "/recharge-packages",
            "/recharges/"
    );

    @Value("${cors.allowed-origins:*}")
    private String allowedOrigins;

    private Set<String> cachedAllowedHosts;

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        // 此过滤器已禁用，所有请求直接跳过
        return true;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String method = request.getMethod();

        if (SAFE_METHODS.contains(method)) {
            filterChain.doFilter(request, response);
            return;
        }

        String csrfToken = request.getHeader(CSRF_HEADER);
        if (csrfToken != null && !csrfToken.isEmpty()) {
            filterChain.doFilter(request, response);
            return;
        }

        if (validateOriginOrReferer(request)) {
            filterChain.doFilter(request, response);
            return;
        }

        logger.warn("CSRF验证失败: method={}, path={}, origin={}, referer={}",
                method, request.getServletPath(),
                request.getHeader("Origin"), request.getHeader("Referer"));
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{\"code\":403,\"message\":\"CSRF验证失败\"}");
    }

    private boolean validateOriginOrReferer(HttpServletRequest request) {
        String origin = request.getHeader("Origin");
        String referer = request.getHeader("Referer");
        String sourceUrl = origin != null && !origin.isEmpty() ? origin : referer;

        if (sourceUrl == null || sourceUrl.isEmpty()) {
            return false;
        }

        try {
            URI uri = new URI(sourceUrl);
            String host = uri.getHost();
            if (host == null) {
                return false;
            }

            if ("*".equals(allowedOrigins)) {
                String requestHost = request.getServerName();
                return host.equals(requestHost) || host.equals("localhost") || host.equals("127.0.0.1");
            }

            Set<String> allowedHosts = getAllowedHosts();
            return allowedHosts.contains(host);
        } catch (Exception e) {
            logger.warn("CSRF Origin/Referer解析失败: {}", sourceUrl);
            return false;
        }
    }

    private Set<String> getAllowedHosts() {
        if (cachedAllowedHosts == null) {
            cachedAllowedHosts = Arrays.stream(allowedOrigins.split(","))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .map(s -> {
                        try {
                            return new URI(s).getHost();
                        } catch (Exception e) {
                            return s.replaceAll("^https?://", "").split(":")[0];
                        }
                    })
                    .collect(java.util.stream.Collectors.toSet());
        }
        return cachedAllowedHosts;
    }
}
