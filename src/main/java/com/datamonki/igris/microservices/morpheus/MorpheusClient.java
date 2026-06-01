package com.datamonki.igris.microservices.morpheus;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import com.datamonki.igris.microservices.dto.GradeRequest;
import com.datamonki.igris.microservices.dto.GradeResponse;

@Service
public class MorpheusClient {

    private final WebClient webClient;

    public MorpheusClient(@Value("${MORPHEUS_SERVICE_URL}") String morpheusUrl) {
        this.webClient = WebClient.builder()
                                  .baseUrl(morpheusUrl) // ex.: http://morpheus:8000
                                  .build();
    }

    public GradeResponse gerarGrade(GradeRequest request) {
        return webClient.post()
                        .uri("/morpheus/grade/gerar") // caminho do endpoint morpheus
                        .bodyValue(request) // envia o DTO completo
                        .retrieve()
                        .bodyToMono(GradeResponse.class)
                        .block(); // bloqueia até receber resposta
    }
    

    // Novo método para acessar /home do morpheus
    public String getHome() {
        return webClient.get()
                        .uri("/morpheus") // endpoint home do morpheus
                        .retrieve()
                        .bodyToMono(String.class)
                        .block();
    }

}