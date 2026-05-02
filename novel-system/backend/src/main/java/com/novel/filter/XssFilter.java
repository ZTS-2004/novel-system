package com.novel.filter;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * XSS防护过滤器
 * 对请求参数进行HTML转义，防止跨站脚本攻击
 */
@Component
@Order(3)
public class XssFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        String contentType = httpRequest.getContentType();

        // 仅对表单数据和URL参数进行XSS过滤，JSON数据由@Valid处理
        if (contentType == null || contentType.contains("application/x-www-form-urlencoded")) {
            XssHttpServletRequestWrapper xssRequest = new XssHttpServletRequestWrapper(httpRequest);
            chain.doFilter(xssRequest, response);
        } else {
            chain.doFilter(request, response);
        }
    }

    /**
     * XSS请求包装器
     */
    private static class XssHttpServletRequestWrapper extends HttpServletRequestWrapper {

        public XssHttpServletRequestWrapper(HttpServletRequest request) {
            super(request);
        }

        @Override
        public String getParameter(String name) {
            String value = super.getParameter(name);
            return value != null ? cleanXss(value) : null;
        }

        @Override
        public String[] getParameterValues(String name) {
            String[] values = super.getParameterValues(name);
            if (values == null) {
                return null;
            }
            String[] cleaned = new String[values.length];
            for (int i = 0; i < values.length; i++) {
                cleaned[i] = cleanXss(values[i]);
            }
            return cleaned;
        }

        @Override
        public String getHeader(String name) {
            String value = super.getHeader(name);
            return value != null ? cleanXss(value) : null;
        }

        /**
         * 清理XSS攻击字符
         */
        private String cleanXss(String value) {
            if (value == null || value.isEmpty()) {
                return value;
            }
            // 移除script标签（支持多行匹配）
            value = value.replaceAll("(?is)<script.*?>.*?</script.*?>", "");
            // 移除javascript:协议
            value = value.replaceAll("(?i)javascript\\s*:", "");
            // 移除vbscript:协议
            value = value.replaceAll("(?i)vbscript\\s*:", "");
            // 移除on*事件处理器
            value = value.replaceAll("(?i)on\\w+\\s*=", "");
            // HTML转义
            value = value.replace("&", "&amp;");
            value = value.replace("<", "&lt;");
            value = value.replace(">", "&gt;");
            value = value.replace("\"", "&quot;");
            value = value.replace("'", "&#x27;");
            return value;
        }
    }
}
