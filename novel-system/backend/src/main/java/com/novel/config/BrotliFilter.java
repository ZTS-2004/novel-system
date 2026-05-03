package com.novel.config;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Arrays;
import java.util.List;

@Component
public class BrotliFilter implements Filter {

    private final ResourceLoader resourceLoader;

    @Value("${frontend.dist-path}")
    private String distPath;

    private static final List<String> BROTLI_EXTENSIONS = Arrays.asList(".js", ".css", ".html", ".json", ".svg");

    public BrotliFilter(ResourceLoader resourceLoader) {
        this.resourceLoader = resourceLoader;
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        String acceptEncoding = httpRequest.getHeader("Accept-Encoding");
        String requestUri = httpRequest.getRequestURI();

        // 检查是否支持 Brotli 且请求的是可压缩资源
        if (acceptEncoding != null && acceptEncoding.contains("br") && isCompressible(requestUri)) {
            String brotliPath = requestUri + ".br";
            Resource brotliResource = resourceLoader.getResource("file:" + distPath + brotliPath);

            if (brotliResource.exists() && brotliResource.isReadable()) {
                httpResponse.setHeader("Content-Encoding", "br");
                httpResponse.setHeader("Content-Type", getContentType(requestUri));
                httpResponse.setHeader("Cache-Control", "public, max-age=31536000");

                try (InputStream is = brotliResource.getInputStream();
                     OutputStream os = httpResponse.getOutputStream()) {
                    byte[] buffer = new byte[8192];
                    int bytesRead;
                    while ((bytesRead = is.read(buffer)) != -1) {
                        os.write(buffer, 0, bytesRead);
                    }
                    os.flush();
                    return;
                }
            }
        }

        chain.doFilter(request, response);
    }

    private boolean isCompressible(String uri) {
        return BROTLI_EXTENSIONS.stream().anyMatch(uri::endsWith);
    }

    private String getContentType(String uri) {
        if (uri.endsWith(".js")) return "application/javascript";
        if (uri.endsWith(".css")) return "text/css";
        if (uri.endsWith(".html")) return "text/html";
        if (uri.endsWith(".json")) return "application/json";
        if (uri.endsWith(".svg")) return "image/svg+xml";
        return "application/octet-stream";
    }
}
