package com.zhn.zhnblog.config;

import com.zhn.zhnblog.common.interceptor.JwtInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web MVC 配置类
 */
@Configuration // 添加@Configuration注解
public class WebMVCConfig implements WebMvcConfigurer {

    // 注入JwtInterceptor Bean
    @Autowired
    private JwtInterceptor jwtInterceptor;

    // 添加自定义拦截器
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(jwtInterceptor)
                .addPathPatterns("/**") // 拦截所有请求
                .excludePathPatterns(
                        "/auth/login",    // 登录接口
                        "/auth/register", // 注册接口
                        "/auth/logout",   // 登出接口
                        "/swagger-ui/**", // Swagger UI
                        "/v3/api-docs/**", // OpenAPI文档
                        "/static/**",      // 静态资源
                        "/statistics/public",    // 公共接口
                        "/avatars/**"   // 放行静态资源
                );
    }

    // 配置静态资源映射（使图片可访问）
    @Autowired
    private UploadProperties uploadProperties;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 将访问路径 /avatars/** 映射到本地目录 file:/uploads/avatars/
        registry.addResourceHandler(uploadProperties.getAccessPath() + "**")
                .addResourceLocations("file:" + uploadProperties.getPath());
    }
}