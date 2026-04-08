package com.novel.security;

import com.novel.common.Constants;
import com.novel.entity.User;
import com.novel.exception.BizException;
import com.novel.mapper.UserMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class JwtInterceptor implements HandlerInterceptor {

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private UserMapper userMapper;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if (request.getMethod().equals("OPTIONS")) {
            return true;
        }

        String token = request.getHeader(Constants.JWT_HEADER);

        if (!StringUtils.hasText(token)) {
            throw new BizException(401, "未登录");
        }

        if (token.startsWith(Constants.JWT_PREFIX)) {
            token = token.substring(Constants.JWT_PREFIX.length());
        }

        if (jwtUtil.isTokenExpired(token)) {
            throw new BizException(401, "Token已过期");
        }

        Long userId = jwtUtil.getUserIdFromToken(token);

        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BizException(401, "用户不存在");
        }
        if (user.getStatus() != null && user.getStatus() == 0) {
            throw new BizException(403, "账号已被禁用");
        }

        request.setAttribute("userId", userId);
        String tokenRole = jwtUtil.getRoleFromToken(token);
        request.setAttribute("role", tokenRole);

        return true;
    }
}