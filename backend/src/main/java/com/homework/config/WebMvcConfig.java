package com.homework.config;

import com.homework.interceptor.LoginInterceptor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import javax.annotation.Resource;

/**
 * Web MVC 配置类
 * <p>
 * 负责配置 Spring MVC 的拦截器和静态资源映射：
 * 1. 注册登录拦截器（LoginInterceptor），对需要认证的接口进行 Token 校验
 * 2. 配置静态资源映射，将 /upload/** 路径映射到本地文件存储目录，
 *    使前端可以通过 URL 直接访问上传的文件（如作业附件、头像等）
 * </p>
 *
 * @author homework
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    /** 注入登录拦截器 */
    @Resource
    private LoginInterceptor loginInterceptor;

    /** 从配置文件读取文件上传根路径 */
    @Value("${file.upload-path}")
    private String uploadPath;

    /**
     * 注册拦截器
     * <p>
     * 将登录拦截器注册到拦截器链中，拦截所有请求路径（/**），
     * 同时排除不需要认证的路径：
     * - /api/auth/**：登录、注册等认证相关接口
     * - /api/file/download/**：文件下载接口（部分场景允许匿名下载）
     * - /upload/**：静态资源访问路径
     * - /error：Spring Boot 默认错误页面
     * </p>
     *
     * @param registry 拦截器注册器
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(loginInterceptor)
                .addPathPatterns("/**")                     // 拦截所有请求
                .excludePathPatterns(                        // 排除以下路径
                        "/api/auth/**",                      // 认证相关接口（登录、注册）
                        "/api/file/download/**",             // 文件下载接口
                        "/api/file/preview/**",              // 文件在线预览接口
                        "/upload/**",                        // 上传文件的静态资源访问
                        "/error"                             // Spring Boot 错误页面
                );
    }

    /**
     * 配置静态资源映射
     * <p>
     * 将 URL 路径 /upload/** 映射到本地文件系统的上传目录，
     * 使得前端可以通过类似 http://localhost:8888/upload/homework/20260328/xxx.pdf
     * 的 URL 直接访问上传的文件。
     * </p>
     * <p>
     * 注意：uploadPath 末尾必须带有路径分隔符（/），
     * file: 协议前缀表示映射到本地文件系统。
     * </p>
     *
     * @param registry 资源处理器注册器
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/upload/**")
                .addResourceLocations("file:" + uploadPath);
    }
}
