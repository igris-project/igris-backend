package com.datamonki.igris.microservices.sunny;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal; // Importar
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.datamonki.igris.academico.model.Disponibilidade;
import com.datamonki.igris.academico.model.Matriz;
import com.datamonki.igris.academico.model.Turma;
import com.datamonki.igris.academico.repository.DisponibilidadeRepository;
import com.datamonki.igris.academico.repository.MatrizRepository;
import com.datamonki.igris.academico.repository.TurmaRepository;
import com.datamonki.igris.security.CustomUserDetailService;
import com.datamonki.igris.usuario.dto.UsuarioSecurityDto;
import com.datamonki.igris.usuario.model.UsuarioDisciplina;
import com.datamonki.igris.usuario.repository.UsuarioDisciplinaRepository;

import com.datamonki.igris.instituicao.service.CoordenacaoService;
import com.datamonki.igris.microservices.dto.GradeRequest;
import com.datamonki.igris.microservices.dto.GradeResponse;
import com.datamonki.igris.microservices.dto.ParametrosAlgoritmo;
import com.datamonki.igris.instituicao.model.Coordenacao;
import com.datamonki.igris.common.dynamicsetting.service.ConfigSistemaService;

@RestController
@RequestMapping("/sunny")
public class MainController {

	private static final Logger logger = LoggerFactory.getLogger(MainController.class);

	private final SunnyClient sunnyClient;

	@Autowired
	private DisponibilidadeRepository disponibilidadeRepository;
	@Autowired
	private MatrizRepository matrizRepository;
	@Autowired
	private TurmaRepository turmaRepository;
	@Autowired
	private UsuarioDisciplinaRepository usuarioDisciplinaRepository;
	
	@Autowired
    private CoordenacaoService coordenacaoService;
	
	@Autowired
	private ConfigSistemaService configSistemaService;

	public MainController(SunnyClient sunnyClient) {
		this.sunnyClient = sunnyClient;
	}

	/**
	 * Método privado para construir os parâmetros do algoritmo a partir das configurações do banco
	 */
	private ParametrosAlgoritmo obterParametrosAlgoritmo() {
		java.util.Map<String, String> configsSunny = configSistemaService.getByPrefixo("sunny.");
		
		ParametrosAlgoritmo parametros = new ParametrosAlgoritmo();
		parametros.setTamanhoPopulacao(
			configsSunny.containsKey("sunny.tamanho_populacao") ? 
			Integer.parseInt(configsSunny.get("sunny.tamanho_populacao")) : null
		);
		parametros.setNumeroGeracoes(
			configsSunny.containsKey("sunny.numero_geracoes") ? 
			Integer.parseInt(configsSunny.get("sunny.numero_geracoes")) : null
		);
		parametros.setTaxaCrossover(
			configsSunny.containsKey("sunny.taxa_crossover") ? 
			Double.parseDouble(configsSunny.get("sunny.taxa_crossover")) : null
		);
		parametros.setTaxaMutacao(
			configsSunny.containsKey("sunny.taxa_mutacao") ? 
			Double.parseDouble(configsSunny.get("sunny.taxa_mutacao")) : null
		);
		parametros.setTaxaElitismo(
			configsSunny.containsKey("sunny.taxa_elitismo") ? 
			Double.parseDouble(configsSunny.get("sunny.taxa_elitismo")) : null
		);
		parametros.setTamanhoTorneio(
			configsSunny.containsKey("sunny.tamanho_torneio") ? 
			Integer.parseInt(configsSunny.get("sunny.tamanho_torneio")) : null
		);
		parametros.setPenalidadeConflito(
			configsSunny.containsKey("sunny.penalidade_conflito") ? 
			Integer.parseInt(configsSunny.get("sunny.penalidade_conflito")) : null
		);
		parametros.setPontuacaoBase(
			configsSunny.containsKey("sunny.pontuacao_base") ? 
			Integer.parseInt(configsSunny.get("sunny.pontuacao_base")) : null
		);
		parametros.setBonusDiversidade(
			configsSunny.containsKey("sunny.bonus_diversidade") ? 
			Integer.parseInt(configsSunny.get("sunny.bonus_diversidade")) : null
		);
		
		return parametros;
	}

