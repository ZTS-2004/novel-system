package com.novel.filter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.novel.common.Result;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@Order(1)
public class PaginationValidationFilter extends OncePerRequestFilter {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();
    private static final int HTTP_BAD_REQUEST = 400;
    private static final int VALIDATION_ERROR_CODE = 422;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String pageParam = request.getParameter("page");
        String sizeParam = request.getParameter("size");

        if (pageParam != null || sizeParam != null) {
            try {
                int page = pageParam != null ? Integer.parseInt(pageParam) : 1;
                int size = sizeParam != null ? Integer.parseInt(sizeParam) : 20;

                if (page < 1 || size < 1 || size > 100) {
                    response.setStatus(HTTP_BAD_REQUEST);
                    response.setContentType("application/json;charset=UTF-8");
                    Result<?> result = Result.error(VALIDATION_ERROR_CODE, "分页参数无效：page>=1, 1<=size<=100");
                    response.getWriter().write(OBJECT_MAPPER.writeValueAsString(result));
                    return;
                }
            } catch (NumberFormatException e) {
                response.setStatus(HTTP_BAD_REQUEST);
                response.setContentType("application/json;charset=UTF-8");
                Result<?> result = Result.error(VALIDATION_ERROR_CODE, "分页参数必须为数字");
                response.getWriter().write(OBJECT_MAPPER.writeValueAsString(result));
                return;
            }
        }

        filterChain.doFilter(request, response);
    }
}
