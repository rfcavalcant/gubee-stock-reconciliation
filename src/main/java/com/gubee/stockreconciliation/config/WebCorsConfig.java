package com.gubee.stockreconciliation.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebCorsConfig {

    @Bean
    public WebMvcConfigurer webMvcConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                registry.addMapping("/events")
                        .allowedOrigins("http://localhost:4200")
                        .allowedMethods("POST", "OPTIONS")
                        .allowedHeaders("*");

                registry.addMapping("/stocks/**")
                        .allowedOrigins("http://localhost:4200")
                        .allowedMethods("GET", "OPTIONS")
                        .allowedHeaders("*");

                registry.addMapping("/inconsistencies")
                        .allowedOrigins("http://localhost:4200")
                        .allowedMethods("GET", "OPTIONS")
                        .allowedHeaders("*");
            }
        };
    }
}
