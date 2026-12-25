package com.toymall.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.converter.StringHttpMessageConverter;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Configuration
@RequiredArgsConstructor
public class WebConfig implements WebMvcConfigurer {

    private final JwtInterceptor jwtInterceptor;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String userDir = System.getProperty("user.dir").replace("\\", "/");
        String uploadPath = "file:" + userDir + "/uploads/";
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations(uploadPath);
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(jwtInterceptor)
                .addPathPatterns("/api/**")
                .excludePathPatterns(
                        "/api/auth/login",
                        "/api/auth/register",
                        "/api/admin/auth/login",
                        "/api/seller/auth/login",
                        "/api/upload",
                        "/api/products",
                        "/api/products/*",
                        "/api/products/hot",
                        "/api/products/new",
                        "/api/products/recommend",
                        "/api/categories",
                        "/api/categories/tree",
                        "/api/categories/children/*",
                        "/api/banners",
                        "/api/favorite/check",
                        "/api/sellers",
                        "/api/sellers/*",
                        "/api/sellers/*/products",
                        "/api/seller-applications",
                        "/api/seller-applications/my",
                        "/api/seller-applications/status/*",
                        "/api/warehouses",
                        "/api/warehouses/*",
                        "/api/ai/search",
                        "/api/ai/image-search",
                        "/api/ai/capabilities",
                        "/api/ai/chat",
                        "/api/ai/chat/status"
                );
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOriginPatterns("*")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true)
                .maxAge(3600);
    }

    @Override
    public void configureMessageConverters(List<HttpMessageConverter<?>> converters) {
        StringHttpMessageConverter stringConverter = new StringHttpMessageConverter(StandardCharsets.UTF_8);
        converters.add(0, stringConverter);
    }
}
