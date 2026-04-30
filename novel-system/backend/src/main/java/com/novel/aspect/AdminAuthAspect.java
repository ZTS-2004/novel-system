package com.novel.aspect;

import com.novel.annotation.RequireAdmin;
import com.novel.common.enums.ErrorCode;
import com.novel.common.enums.RoleEnum;
import com.novel.exception.BizException;
import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * 管理员权限校验切面
 * 拦截带有 @RequireAdmin 注解的方法，校验当前用户是否具有管理员权限
 */
@Aspect
@Component
public class AdminAuthAspect {

    /**
     * 环绕通知：拦截带有 @RequireAdmin 注解的方法
     *
     * @param joinPoint 连接点
     * @return 方法执行结果
     * @throws Throwable 异常
     */
    @Around("@annotation(requireAdmin)")
    public Object checkAdmin(ProceedingJoinPoint joinPoint, RequireAdmin requireAdmin) throws Throwable {
        // 获取当前请求
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder
                .getRequestAttributes();
        if (attributes == null) {
            throw new BizException(ErrorCode.UNAUTHORIZED);
        }

        HttpServletRequest request = attributes.getRequest();

        // 获取当前用户角色
        Object roleObj = request.getAttribute("role");
        if (roleObj == null) {
            throw new BizException(ErrorCode.UNAUTHORIZED);
        }

        // 校验是否为管理员
        int role;
        if (roleObj instanceof String) {
            String roleStr = (String) roleObj;
            if ("ADMIN".equals(roleStr)) {
                role = RoleEnum.ADMIN.getValue();
            } else if ("AUTHOR".equals(roleStr)) {
                role = RoleEnum.AUTHOR.getValue();
            } else {
                role = RoleEnum.USER.getValue();
            }
        } else {
            role = (Integer) roleObj;
        }
        if (role != RoleEnum.ADMIN.getValue()) {
            throw new BizException(ErrorCode.FORBIDDEN);
        }

        // 放行
        return joinPoint.proceed();
    }
}
