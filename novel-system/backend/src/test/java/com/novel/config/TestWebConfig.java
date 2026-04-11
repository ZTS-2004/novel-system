package com.novel.config;

import com.novel.security.JwtInterceptor;
import com.novel.security.OptionalJwtInterceptor;
import com.novel.security.RoleInterceptor;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@TestConfiguration
public class TestWebConfig {

    @MockBean
    private JwtInterceptor jwtInterceptor;

    @MockBean
    private OptionalJwtInterceptor optionalJwtInterceptor;

    @MockBean
    private RoleInterceptor roleInterceptor;

    @Bean
    @Primary
    public WebMvcConfigurer testWebMvcConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addInterceptors(InterceptorRegistry registry) {
            }
        };
    }
}