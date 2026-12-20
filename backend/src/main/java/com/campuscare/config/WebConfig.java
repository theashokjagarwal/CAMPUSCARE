package com.campuscare.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Serves the sibling ../frontend folder directly from Spring Boot so running
 * `mvn spring-boot:run` starts the full website at http://localhost:8080/
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        Path frontendDir = Paths.get("../frontend").toAbsolutePath().normalize();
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
