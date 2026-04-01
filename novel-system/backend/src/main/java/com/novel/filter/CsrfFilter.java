package com.novel.filter;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

@Component
@Order(2)
public class CsrfFilter extends OncePerRequestFilter {

    private static final List<String> SAFE_METHODS = Arrays.asList("GET", "HEAD", "OPTIONS");
    private static final String CSRF_HEADER = "X-CSRF-Token";
    private static final String CSRF_PARAM = "_csrf";
    private static final List<String> EXCLUDED_PATHS = List.of(
            "/users/login",
            "/users/register",
            "/users/password",
            "/users/me/profile",
            "/users/me/pen-name",
            "/users/me/wallet",
            "/users/me/favorites",
            "/users/me/history",
            "/users/me/purchases",
            "/users/me/notifications",
            "/users/me/recharges",
            "/admin/login",
            "/admin/",
            "/rating",
            "/authors/apply",
            "/authors/novels",
            "/authors/chapters",
            "/upload",
            "/comments"
    );

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        return EXCLUDED_PATHS.stream().anyMatch(path::contains);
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

        String paramToken = request.getParameter(CSRF_PARAM);
        if (paramToken != null && !paramToken.isEmpty()) {
            filterChain.doFilter(request, response);
            return;
        }

        String referer = request.getHeader("Referer");
        if (referer != null && !referer.isEmpty()) {
            String requestHost = request.getServerName();
            if (referer.contains(requestHost)) {
                filterChain.doFilter(request, response);
                return;
            }
        }

        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{\"code\":403,\"message\":\"CSRF验证失败\"}");
    }
}