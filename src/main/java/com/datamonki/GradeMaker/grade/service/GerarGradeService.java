package com.datamonki.GradeMaker.grade.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import com.datamonki.GradeMaker.academico.model.Disponibilidade;
import com.datamonki.GradeMaker.academico.model.Matriz;
import com.datamonki.GradeMaker.academico.repository.DisponibilidadeRepository;
import com.datamonki.GradeMaker.academico.repository.MatrizRepository;
import com.datamonki.GradeMaker.common.response.ApiResponse;
import com.datamonki.GradeMaker.grade.dto.GradeGeradaDto;


@Service
public class GerarGradeService {
	
	private WebClient webClient;
	@Autowired
	private MatrizRepository matrizRepository;
	@Autowired
	private DisponibilidadeRepository disponibilidadeRepository;
	
    // Construtor para injetar WebClient
    public GerarGradeService(WebClient.Builder webClientBuilder) {
        this.webClient = webClientBuilder.baseUrl("http://127.0.0.1:8000/api/").build();
    }
	
	public ResponseEntity<ApiResponse> getByGradeGenV2(){
	    List<Matriz> matrizes = matrizRepository.findAll();
	    List<Disponibilidade> disponibilidades = disponibilidadeRepository.findAll();

	    // Criar um mapa para enviar os dois objetos juntos no body
	    Map<String, Object> requestBody = new HashMap<>();
	    requestBody.put("matrizes", matrizes);
	    requestBody.put("disponibilidades", disponibilidades);

	    // Fazer a requisição POST corretamente
	    GradeGeradaDto retorno = webClient.post()
	            .uri("/v2/gerar-grade/") 
	            .bodyValue(requestBody)  // Enviar o JSON correto
	            .retrieve()
	            .bodyToMono(GradeGeradaDto.class) 
	            .block(); 
	    return ResponseEntity.ok(new ApiResponse("Retorno", retorno));
	}
	
	public ResponseEntity<ApiResponse> getByGradeGenV3(){
	    List<Matriz> matrizes = matrizRepository.findAll();
	    List<Disponibilidade> disponibilidades = disponibilidadeRepository.findAll();

	    // Criar um mapa para enviar os dois objetos juntos no body
	    Map<String, Object> requestBody = new HashMap<>();
	    requestBody.put("matrizes", matrizes);
	    requestBody.put("disponibilidades", disponibilidades);

	    // Fazer a requisição POST corretamente
	    GradeGeradaDto retorno = webClient.post()
	            .uri("/v3/gerar-grade/") 
	            .bodyValue(requestBody)  // Enviar o JSON correto
	            .retrieve()
	            .bodyToMono(GradeGeradaDto.class) 
	            .block(); 
	    return ResponseEntity.ok(new ApiResponse("Retorno", retorno));
	}
	
}
