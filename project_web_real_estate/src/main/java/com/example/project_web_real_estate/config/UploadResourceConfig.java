package com.example.project_web_real_estate.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;


@Configuration
public class UploadResourceConfig implements WebMvcConfigurer {
    private final Path uploadRoot;

    public UploadResourceConfig(@Value("${app.upload.real-estate-images:uploads/real-estates}") String uploadDir) {
        this.uploadRoot = Path.of(uploadDir).toAbsolutePath().normalize();
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        try {
            Files.createDirectories(uploadRoot);
        } catch (IOException e) {
            throw new IllegalStateException("Không tạo được thư mục lưu ảnh: " + uploadRoot, e);
        }
        String location = uploadRoot.toUri().toString();
        if (!location.endsWith("/")) {
            location += "/";
        }
        registry.addResourceHandler("/uploads/real-estates/**").addResourceLocations(location);
    }
}
