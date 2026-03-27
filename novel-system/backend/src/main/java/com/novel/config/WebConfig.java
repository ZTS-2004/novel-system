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

    @Value("${upload.path:C:/upload}")
    private String uploadPath;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/upload/**")
                .addResourceLocations("file:" + uploadPath + "/");
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(optionalJwtInterceptor)
                .addPathPatterns("/novels/**", "/novels/*/chapters/**");

        registry.addInterceptor(jwtInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns(
                        "/users/login",
                        "/users/register",
                        "/admin/login",
                        "/novels",
                        "/novels/*/chapters",
                        "/novels/*/chapters/**",
                        "/search",
                        "/categories",
                        "/ai/**",
                        "/upload/**",
                        "/error"
                );

        registry.addInterceptor(roleInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns(
                        "/users/login",
                        "/users/register",
                        "/users/me/**",
                        "/admin/login",
                        "/novels/**",
                        "/novels/*/chapters/**",
                        "/search",
                        "/categories",
                        "/ai/**",
                        "/upload/**",
                        "/error"
                );
    }
}