package com.novel.security;

import com.novel.common.Constants;
import com.novel.common.enums.ErrorCode;
import com.novel.exception.BizException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;

@Slf4j
@Component
public class RoleInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if (request.getMethod().equals("OPTIONS")) {
            return true;
        }

        String path = request.getRequestURI();
        String role = (String) request.getAttribute("role");

        if (path.startsWith("/api/author") || path.startsWith("/api/authors")) {
            if (path.equals("/api/author/apply") || path.equals("/api/author/apply/status")
                    || path.equals("/api/authors/apply") || path.equals("/api/authors/apply/status")) {
                return true;
            }
            if (!Constants.ROLE_AUTHOR.equals(role) && !Constants.ROLE_ADMIN.equals(role)) {
                throw new BizException(ErrorCode.FORBIDDEN);
            }
        }

        // 修复：同时匹配 /api/admin 和 /admin 开头的路径，精确排除登录接口
        if ((path.startsWith("/api/admin") || path.startsWith("/admin")) && !path.endsWith("/login")) {
            if (!Constants.ROLE_ADMIN.equals(role)) {
                throw new BizException(ErrorCode.FORBIDDEN);
            }
        }

        if (path.startsWith("/ai/config")) {
            String method = request.getMethod();
            if (!"GET".equalsIgnoreCase(method)) {
                if (!Constants.ROLE_ADMIN.equals(role)) {
                    throw new BizException(ErrorCode.FORBIDDEN);
                }
            }
        }

        return true;
    }
}