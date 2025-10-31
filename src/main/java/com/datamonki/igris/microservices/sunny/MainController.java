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

import com.datamonki.igris.academico.repository.DisponibilidadeRepository;
import com.datamonki.igris.academico.repository.MatrizRepository;
import com.datamonki.igris.academico.repository.TurmaRepository;
import com.datamonki.igris.microservices.sunny.dto.GradeRequest;
import com.datamonki.igris.microservices.sunny.dto.GradeResponse;
import com.datamonki.igris.security.CustomUserDetailService;
import com.datamonki.igris.usuario.dto.UsuarioSecurityDto;
import com.datamonki.igris.usuario.repository.UsuarioDisciplinaRepository;

import com.datamonki.igris.instituicao.service.CoordenacaoService;
import com.datamonki.igris.instituicao.model.Coordenacao;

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

	public MainController(SunnyClient sunnyClient) {
		this.sunnyClient = sunnyClient;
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
		request.setLoginUsuarioAlvo(usuarioLogado.getLogin());
		
		request.setDisponibilidades(
				disponibilidadeRepository.findDisponibilidadeByAnoSemestreInstituicao(
						ano, semestre, usuarioLogado.getIdInstituicao()));
		
		request.setTurmas(turmaRepository.findAll()); 
		request.setMatrizes(matrizRepository.findAll());
		request.setUsuariosDisciplinas(usuarioDisciplinaRepository.findAll());
		
		GradeResponse resposta = sunnyClient.gerarGrade(request);
		return ResponseEntity.ok(resposta);
	}

	/**
	 * Endpoint de Admin. Recebe todos os parâmetros, o que está correto.
	 * Apenas adiciona o @AuthenticationPrincipal.
	 */
	@PreAuthorize("hasAnyAuthority('ACESSO_ADMIN')")
	@PostMapping("/gerar-grade/admin/{ano}/{semestre}/{idInstituicao}")
	public ResponseEntity<GradeResponse> gerarGradeAdmin(
			@PathVariable Integer ano, @PathVariable Integer semestre,
			@PathVariable Integer idInstituicao,
			@AuthenticationPrincipal UsuarioSecurityDto usuarioLogado) {
		
		GradeRequest request = new GradeRequest();
		request.setLoginUsuarioAlvo(usuarioLogado.getLogin());
		
		request.setDisponibilidades(
				disponibilidadeRepository.findDisponibilidadeByAnoSemestreInstituicao(ano, semestre, idInstituicao));
		
		request.setTurmas(turmaRepository.findAll());
		request.setMatrizes(matrizRepository.findAll());
		request.setUsuariosDisciplinas(usuarioDisciplinaRepository.findAll());
		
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
		request.setLoginUsuarioAlvo(usuarioLogado.getLogin());
		
		Integer idInstituicao = usuarioLogado.getIdInstituicao();
        Long idUsuario = usuarioLogado.getId();
        
        Coordenacao coordenacao = coordenacaoService.getCoordenacaoByIdUsuarioAndInstituicao(idUsuario, idInstituicao);
        Integer idCoordenacao = coordenacao.getIdCoordenacao();
		
		var disponibilidades = disponibilidadeRepository.findDisponibilidadeByAnoSemestreInstituicaoCoordenacao(
				ano, semestre, idInstituicao, idCoordenacao);
		request.setDisponibilidades(disponibilidades);
		
		var turmas = turmaRepository.findTurmasByCoordenacao(idCoordenacao);
		request.setTurmas(turmas);
		
		var matrizes = matrizRepository.findByCoordenacoesAnoSemestreInstituicao(
				List.of(idCoordenacao), ano, semestre, idInstituicao);
		request.setMatrizes(matrizes);
		
		var usuariosDisciplinas = usuarioDisciplinaRepository.findByCoordenacaoAndInstituicao(
				idCoordenacao, idInstituicao);
		request.setUsuariosDisciplinas(usuariosDisciplinas);

		logger.info("[DIAGNÓSTICO API] Coordenador: {} (Inst: {}, Coord: {})", usuarioLogado.getLogin(), idInstituicao, idCoordenacao);
		logger.info("[DIAGNÓSTICO API] Encontradas {} disponibilidades no banco.", disponibilidades.size());
		logger.info("[DIAGNÓSTICO API] Encontradas {} turmas no banco.", turmas.size());
		logger.info("[DIAGNÓSTICO API] Encontradas {} matrizes no banco.", matrizes.size());
		logger.info("[DIAGNÓSTICO API] Encontrados {} usuarios-disciplinas no banco.", usuariosDisciplinas.size());
		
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