package com.datamonki.igris.common.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.lang.NonNull;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class ConfiguracoesCors {

        private String URL_FRONT = System.getenv("URL_FRONT");

    @Bean
    public WebMvcConfigurer corsConfigurer() {
        if (URL_FRONT == null || URL_FRONT.isEmpty()) {
            URL_FRONT = "http://127.0.0.1:3000"; // Valor padrão se a variável de ambiente não estiver definida
        }

        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(@NonNull CorsRegistry registry) {
                registry.addMapping("/api/**") // Configura todos os endpoints que começam com /api/
                        .allowedOrigins(URL_FRONT) // Permite a origem do React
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
