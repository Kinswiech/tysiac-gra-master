package com.tysiac.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

//CORS: frontend (Vite na :5173 albo nginx w Dockerze) może wołać API pod /api/**. Dozwolone adresy ustawia tysiac.cors.allowed-origins.
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Value("${tysiac.cors.allowed-origins}")
    private String[] allowedOrigins;

    //Zezwala na zapytania z adresów frontendu do /api/**.
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        //frontend React (Vite: 5173) łączy się z API
        registry.addMapping("/api/**")
                .allowedOrigins(allowedOrigins)
                .allowedMethods("GET", "POST", "PUT", "DELETE");
    }
}
