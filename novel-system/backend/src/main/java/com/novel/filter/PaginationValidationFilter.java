package com.novel.filter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.novel.common.Result;
import com.novel.common.ValidationUtil;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
@Order(1)
public class PaginationValidationFilter implements Filter {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        String pageParam = httpRequest.getParameter("page");
        String sizeParam = httpRequest.getParameter("size");

        if (pageParam != null || sizeParam != null) {
            try {
                int page = pageParam != null ? Integer.parseInt(pageParam) : 1;
                int size = sizeParam != null ? Integer.parseInt(sizeParam) : 20;

                if (page < 1 || size < 1 || size > 100) {
                    HttpServletResponse httpResponse = (HttpServletResponse) response;
                    httpResponse.setStatus(400);
                    httpResponse.setContentType("application/json;charset=UTF-8");
                    Result<?> result = Result.error(422, "分页参数无效：page>=1, 1<=size<=100");
                    httpResponse.getWriter().write(objectMapper.writeValueAsString(result));
                    return;
                }
            } catch (NumberFormatException e) {
                HttpServletResponse httpResponse = (HttpServletResponse) response;
                httpResponse.setStatus(400);
                httpResponse.setContentType("application/json;charset=UTF-8");
                Result<?> result = Result.error(422, "分页参数必须为数字");
                httpResponse.getWriter().write(objectMapper.writeValueAsString(result));
                return;
            }
        }

        chain.doFilter(request, response);
    }
}
