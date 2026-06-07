package com.datamonki.igris.microservices.morpheus;

import java.time.Duration;
import java.util.concurrent.TimeUnit;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import com.datamonki.igris.microservices.dto.GradeRequest;
import com.datamonki.igris.microservices.dto.GradeResponse;

import io.netty.channel.ChannelOption;
import io.netty.handler.timeout.ReadTimeoutHandler;
import io.netty.handler.timeout.WriteTimeoutHandler;
import reactor.netty.http.client.HttpClient;

@Service
public class MorpheusClient {

    private final WebClient webClient;
    private final Integer readTimeoutMinutes;

    public MorpheusClient(
            @Value("${MORPHEUS_SERVICE_URL}") String morpheusUrl,
            @Value("${MICROSERVICE_CONNECT_TIMEOUT_MS:10000}") Integer connectTimeoutMs,
            @Value("${MICROSERVICE_READ_TIMEOUT_MINUTES:10}") Integer readTimeoutMinutes,
            @Value("${MICROSERVICE_MAX_IN_MEMORY_SIZE_MB:10}") Integer maxInMemorySizeMb
    ) {
        this.readTimeoutMinutes = readTimeoutMinutes;

        HttpClient httpClient = HttpClient.create()
                .option(ChannelOption.CONNECT_TIMEOUT_MILLIS, connectTimeoutMs)
                .responseTimeout(Duration.ofMinutes(readTimeoutMinutes))
                .doOnConnected(conn -> conn
                        .addHandlerLast(new ReadTimeoutHandler(readTimeoutMinutes, TimeUnit.MINUTES))
                        .addHandlerLast(new WriteTimeoutHandler(readTimeoutMinutes, TimeUnit.MINUTES))
                );

        this.webClient = WebClient.builder()
                .baseUrl(morpheusUrl)
                .clientConnector(new ReactorClientHttpConnector(httpClient))
                .codecs(configurer -> configurer.defaultCodecs()
                        .maxInMemorySize(maxInMemorySizeMb * 1024 * 1024))
                .build();
    }

    public GradeResponse gerarGrade(GradeRequest request) {
        return webClient.post()
                .uri("/morpheus/grade/gerar")
                .bodyValue(request)
                .retrieve()
                .bodyToMono(GradeResponse.class)
                .block(Duration.ofMinutes(readTimeoutMinutes));
    }

    public String getHome() {
        return webClient.get()
                .uri("/morpheus")
                .retrieve()
                .bodyToMono(String.class)
                .block(Duration.ofSeconds(30));
    }
}
