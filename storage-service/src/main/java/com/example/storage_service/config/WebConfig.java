package com.example.storage_service.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import java.nio.file.Paths;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Value("${storage.upload-dir}")
    private String uploadDir;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // Lấy đường dẫn thư mục cha (nơi chứa folder uploads)
        String userDir = System.getProperty("user.dir");
        // Phải có dấu / ở cuối uploadPath
        String uploadPath = "file:" + userDir + "/uploads/";

        // Chấp nhận tất cả các folder con (products, brands, categories)
        registry.addResourceHandler("/images/**")
                .addResourceLocations(uploadPath);

        System.out.println("===> Đang phục vụ ảnh từ: " + uploadPath);
    }
    
}