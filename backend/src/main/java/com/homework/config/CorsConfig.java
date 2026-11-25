package com.homework.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 跨域资源共享（CORS）配置类
 * <p>
 * 由于前后端分离架构中，前端（Vue）和后端（Spring Boot）运行在不同的端口上，
 * 浏览器的同源策略会阻止跨域请求。此配置类通过实现 WebMvcConfigurer 接口，
 * 注册全局的 CORS 映射规则，允许前端应用跨域访问后端 API。
 * </p>
 * <p>
 * 配置说明：
 * - allowedOrigins: 允许的前端源地址（开发环境为 localhost:5185）
 * - allowedMethods: 允许所有 HTTP 方法（GET、POST、PUT、DELETE 等）
 * - allowedHeaders: 允许所有请求头（包括自定义的 Authorization 头）
 * - allowCredentials: 允许携带凭证（Cookie、Authorization 头等）
 * - maxAge: 预检请求（OPTIONS）的缓存时间，减少预检请求次数
 * </p>
 *
 * @author homework
 */
@Configuration
public class CorsConfig implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")                          // 对所有路径生效
                .allowedOrigins("http://localhost:5185")     // 允许前端开发服务器的源地址
                .allowedMethods("*")                         // 允许所有 HTTP 方法
                .allowedHeaders("*")                         // 允许所有请求头
                .allowCredentials(true)                      // 允许携带认证信息（Cookie、Token 等）
                .maxAge(3600);                               // 预检请求缓存 1 小时（3600 秒）
    }
}
