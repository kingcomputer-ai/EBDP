package com.ebdp.repair.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import java.nio.file.Path;

/**
 * Exposes safely uploaded and generated media files from ./uploads/media/.
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String uploadPath = Path.of("uploads", "media").toAbsolutePath().toUri().toString();
        registry.addResourceHandler("/uploads/media/**")
                .addResourceLocations(uploadPath);
    }
}
