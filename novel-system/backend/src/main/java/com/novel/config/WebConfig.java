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
        // 可选JWT拦截器：允许未登录访问，但登录后会解析用户信息
        registry.addInterceptor(optionalJwtInterceptor)
                .addPathPatterns(
                        "/upload/**",
                        "/novels/**",
                        "/news/**",
                        "/notifications/**"
                );

        // 强制JWT拦截器：必须登录才能访问，排除公开接口
        registry.addInterceptor(jwtInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns(
                        // 认证相关
                        "/users/login",
                        "/users/register",
                        "/admin/login",
                        // 公开查询接口
                        "/novels/**",
                        "/search",
                        "/categories",
                        "/news/**",
                        "/notifications/**",
                        "/recommend/**",
                        "/recommendations/**",
                        // AI功能
                        "/ai/**",
                        // 客服快捷回复
                        "/customer/quick-replies",
                        // 系统接口
                        "/error",
                        // 上传文件
                        "/upload/**",
                        "/api/upload/**",
                        // 前端静态资源
                        "/*.html",
                        "/favicon.ico",
                        "/assets/**",
                        "/covers/**",
                        "/*.jpg",
                        "/*.png",
                        "/*.svg"
                );

        // 角色权限拦截器：校验用户角色权限
        registry.addInterceptor(roleInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns(
                        // 认证相关
                        "/users/login",
                        "/users/register",
                        "/admin/login",
                        // 公开查询接口
                        "/novels/**",
                        "/search",
                        "/categories",
                        // AI功能
                        "/ai/**",
                        // 系统接口
                        "/error"
                );
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 配置上传文件的静态资源映射
        String uploadLocation = uploadPath.endsWith("/") ? uploadPath : uploadPath + "/";
        // 由于 context-path 为 /api，/api/upload/** 会被 Spring 处理为 /upload/**
        // 因此这里只需要配置 /upload/** 映射即可
        registry.addResourceHandler("/upload/**")
                .addResourceLocations("file:" + uploadLocation);
    }
}
