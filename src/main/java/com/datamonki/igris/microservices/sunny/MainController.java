package com.datamonki.igris.microservices.sunny;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.datamonki.igris.academico.repository.DisponibilidadeRepository;
import com.datamonki.igris.academico.repository.MatrizRepository;
import com.datamonki.igris.academico.repository.TurmaRepository;
import com.datamonki.igris.instituicao.model.CoordenacaoVinculo;
import com.datamonki.igris.instituicao.repository.CoordenacaoVinculoRepository;
import com.datamonki.igris.microservices.sunny.dto.GradeRequest;
import com.datamonki.igris.microservices.sunny.dto.GradeResponse;
import com.datamonki.igris.security.CustomUserDetailService;
import com.datamonki.igris.usuario.dto.UsuarioSecurityDto;
import com.datamonki.igris.usuario.repository.UsuarioDisciplinaRepository;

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
	private CoordenacaoVinculoRepository coordenacaoVinculoRepository;

	public MainController(SunnyClient sunnyClient) {
		this.sunnyClient = sunnyClient;
	}

	@PostMapping("/gerar-grade")
	public ResponseEntity<GradeResponse> gerarGrade() {
		UsuarioSecurityDto usuarioLogado = CustomUserDetailService.getAuthenticatedUser();
		GradeRequest request = new GradeRequest();
		request.setLoginUsuarioAlvo(usuarioLogado.getLogin());
		request.setDisponibilidades(disponibilidadeRepository.findDisponibilidadeByAnoSemestreInstituicao(2025, 1, 2));
		request.setTurmas(turmaRepository.findAll());
		request.setMatrizes(matrizRepository.findAll());
		request.setUsuariosDisciplinas(usuarioDisciplinaRepository.findAll());
		GradeResponse resposta = sunnyClient.gerarGrade(request);
		return ResponseEntity.ok(resposta);
	}

	@PreAuthorize("hasAnyAuthority('ACESSO_ADMIN')")
	@PostMapping("/gerar-grade/admin/{ano}/{semestre}/{idInstituicao}")
	public ResponseEntity<GradeResponse> gerarGradeAdmin(@PathVariable Integer ano, @PathVariable Integer semestre,
			@PathVariable Integer idInstituicao) {
		UsuarioSecurityDto usuarioLogado = CustomUserDetailService.getAuthenticatedUser();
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
 
	@PreAuthorize("hasAnyAuthority('ACESSO_COORDENADOR')")
	@PostMapping("/gerar-grade/coordenador/{ano}/{semestre}")
	public ResponseEntity<GradeResponse> gerarGradeCoordenador(@PathVariable Integer ano, @PathVariable Integer semestre) {
		UsuarioSecurityDto usuarioLogado = CustomUserDetailService.getAuthenticatedUser();
		GradeRequest request = new GradeRequest();
		request.setLoginUsuarioAlvo(usuarioLogado.getLogin());
		
//		List<CoordenacaoVinculo> idCoordenacao = coordenacaoVinculoRepository.findByIdUsuario(usuarioLogado.getId());

		var disponibilidades = disponibilidadeRepository.findDisponibilidadeByAnoSemestreInstituicaoCoordenacao(ano, semestre, 2, 1);
		request.setDisponibilidades(disponibilidadeRepository.findDisponibilidadeByAnoSemestreInstituicaoCoordenacao(ano, semestre, 2, 1));
		
		var turmas = turmaRepository.findAll();
		request.setTurmas(turmaRepository.findAll());
		
		var matrizes = matrizRepository.findAll();
		request.setMatrizes(matrizRepository.findAll());
		
		var usuariosDisciplinas = usuarioDisciplinaRepository.findByCoordenacoesAndInstituicao(1, 2);
		request.setUsuariosDisciplinas(usuarioDisciplinaRepository.findByCoordenacoesAndInstituicao(1, 2));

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