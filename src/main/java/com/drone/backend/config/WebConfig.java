package com.drone.backend.config;// WebConfig.java
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {
    @Value("${app.video.storage-dir}")
    private String storageDir;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // http://<host[:port]>/media/<파일명> 으로 접근
        registry.addResourceHandler("/media/**")
                .addResourceLocations("file:" + storageDir + "/")
                .setCachePeriod(3600);
    }
}