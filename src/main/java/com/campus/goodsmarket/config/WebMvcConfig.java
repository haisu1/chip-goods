package com.campus.goodsmarket.config;

import com.campus.goodsmarket.interceptor.LoginInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.io.File;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Autowired
    private LoginInterceptor loginInterceptor;

    @Value("${storage.local.path}")
    private String uploadPath;

    @Value("${storage.local.url-prefix}")
    private String urlPrefix;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        File dir = new File(uploadPath);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        String fullPath = dir.getAbsolutePath().replace("\\", "/") + "/";
        registry.addResourceHandler(urlPrefix + "**")
                .addResourceLocations("file:/" + fullPath);
        registry.addResourceHandler("/static/**")
                .addResourceLocations("classpath:/static/");
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(loginInterceptor)
                .addPathPatterns("/publish", "/my/**", "/order/**", "/message/**", "/api/order/**", "/api/message/**", "/api/goods/publish", "/api/goods/my", "/admin/**")
                .excludePathPatterns("/login", "/login/submit", "/register", "/register/submit", "/", "/goods/**", "/api/user/login", "/api/user/register", "/api/file/upload", "/static/**", "/uploads/**", "/swagger-ui.html", "/v2/api-docs", "/webjars/**", "/swagger-resources/**", "/h2-console/**");
    }
}
