package com.datamonki.igris.common.setting;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.lang.NonNull;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class ConfiguracoesCors {

        private String FRONTEND_URL = System.getenv("FRONTEND_URL");

    @Bean
    public WebMvcConfigurer corsConfigurer() {
        if (FRONTEND_URL == null || FRONTEND_URL.isEmpty()) {
            FRONTEND_URL = "http://127.0.0.1:3000"; // Valor padrão se a variável de ambiente não estiver definida
        }

        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(@NonNull CorsRegistry registry) {
                registry.addMapping("/api/**") // Configura todos os endpoints que começam com /api/
                        .allowedOrigins(FRONTEND_URL) // Permite a origem do React
                        .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS") // Métodos permitidos
                        .allowedHeaders("*") // Permite todos os cabeçalhos
                        .exposedHeaders("Set-Cookie") // Expõe o cabeçalho "Set-Cookie" ao cliente
                        .allowCredentials(true); // Permite o envio de cookies
            }

        };
    }

    @Bean
    public WebMvcConfigurer corsConfigurer2() {
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(@NonNull CorsRegistry registry) {
                registry.addMapping("/api/**") // Configura todos os endpoints que começam com /api/
                        .allowedOrigins("http://localhost:5173") // Permite a origem do React 
                        .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS") // Métodos permitidos
                        .allowedHeaders("*") // Permite todos os cabeçalhos
                        .exposedHeaders("Set-Cookie") // Expõe o cabeçalho "Set-Cookie" ao cliente
                        .allowCredentials(true); // Permite o envio de cookies
            }

        };
    }
}
