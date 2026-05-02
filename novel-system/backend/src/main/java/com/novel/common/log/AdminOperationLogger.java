package com.novel.common.log;

import com.novel.entity.OperationLog;
import com.novel.mapper.OperationLogMapper;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Component
public class AdminOperationLogger {

    private static final Logger log = LoggerFactory.getLogger(AdminOperationLogger.class);

    @Autowired
    private OperationLogMapper operationLogMapper;

    public void logOperation(Long operatorId, String operatorName, String operatorRole,
                            String action, String targetType, Long targetId,
                            String detail, Integer status, String errorMessage) {
        try {
            OperationLog operationLog = new OperationLog();
            operationLog.setOperatorId(operatorId);
            operationLog.setOperatorName(operatorName);
            operationLog.setOperatorRole(operatorRole);
            operationLog.setAction(action);
            operationLog.setTargetType(targetType);
            operationLog.setTargetId(targetId);
            operationLog.setDetail(detail);
            operationLog.setStatus(status);
            operationLog.setErrorMessage(errorMessage);
            operationLog.setCreateTime(java.time.LocalDateTime.now());

            // 通过RequestContextHolder获取当前请求
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                HttpServletRequest request = attributes.getRequest();
                operationLog.setIp(getClientIp(request));
                operationLog.setUserAgent(request.getHeader("User-Agent"));
            }

            operationLogMapper.insert(operationLog);
        } catch (Exception e) {
            log.error("记录操作日志失败: operatorId={}, action={}, error={}", operatorId, action, e.getMessage());
        }
    }

    public void logSuccess(Long operatorId, String operatorName, String operatorRole,
                          String action, String targetType, Long targetId, String detail) {
        log.info("[管理员操作] 操作成功 | 操作人:{} | 操作:{} | 目标:{}:{} | 详情:{}",
                operatorName, action, targetType, targetId, detail);
        logOperation(operatorId, operatorName, operatorRole, action, targetType, targetId, detail, 1, null);
    }

    public void logFail(Long operatorId, String operatorName, String operatorRole,
                        String action, String targetType, Long targetId, String errorMessage) {
        log.warn("[管理员操作] 操作失败 | 操作人:{} | 操作:{} | 目标:{}:{} | 错误:{}",
                operatorName, action, targetType, targetId, errorMessage);
        logOperation(operatorId, operatorName, operatorRole, action, targetType, targetId, null, 0, errorMessage);
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }
}
