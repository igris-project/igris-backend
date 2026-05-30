package com.datamonki.igris.microservices.iron;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import com.datamonki.igris.microservices.dto.GradeRequest;
import com.datamonki.igris.microservices.dto.GradeResponse;

@Service
public class IronClient {

    private final WebClient webClient;

    public IronClient(@Value("${IRON_SERVICE_URL}") String ironUrl)  {
        this.webClient = WebClient.builder()
                                  .baseUrl(ironUrl) // ex.: http://localhost:8081
                                  .build();
    }

    public GradeResponse gerarGrade(GradeRequest request) {
        return webClient.post()
                        .uri("/iron/grade/gerar") // caminho do endpoint iron
                        .bodyValue(request) // envia o DTO completo
                        .retrieve()
                        .bodyToMono(GradeResponse.class)
                        .block(); // bloqueia até receber resposta
    }
    

    // Novo método para acessar /home do iron
    public String getHome() {
        return webClient.get()
                        .uri("/iron") // endpoint home do iron
                        .retrieve()
                        .bodyToMono(String.class)
                        .block();
    }

}
