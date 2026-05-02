package com.novel.config;

import com.novel.security.JwtInterceptor;
import com.novel.security.OptionalJwtInterceptor;
import com.novel.security.RoleInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Autowired
    private JwtInterceptor jwtInterceptor;

    @Autowired
    private OptionalJwtInterceptor optionalJwtInterceptor;

    @Autowired
    private RoleInterceptor roleInterceptor;

    @Value("${upload.path}")
    private String uploadPath;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(optionalJwtInterceptor)
                .addPathPatterns("/upload/**", "/novels/**", "/novels/*/chapters/**", "/notifications/**", "/news/**", "/users/me/notifications/**");

        registry.addInterceptor(jwtInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns(
                        "/users/login",
                        "/users/register",
                        "/admin/login",
                        "/novels/**",
                        "/search",
                        "/categories",
                        "/news/**",
                        "/notifications/**",
                        "/users/me/notifications/**",
                        "/ai/chat",
                        "/ai/expand",
                        "/ai/config",
                        "/ai/config/default",
                        "/ai/config/default/{id}",
                        "/customer/quick-replies",
                        "/recommend/**",
                        "/recommendations/**",
                        "/error",
                        "/upload/**",
                        "/api/upload/**"
                );

        registry.addInterceptor(roleInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns(
                        "/users/login",
                        "/users/register",
                        "/admin/login",
                        "/novels/**",
                        "/search",
                        "/categories",
                        "/ai/**",
                        "/error"
                );
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 配置上传文件的静态资源映射
        // 将 /api/upload/** 请求映射到本地文件系统
        String uploadLocation = uploadPath.endsWith("/") ? uploadPath : uploadPath + "/";
        registry.addResourceHandler("/api/upload/**")
                .addResourceLocations("file:" + uploadLocation);
    }
}