	/**
	 * Endpoint genérico para gerar grade, agora recebe ano/semestre.
	 * Assume que o usuário logado (qualquer perfil) quer gerar para sua própria instituição.
	 */
	@PostMapping("/gerar-grade/{ano}/{semestre}")
	public ResponseEntity<GradeResponse> gerarGrade(
			@PathVariable Integer ano, @PathVariable Integer semestre,
			@AuthenticationPrincipal UsuarioSecurityDto usuarioLogado) {
		
		GradeRequest request = new GradeRequest();
		
		request.setDisponibilidades(
				disponibilidadeRepository.findDisponibilidadeByAnoSemestreInstituicao(
						ano, semestre, usuarioLogado.getIdInstituicao()));
		
		request.setTurmas(turmaRepository.findAll()); 
		request.setMatrizes(matrizRepository.findAll());
		request.setUsuariosDisciplinas(usuarioDisciplinaRepository.findAll());
		request.setParametrosAlgoritmo(obterParametrosAlgoritmo());
		
		GradeResponse resposta = sunnyClient.gerarGrade(request);
		return ResponseEntity.ok(resposta);
	}

	/**
	 * Endpoint de Admin. Recebe todos os parâmetros, o que está correto.
	 * Apenas adiciona o @AuthenticationPrincipal.
	 */
	@PreAuthorize("hasAnyAuthority('ACESSO_INSTITUICAO')")
	@PostMapping("/gerar-grade/admin/{ano}/{semestre}/{idInstituicao}")
	public ResponseEntity<GradeResponse> gerarGradeAdmin(
			@PathVariable Integer ano, @PathVariable Integer semestre,
			@PathVariable Integer idInstituicao,
			@AuthenticationPrincipal UsuarioSecurityDto usuarioLogado) {
		
		GradeRequest request = new GradeRequest();
		
		request.setDisponibilidades(
				disponibilidadeRepository.findDisponibilidadeByAnoSemestreInstituicao(ano, semestre, idInstituicao));
		
		request.setTurmas(turmaRepository.findAll());
		request.setMatrizes(matrizRepository.findAll());
		request.setUsuariosDisciplinas(usuarioDisciplinaRepository.findAll());
		request.setParametrosAlgoritmo(obterParametrosAlgoritmo());
		
		GradeResponse resposta = sunnyClient.gerarGrade(request);
		return ResponseEntity.ok(resposta);
	}
 
	/**
	 * Endpoint de Coordenador. Agora busca dinamicamente os IDs de instituição
	 * e coordenação do usuário logado.
	 */
	@PreAuthorize("hasAnyAuthority('ACESSO_COORDENADOR')")
	@PostMapping("/gerar-grade/coordenador/{ano}/{semestre}")
	public ResponseEntity<GradeResponse> gerarGradeCoordenador(
			@PathVariable Integer ano, @PathVariable Integer semestre,
			@AuthenticationPrincipal UsuarioSecurityDto usuarioLogado) {
		
		GradeRequest request = new GradeRequest();
		
		Integer idInstituicao = usuarioLogado.getIdInstituicao();
        Long idUsuario = usuarioLogado.getId();
        
        Coordenacao coordenacao = coordenacaoService.getCoordenacaoByIdUsuarioAndInstituicao(idUsuario, idInstituicao);
        Integer idCoordenacao = coordenacao.getIdCoordenacao();
		
		List<Disponibilidade> disponibilidades = disponibilidadeRepository.findDisponibilidadeByAnoSemestreInstituicaoCoordenacao(
				ano, semestre, idInstituicao, idCoordenacao);

		request.setDisponibilidades(disponibilidades);
		
		List<Turma> turmas = turmaRepository.findTurmasByCoordenacao(idCoordenacao);

		request.setTurmas(turmas);
		
		List<Matriz> matrizes = matrizRepository.findByCoordenacoesAnoSemestreInstituicao(
				List.of(idCoordenacao), ano, semestre, idInstituicao);

		request.setMatrizes(matrizes);
		
		List<UsuarioDisciplina> usuariosDisciplinas = usuarioDisciplinaRepository.findByCoordenacaoAndInstituicao(
				idCoordenacao, idInstituicao);
				
		request.setUsuariosDisciplinas(usuariosDisciplinas);
		request.setParametrosAlgoritmo(obterParametrosAlgoritmo());

		
		
		GradeResponse resposta = sunnyClient.gerarGrade(request);
		return ResponseEntity.ok(resposta);
	}
	
	
	
	@GetMapping("/home")
	public ResponseEntity<String> sunnyHome() {
		// Chama o endpoint /sunny do microservice Sunny
		String resposta = sunnyClient.getHome();
		return ResponseEntity.ok(resposta);
	}
}