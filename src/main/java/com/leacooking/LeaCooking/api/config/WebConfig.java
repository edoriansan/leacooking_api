package com.leacooking.LeaCooking.api.config;

import com.leacooking.LeaCooking.api.config.property.FileStorageProperty;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Path;

@Configuration
@RequiredArgsConstructor
public class WebConfig implements WebMvcConfigurer {

    private final FileStorageProperty fileStorageProperty;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String uploadDirLocation = Path.of(fileStorageProperty.getUploadDir())
                .toAbsolutePath()
                .normalize()
                .toUri()
                .toString();

        registry.addResourceHandler("/uploads/**")
                .addResourceLocations(uploadDirLocation);
    }
}
