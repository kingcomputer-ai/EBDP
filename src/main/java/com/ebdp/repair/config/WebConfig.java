package com.ebdp.repair.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.i18n.LocaleChangeInterceptor;
import org.springframework.web.servlet.i18n.SessionLocaleResolver;
import org.springframework.context.annotation.Bean;
import java.util.Locale;
import java.nio.file.Path;

/**
 * Exposes safely uploaded and generated media files from ./uploads/media/.
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Value("${app.media.storage-dir:uploads/media}")
    private String mediaStorageDir;

    @Value("${app.cors.allowed-origins:*}")
    private String allowedOrigins;

    @Bean
    public SessionLocaleResolver localeResolver() {
        SessionLocaleResolver resolver = new SessionLocaleResolver();
        resolver.setDefaultLocale(Locale.ENGLISH);
        return resolver;
    }

    @Bean
    public LocaleChangeInterceptor localeChangeInterceptor() {
        LocaleChangeInterceptor interceptor = new LocaleChangeInterceptor();
        interceptor.setParamName("lang");
        return interceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(localeChangeInterceptor()).addPathPatterns("/**");
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        String[] origins = java.util.Arrays.stream(allowedOrigins.split(","))
                .map(String::trim)
                .filter(s -> !s.isBlank())
                .toArray(String[]::new);
        if (origins.length == 0) {
            origins = new String[]{"*"};
        }
        registry.addMapping("/api/public/**")
                .allowedOriginPatterns(origins)
                .allowedMethods("GET", "OPTIONS")
                .maxAge(3600);
        registry.addMapping("/actuator/health/**")
                .allowedOriginPatterns(origins)
                .allowedMethods("GET", "OPTIONS")
                .maxAge(3600);
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String uploadPath = Path.of(mediaStorageDir).toAbsolutePath().normalize().toUri().toString();
        // Expose only supported public media formats. Private AI ownership metadata
        // stored beside generated images must never be served as a static resource.
        registry.addResourceHandler("/uploads/media/profile/**")
                .addResourceLocations(uploadPath + "profile/");
        registry.addResourceHandler("/uploads/media/ai/*.png", "/uploads/media/ai/*-animated.gif")
                .addResourceLocations(uploadPath + "ai/");
    }
}
