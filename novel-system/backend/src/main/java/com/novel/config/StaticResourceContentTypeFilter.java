package com.novel.config;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class StaticResourceContentTypeFilter implements Filter {

    private static final Logger log = LoggerFactory.getLogger(StaticResourceContentTypeFilter.class);

    @Value("${upload.path:D:/code/novel-system/backend/uploads}")
    private String uploadPath;

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        String uri = httpRequest.getRequestURI();

        if ((uri.startsWith("/api/upload/") || uri.startsWith("/upload/")) && !uri.contains("/admin/")) {
            String filename = extractFilename(uri);
            Path filePath = Paths.get(uploadPath, filename).toAbsolutePath().normalize();
            Path uploadBasePath = Paths.get(uploadPath).toAbsolutePath().normalize();

            if (filePath.startsWith(uploadBasePath) && Files.exists(filePath) && Files.isRegularFile(filePath)) {
                String contentType = getContentType(filename);
                httpResponse.setContentType(contentType);
                httpResponse.setHeader("Content-Length", String.valueOf(Files.size(filePath)));
                Files.copy(filePath, httpResponse.getOutputStream());
                return;
            }
        }

        chain.doFilter(request, response);
    }

    private String extractFilename(String uri) {
        if (uri.startsWith("/api/upload/")) {
            return uri.substring("/api/upload/".length());
        } else if (uri.startsWith("/upload/")) {
            return uri.substring("/upload/".length());
        }
        return uri;
    }

    private String getContentType(String filename) {
        if (filename.endsWith(".jpg") || filename.endsWith(".jpeg")) {
            return "image/jpeg";
        } else if (filename.endsWith(".png")) {
            return "image/png";
        } else if (filename.endsWith(".gif")) {
            return "image/gif";
        }
        return "application/octet-stream";
    }
}
