package com.campuscare.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Serves the frontend directory directly from Spring Boot.
 * Configurable via `FRONTEND_DIR` (defaults to `../frontend` locally, `/app/frontend` in Docker).
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final String frontendDirPath;

    public WebConfig(@Value("${campuscare.frontend.dir:../frontend}") String frontendDirPath) {
        this.frontendDirPath = frontendDirPath;
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        Path frontendDir = Paths.get(frontendDirPath).toAbsolutePath().normalize();
        String location = frontendDir.toUri().toString();
        if (!location.endsWith("/")) location += "/";

        registry.addResourceHandler("/**")
                .addResourceLocations(location, "classpath:/static/");
    }

    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
        registry.addViewController("/").setViewName("forward:/index.html");
    }
}
