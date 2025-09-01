package com.datamonki.igris.microservices.sunny.controller; // Pacote do seu serviço principal/backend

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import com.datamonki.igris.academico.model.Disponibilidade;
import com.datamonki.igris.academico.model.Matriz;
import com.datamonki.igris.academico.model.Turma;
import com.datamonki.igris.academico.service.DisponibilidadeService;
import com.datamonki.igris.academico.service.MatrizService;
import com.datamonki.igris.academico.service.TurmaService;
import com.datamonki.igris.microservices.sunny.dto.GradeRequest;
import com.datamonki.igris.microservices.sunny.dto.GradeResponse;
import com.datamonki.igris.usuario.model.UsuarioDisciplina;
import com.datamonki.igris.usuario.service.UsuarioDisciplinaService;

@RestController
@RequestMapping("/igris-api")
public class GradeOrchestratorController { // Nome mais descritivo para a função de orquestrador

    private static final Logger logger = LoggerFactory.getLogger(GradeOrchestratorController.class);

	@Autowired
	private DisponibilidadeService disponibilidadeService;
	
    @Autowired
    private TurmaService turmaService;
    
    @Autowired
    private MatrizService matrizService;
    
    @Autowired
    private UsuarioDisciplinaService usuarioDisciplinaService;
	
    // 1. Injetando o RestTemplate para fazer chamadas HTTP
    private final RestTemplate restTemplate;

    // 2. Injetando a URL do microserviço a partir do application.properties
    // Isso permite que a URL seja configurada externamente (ex: pelo Docker
    // Compose)
    @Value("${microservice.sunny.url}")
    private String sunnyMicroserviceUrl;

    @Autowired
    public GradeOrchestratorController(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @PostMapping("/gerar-grade")
    public ResponseEntity<?> orchestrateGenerateGrade(@RequestBody GradeRequest request) {
        logger.info("API Principal recebeu requisição. Delegando para o microserviço Sunny em: {}",
                sunnyMicroserviceUrl);

                List<Disponibilidade> disponibilidades = disponibilidadeService.getAll();
                List<Turma> turmas = turmaService.getAll();
                List<Matriz> matrizes = matrizService.getAll();
                List<UsuarioDisciplina> usuarioDisciplina = usuarioDisciplinaService.getAll();
                
                GradeRequest gra = new GradeRequest(disponibilidades, matrizes, turmas, usuarioDisciplina, "teste");

        try {
            // 3. A chamada de REDE para o microserviço sunny acontece aqui
            // - O primeiro argumento é a URL do endpoint no outro serviço.
            // - O segundo é o corpo da requisição (o objeto GradeRequest).
            // - O terceiro é a classe esperada na resposta.
            GradeResponse bestGrade = restTemplate.postForObject(sunnyMicroserviceUrl, gra, GradeResponse.class);

            if (bestGrade == null) {
                logger.error("A resposta do microserviço Sunny foi nula.");
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .body("Erro ao processar a resposta do serviço de grade.");
            }

            // A lógica de log do resultado foi mantida, pois é útil para o orquestrador.
            logger.info("-------------------- RESUMO DA EXECUÇÃO (SUNNY) --------------------");
            logger.info("Tempo de execução: {} ms", bestGrade.tempoDeExecucaoMs());
            logger.info("Total de gerações executadas: {}", bestGrade.totalGeracoesExecutadas());
            logger.info("Pontuação inicial (geração 0): {}", bestGrade.pontuacaoInicial());
            logger.info("Melhor pontuação final (geração {}): {}", bestGrade.geracaoMelhorGrade(),
                    bestGrade.pontuacao());

            if (bestGrade.geracaoSolucaoSemErros() != -1) {
                logger.info("Primeira grade sem erros encontrada na geração: {}", bestGrade.geracaoSolucaoSemErros());
            } else {
                logger.warn("Nenhuma solução sem erros foi encontrada em {} gerações.",
                        bestGrade.totalGeracoesExecutadas());
            }

            logger.info("Resultado final: {} erro(s) e {} conflito(s).", bestGrade.qtdErros(),
                    bestGrade.conflitos().size());
            logger.info("--------------------------------------------------------------------");

            return ResponseEntity.ok(bestGrade);

            // 4. Tratamento de exceção específico para falhas de comunicação de rede.
            // Isso captura erros como 'Connection refused', timeouts, etc.
        } catch (RestClientException e) {
            logger.error("Erro ao tentar comunicar com o microserviço Sunny. O serviço pode estar indisponível.", e);
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body("O serviço de geração de grade está temporariamente indisponível.");
        }
    }
}