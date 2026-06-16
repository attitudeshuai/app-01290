package com.notebook.config;

import com.notebook.interceptor.AuthInterceptor;
import com.notebook.interceptor.RoleInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web MVC配置
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Autowired
    private AuthInterceptor authInterceptor;

    @Autowired
    private RoleInterceptor roleInterceptor;

    @Value("${file.upload-path}")
    private String uploadPath;

    /**
     * 配置拦截器
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 认证拦截器
        registry.addInterceptor(authInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns(
                        "/auth/login",
                        "/auth/register",
                        "/common/roles",
                        "/common/departments",
                        "/common/department/*/classes",
                        "/common/classes",
                        "/common/features",
                        "/common/feature/**",
                        "/common/download/**",
                        "/uploads/**",
                        "/error"
                );

        // 角色权限拦截器
        registry.addInterceptor(roleInterceptor)
                .addPathPatterns("/admin/**", "/supervisor/**", "/teacher/**", "/student/**");
    }

    /**
     * 配置跨域
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOrigins("*")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .maxAge(3600);
    }

    /**
     * 配置静态资源映射
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 确保路径是绝对路径
        String absolutePath = uploadPath;
        if (!uploadPath.startsWith("/") && !uploadPath.contains(":")) {
            // 相对路径转绝对路径
            absolutePath = System.getProperty("user.dir") + "/" + uploadPath;
        }
        // 确保路径以/结尾
        if (!absolutePath.endsWith("/")) {
            absolutePath = absolutePath + "/";
        }
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:" + absolutePath);
    }
}
