package com.datamonki.igris.microservices.sunny;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.reactive.function.client.WebClient;

import com.datamonki.igris.microservices.sunny.dto.GradeRequest;
import com.datamonki.igris.microservices.sunny.dto.GradeResponse;



@Service
public class SunnyClient {

    private final WebClient webClient;

    public SunnyClient(@Value("${SUNNY_SERVICE_URL}") String sunnyUrl)  {
        this.webClient = WebClient.builder()
                                  .baseUrl(sunnyUrl) // ex.: http://localhost:8081
                                  .build();
    }

    public GradeResponse gerarGrade(GradeRequest request) {
        return webClient.post()
                        .uri("/sunny") // caminho do endpoint do Sunny
                        .bodyValue(request) // envia o DTO completo
                        .retrieve()
                        .bodyToMono(GradeResponse.class)
                        .block(); // bloqueia até receber resposta
    }
    

    // Novo método para acessar /home do Sunny
    public String getHome() {
        return webClient.get()
                        .uri("/sunny") // endpoint home do Sunny
                        .retrieve()
                        .bodyToMono(String.class)
                        .block();
    }

}
