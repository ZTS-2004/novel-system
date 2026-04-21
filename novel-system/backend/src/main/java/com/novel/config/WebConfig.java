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

    @Value("${upload.path:D:/code/novel-system/backend/uploads}")
    private String uploadPath;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/upload/**")
                .addResourceLocations("file:" + uploadPath + "/");
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(optionalJwtInterceptor)
                .addPathPatterns("/upload/**", "/novels/**", "/novels/*/chapters/**", "/notifications/**", "/news/**");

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
                        "/ai/chat",
                        "/ai/expand",
                        "/ai/config",
                        "/ai/config/default",
                        "/ai/config/default/{id}",
                        "/customer/quick-replies",
                        "/recommend/**",
                        "/recommendations/**",
                        "/error",
                        "/upload/**"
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
}