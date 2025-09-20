package com.datamonki.igris.microservices.sunny;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.datamonki.igris.academico.repository.DisponibilidadeRepository;
import com.datamonki.igris.academico.repository.MatrizRepository;
import com.datamonki.igris.academico.repository.TurmaRepository;
import com.datamonki.igris.microservices.sunny.dto.GradeRequest;
import com.datamonki.igris.microservices.sunny.dto.GradeResponse;
import com.datamonki.igris.security.CustomUserDetailService;
import com.datamonki.igris.usuario.dto.UsuarioCoordenadorDto;
import com.datamonki.igris.usuario.dto.UsuarioSecurityDto;
import com.datamonki.igris.usuario.repository.UsuarioDisciplinaRepository;
import com.datamonki.igris.usuario.repository.UsuarioRepository;

@RestController
@RequestMapping("/sunny")
public class MainController {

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
	private UsuarioRepository usuarioRepository;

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
	public ResponseEntity<GradeResponse> gerarGradeCoordenadorTodosProfessores(@PathVariable Integer ano,
			@PathVariable Integer semestre) {
		UsuarioSecurityDto usuarioLogado = CustomUserDetailService.getAuthenticatedUser();
		GradeRequest request = new GradeRequest();
		request.setLoginUsuarioAlvo(usuarioLogado.getLogin());
		request.setDisponibilidades(disponibilidadeRepository.findDisponibilidadeByAnoSemestreInstituicao(ano, semestre,
				usuarioLogado.getIdInstituicao()));
		request.setTurmas(turmaRepository.findAll());
		request.setMatrizes(matrizRepository.findAll());
		request.setUsuariosDisciplinas(usuarioDisciplinaRepository.findAll());
		GradeResponse resposta = sunnyClient.gerarGrade(request);
		return ResponseEntity.ok(resposta);
	}

	@PreAuthorize("hasAnyAuthority('ACESSO_COORDENADOR')")
	@PostMapping("/gerar-grade/coordenador/{ano}/{semestre}")
	public ResponseEntity<GradeResponse> gerarGradeCoordenadorProfessoresDaCoordenacao(@PathVariable Integer ano,
			@PathVariable Integer semestre) {

		UsuarioSecurityDto usuarioLogado = CustomUserDetailService.getAuthenticatedUser();
		UsuarioCoordenadorDto coordenador = usuarioRepository
				.findCoordenadorByUsuarioAndInstituicao(usuarioLogado.getLogin(), usuarioLogado.getIdInstituicao());

		GradeRequest request = new GradeRequest();
		request.setLoginUsuarioAlvo(usuarioLogado.getLogin());
		request.setDisponibilidades(disponibilidadeRepository.findDisponibilidadeByAnoSemestreInstituicaoCoordenacao(ano, semestre,
				coordenador.idInstituicao(), coordenador.idCoordenacao()));
		request.setTurmas(turmaRepository.findAll());
		request.setMatrizes(matrizRepository.findAll());
		request.setUsuariosDisciplinas(usuarioDisciplinaRepository.findAll());
		GradeResponse resposta = sunnyClient.gerarGrade(request);
		return ResponseEntity.ok(resposta);
	}

	
	@PreAuthorize("hasAnyAuthority('ACESSO_COORDENADOR')")
	@PostMapping("/gerar-grade/coordenador/{ano}/{semestre}")
	public ResponseEntity<GradeResponse> gerarGradeCoordenadorProfessoresDaCoordenacaoUnicos(@PathVariable Integer ano,
			@PathVariable Integer semestre) {

		UsuarioSecurityDto usuarioLogado = CustomUserDetailService.getAuthenticatedUser();
		UsuarioCoordenadorDto coordenador = usuarioRepository
				.findCoordenadorByUsuarioAndInstituicao(usuarioLogado.getLogin(), usuarioLogado.getIdInstituicao());

		GradeRequest request = new GradeRequest();
		request.setLoginUsuarioAlvo(usuarioLogado.getLogin());
		request.setDisponibilidades(disponibilidadeRepository.findDisponibilidadeByAnoSemestreInstituicaoCoordenacaoUnica(ano, semestre,
				coordenador.idInstituicao(), coordenador.idCoordenacao()));
		request.setTurmas(turmaRepository.findAll());
		request.setMatrizes(matrizRepository.findAll());
		request.setUsuariosDisciplinas(usuarioDisciplinaRepository.findAll());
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