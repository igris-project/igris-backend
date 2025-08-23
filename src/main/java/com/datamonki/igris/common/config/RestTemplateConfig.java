package com.datamonki.igris.common.config; // Ou onde você preferir

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;
import org.springframework.boot.web.client.RestTemplateBuilder;
import java.time.Duration;

@Configuration
public class RestTemplateConfig {

    @Bean
    public RestTemplate restTemplate(RestTemplateBuilder builder) {
        return builder
                .setConnectTimeout(Duration.ofSeconds(20)) // Tempo máximo para estabelecer a conexão TCP (ex: 5 segundos)
                .setReadTimeout(Duration.ofSeconds(30))  // Tempo máximo para ler a resposta após a conexão ser estabelecida (ex: 30 segundos)
                .build();
    }
}