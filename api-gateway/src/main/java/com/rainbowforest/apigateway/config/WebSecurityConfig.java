package com.rainbowforest.apigateway.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

import java.util.Arrays;

@Configuration
public class WebSecurityConfig extends WebSecurityConfigurerAdapter {

    @Override
    protected void configure(HttpSecurity http) throws Exception {
        http
            .cors().and() // Kích hoạt cấu hình CORS
            .csrf().disable()
            .authorizeRequests()
            .anyRequest().permitAll(); 
    }

    @Bean
    public CorsFilter corsFilter() {
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        CorsConfiguration config = new CorsConfiguration();
        
        // Cho phép gửi kèm Cookie hoặc thông tin xác thực nếu cần
        config.setAllowCredentials(true);
        
        // CHỈ ĐỊNH ĐÚNG địa chỉ Vue.js đang chạy
        config.setAllowedOrigins(Arrays.asList("http://localhost:5173"));
        
        // Cho phép tất cả các Header (Authorization, Content-Type, v.v.)
        config.setAllowedHeaders(Arrays.asList("*"));
        
        // Cho phép tất cả các phương thức (GET, POST, PUT, DELETE)
        config.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        
        source.registerCorsConfiguration("/**", config);
        return new CorsFilter(source);
    }
}