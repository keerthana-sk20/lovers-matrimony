package com.loversmatrimony.api.user;

import java.nio.file.Path;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class UploadResourceConfiguration implements WebMvcConfigurer {
    private final String resourceLocation;

    public UploadResourceConfiguration(@Value("${app.upload-dir}") String uploadDirectory) {
        String uri = Path.of(uploadDirectory).toAbsolutePath().normalize().toUri().toString();
        this.resourceLocation = uri.endsWith("/") ? uri : uri + "/";
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/uploads/**").addResourceLocations(resourceLocation);
    }
}
