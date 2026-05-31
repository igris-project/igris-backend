package com.datamonki.igris.microservices.rocket;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import com.datamonki.igris.microservices.dto.GradeRequest;
import com.datamonki.igris.microservices.dto.GradeResponse;

@Service
public class RocketClient {
	private final WebClient webClient;

    public RocketClient(@Value("${ROCKET_SERVICE_URL}") String ironUrl)  {
        this.webClient = WebClient.builder()
                                  .baseUrl(ironUrl) // ex.: http://localhost:8090
                                  .build();
    }

    public GradeResponse gerarGrade(GradeRequest request) {
        return webClient.post()
                        .uri("/rocket/grade/gerar") // caminho do endpoint ROCKET
                        .bodyValue(request) // envia o DTO completo
                        .retrieve()
                        .bodyToMono(GradeResponse.class)
                        .block(); // bloqueia até receber resposta
    }
    

    // Novo método para acessar /home do ROCKET
    public String getHome() {
        return webClient.get()
                        .uri("/rocket") // endpoint home do ROCKET
                        .retrieve()
                        .bodyToMono(String.class)
                        .block();
    }

}
