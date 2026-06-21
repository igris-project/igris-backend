package com.datamonki.igris.controller;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.datamonki.igris.academico.model.Curso;
import com.datamonki.igris.academico.model.Disponibilidade;
import com.datamonki.igris.academico.model.Turma;
import com.datamonki.igris.academico.service.CursoService;
import com.datamonki.igris.academico.service.DisponibilidadeService;
import com.datamonki.igris.academico.service.TurmaService;
import com.datamonki.igris.common.response.ApiResponse;
import com.datamonki.igris.grade.dto.GradeDto;
import com.datamonki.igris.grade.model.Grade;
import com.datamonki.igris.grade.service.GradeService;
import com.datamonki.igris.instituicao.model.Coordenacao;
import com.datamonki.igris.academico.service.MatrizService;
import com.datamonki.igris.academico.model.Matriz;
import com.datamonki.igris.academico.dto.MatrizDto;
import java.util.Optional;
import com.datamonki.igris.instituicao.service.CoordenacaoService;
import com.datamonki.igris.microservices.dto.GradeResponse;
import com.datamonki.igris.microservices.morpheus.MorpheusService;
import com.datamonki.igris.microservices.rocket.RocketService;
import com.datamonki.igris.microservices.sunny.SunnyService;
import com.datamonki.igris.usuario.dto.UsuarioComEmailDto;
import com.datamonki.igris.usuario.dto.UsuarioOverViewDto;
import com.datamonki.igris.usuario.dto.UsuarioProfessorCompletoDto;
import com.datamonki.igris.usuario.dto.UsuarioSecurityDto;
import com.datamonki.igris.usuario.model.PerfilEnum;
import com.datamonki.igris.usuario.model.Usuario;
import com.datamonki.igris.usuario.service.UsuarioService;
import com.datamonki.igris.academico.dto.DisponibilidadeDto;
import com.datamonki.igris.academico.dto.TurmaDto;

@RestController
@PreAuthorize("hasAuthority('ACESSO_COORDENADOR')")
@RequestMapping("/coordenador")
public class CoordenadorController {

	@Autowired
	private UsuarioService usuarioService;
	@Autowired
	private CoordenacaoService coordenacaoService;
	@Autowired
	private CursoService cursoService;
	@Autowired
	private DisponibilidadeService disponibilidadeService;
	@Autowired
	private TurmaService turmaService;
	@Autowired
	private MatrizService matrizService;
	@Autowired
	private GradeService gradeService;
	@Autowired
	private SunnyService sunnyService;
	@Autowired
	private MorpheusService morpheusService;
	@Autowired
	private RocketService rocketService;

	private static final Logger logger = LoggerFactory.getLogger(CoordenadorController.class);

	// =========== Professor ===========

	/**
	 * Retorna a lista de professores (visão geral) da instituição do coordenador
	 * logado.
	 */
	@GetMapping("/professores/minha-instituicao")
	public ResponseEntity<Object> getProfessoresDaMinhaInstituicao(
			@AuthenticationPrincipal UsuarioSecurityDto usuarioLogado) {
		List<UsuarioOverViewDto> usuarios = usuarioService.getAllUsuariosProfessor(usuarioLogado.getIdInstituicao());
		ApiResponse<List<UsuarioOverViewDto>> response = ApiResponse
				.successForList("Professores encontrados com sucesso", usuarios);
		return ResponseEntity.status(HttpStatus.OK).body(response);
	}

	/**
	 * Retorna a lista de professores (visão geral) vinculados à coordenação do
	 * coordenador logado.
	 */
	@GetMapping("/professores/minha-coordenacao")
	public ResponseEntity<Object> getProfessoresDaMinhaCoordenacao(
			@AuthenticationPrincipal UsuarioSecurityDto usuarioLogado) {
		Coordenacao coordenacao = coordenacaoService.getCoordenacaoByIdUsuarioAndInstituicao(usuarioLogado.getId(),
				usuarioLogado.getIdInstituicao());
		List<UsuarioOverViewDto> usuarios = usuarioService.getAllUsuariosProfessorByInstituicaoCoordenacao(
				usuarioLogado.getIdInstituicao(), coordenacao.getIdCoordenacao());
		ApiResponse<List<UsuarioOverViewDto>> response = ApiResponse
				.successForList("Professores encontrados com sucesso", usuarios);
		return ResponseEntity.status(HttpStatus.OK).body(response);
	}

	/**
	 * Retorna detalhes completos de um professor específico pelo ID.
	 */
	@GetMapping("/professor/{idUsuario}")
	public ResponseEntity<Object> getProfessorCompletoByUsuarioId(@PathVariable Long idUsuario,
			@AuthenticationPrincipal UsuarioSecurityDto usuarioLogado) {
		logger.info("Buscando detalhes do professor ID: {} para coordenador {}", idUsuario,
				usuarioLogado.getUsername());
		UsuarioProfessorCompletoDto usuario = usuarioService.getUsuarioProfessorCompleto(idUsuario,
				usuarioLogado.getIdInstituicao());
		ApiResponse<UsuarioProfessorCompletoDto> response = ApiResponse.success("Professor encontrado com sucesso",
				usuario);
		return ResponseEntity.status(HttpStatus.OK).body(response);
	}

	/**
	 * Cria um novo usuário com perfil de professor na instituição do coordenador
	 * logado.
	 */
	@PostMapping("/professor")
	public ResponseEntity<Object> createProfessorNaMinhaInstituicao(@RequestBody UsuarioComEmailDto usuarioDto,
			@AuthenticationPrincipal UsuarioSecurityDto usuarioLogado) {
		Usuario usuario = usuarioService.createUsuarioComPerfil(usuarioDto, PerfilEnum.ACESSO_PROFESSOR,
				usuarioLogado.getIdInstituicao());
		ApiResponse<Usuario> response = ApiResponse.success("Professor criado com sucesso", usuario);
		return ResponseEntity.status(HttpStatus.CREATED).body(response);
	}

	/**
	 * Gera um link de cadastro para novos professores (vinculado à coordenação
	 * atual).
	 */
	@GetMapping("/professor/link-cadastro")
	public ResponseEntity<ApiResponse<String>> gerarLinkCadastroProfessor(
			@AuthenticationPrincipal UsuarioSecurityDto usuarioLogado) {
		String link = usuarioService.gerarLinkCadastroProfessor(usuarioLogado.getId(),
				usuarioLogado.getIdInstituicao());
		ApiResponse<String> response = new ApiResponse.Builder<String>(HttpStatus.OK.value(), "Link gerado com sucesso")
				.data(link).build();
		return ResponseEntity.status(HttpStatus.OK).body(response);
	}

	/**
	 * Lista os professores com perfil inativo na instituição do coordenador logado.
	 */
	@GetMapping("/professores/inativos")
	public ResponseEntity<Object> getProfessoresInativosDaMinhaInstituicao(
			@AuthenticationPrincipal UsuarioSecurityDto usuarioLogado) {
		List<UsuarioOverViewDto> usuarios = usuarioService
				.getAllUsuariosProfessorInativos(usuarioLogado.getIdInstituicao());
		ApiResponse<List<UsuarioOverViewDto>> response = ApiResponse
				.successForList("Professores inativos encontrados com sucesso", usuarios);
		return ResponseEntity.status(HttpStatus.OK).body(response);
	}

	/**
	 * Ativa o perfil de professor para um usuário (pelo login) na instituição do
	 * coordenador logado.
	 */
	@PostMapping("/professor/ativar")
	public ResponseEntity<Object> ativarPerfilProfessor(@RequestParam String login,
			@AuthenticationPrincipal UsuarioSecurityDto usuarioLogado) {
		usuarioService.atualizarStatusPerfilProfessor(login, usuarioLogado.getIdInstituicao(), true);
		ApiResponse<Void> response = ApiResponse.success("Perfil do professor ativado com sucesso");
		return ResponseEntity.status(HttpStatus.OK).body(response);
	}

	/**
	 * Desativa o perfil de professor para um usuário (pelo login) na instituição do
	 * coordenador logado.
	 */
	@PostMapping("/professor/desativar")
	public ResponseEntity<Object> desativarPerfilProfessor(@RequestParam String login,
			@AuthenticationPrincipal UsuarioSecurityDto usuarioLogado) {
		usuarioService.atualizarStatusPerfilProfessor(login, usuarioLogado.getIdInstituicao(), false);
		ApiResponse<Void> response = ApiResponse.success("Perfil do professor desativado com sucesso");
		return ResponseEntity.status(HttpStatus.OK).body(response);
	}

	// =========== Coordenacao ===========

	/**
	 * Retorna a coordenação principal do coordenador logado.
	 */
	@GetMapping("/minha-coordenacao")
	public ResponseEntity<Object> getMinhaCoordenacaoPrincipal(
			@AuthenticationPrincipal UsuarioSecurityDto usuarioLogado) {
		Coordenacao coordenacao = coordenacaoService.getCoordenacaoByIdUsuarioAndInstituicao(usuarioLogado.getId(),
				usuarioLogado.getIdInstituicao());
		ApiResponse<Coordenacao> response = ApiResponse.success("Coordenação encontrada com sucesso", coordenacao);
		return ResponseEntity.status(HttpStatus.OK).body(response);
	}

	// =========== Acadêmico ===========

	/**
	 * Retorna os cursos vinculados à coordenação do coordenador logado.
	 */
	@GetMapping("/cursos")
	public ResponseEntity<Object> getCursosDaMinhaCoordenacao(
			@AuthenticationPrincipal UsuarioSecurityDto usuarioLogado) {
		Coordenacao coordenacao = coordenacaoService.getCoordenacaoByIdUsuarioAndInstituicao(usuarioLogado.getId(),
				usuarioLogado.getIdInstituicao());
		List<Curso> cursos = cursoService.getByIdInstituicaoCoordenacao(coordenacao.getIdCoordenacao(),
				usuarioLogado.getIdInstituicao());
		ApiResponse<List<Curso>> response = ApiResponse.successForList("Cursos encontrados com sucesso", cursos);
		return ResponseEntity.status(HttpStatus.OK).body(response);
	}

	/**
	 * Retorna as turmas vinculadas à coordenação do coordenador logado.
	 */
	@GetMapping("/turmas")
	public ResponseEntity<Object> getTurmasDaMinhaCoordenacao(
			@AuthenticationPrincipal UsuarioSecurityDto usuarioLogado) {
		Coordenacao coordenacao = coordenacaoService.getCoordenacaoByIdUsuarioAndInstituicao(usuarioLogado.getId(),
				usuarioLogado.getIdInstituicao());
		List<Turma> turmas = turmaService.getTurmasByIdCoordenacao(coordenacao.getIdCoordenacao());
		ApiResponse<List<Turma>> response = ApiResponse.successForList("Turmas encontradas com sucesso", turmas);
		return ResponseEntity.status(HttpStatus.OK).body(response);
	}

	/**
	 * Cria uma nova turma na instituição do coordenador logado.
	 */
	@PostMapping("/turma")
	public ResponseEntity<Object> createTurmaNaMinhaInstituicao(@RequestBody TurmaDto turmaDto,
			@AuthenticationPrincipal UsuarioSecurityDto usuarioLogado) {
		Turma turma = turmaService.createTurmaComIdInstituicao(turmaDto, usuarioLogado.getIdInstituicao());
		ApiResponse<Turma> response = ApiResponse.success("Turma criada com sucesso", turma);
		return ResponseEntity.status(HttpStatus.CREATED).body(response);
	}

	@GetMapping("/matrizes")
	public ResponseEntity<Object> getMatrizesDaMinhaCoordenacao(
			@AuthenticationPrincipal UsuarioSecurityDto usuarioLogado) {
		// Coordenador pode ver todas as matrizes para montar turmas e grades
		List<Matriz> matrizes = matrizService.getAllMatrizes();
		ApiResponse<List<Matriz>> response = ApiResponse.successForList("Matrizes encontradas com sucesso", matrizes);
		return ResponseEntity.status(HttpStatus.OK).body(response);
	}

	@GetMapping("/matriz/turma")
	public ResponseEntity<Object> getMatrizesByIdTurma(@RequestParam Integer idTurma) {
		List<Matriz> matrizes = matrizService.getMatrizesByIdTurma(idTurma);
		ApiResponse<List<Matriz>> response = ApiResponse.successForList("Matrizes encontradas com sucesso", matrizes);
		return ResponseEntity.status(HttpStatus.OK).body(response);
	}

	@PostMapping("/matriz/lista")
	public ResponseEntity<Object> createAllMatrizes(@RequestBody List<MatrizDto> matrizesDto,
			@AuthenticationPrincipal UsuarioSecurityDto usuarioLogado) {
		Coordenacao coordenacao = coordenacaoService.getCoordenacaoByIdUsuarioAndInstituicao(usuarioLogado.getId(),
				usuarioLogado.getIdInstituicao());
		List<Matriz> matrizes = matrizService.createAllMatrizes(matrizesDto,
				Optional.of(coordenacao.getIdCoordenacao()));
		ApiResponse<List<Matriz>> response = ApiResponse.successForList("Grade da turma atualizada com sucesso",
				matrizes);
		return ResponseEntity.status(HttpStatus.CREATED).body(response);
	}

	// =========== Disponibilidade ===========

	/**
	 * Cria/Atualiza uma lista de disponibilidades para um professor (definido no
	 * DTO). Sobrescreve as disponibilidades existentes do professor para o período
	 * informado.
	 */
	@PostMapping("/disponibilidades")
	public ResponseEntity<ApiResponse<List<Disponibilidade>>> createOrUpdateDisponibilidadesProfessor(
			@RequestBody List<DisponibilidadeDto> disponibilidadesDto) {
		List<Disponibilidade> disponibilidades = disponibilidadeService
				.createAllDisponibilidadesCoordenador(disponibilidadesDto);
		ApiResponse<List<Disponibilidade>> response = new ApiResponse.Builder<List<Disponibilidade>>(
				HttpStatus.CREATED.value(), "Disponibilidades salvas com sucesso").data(disponibilidades).build();
		return ResponseEntity.status(HttpStatus.CREATED).body(response);
	}

	/**
	 * Retorna as disponibilidades dos professores vinculados à coordenação do
	 * coordenador logado para um período.
	 */
	@GetMapping("/disponibilidades/minha-coordenacao")
	public ResponseEntity<ApiResponse<List<Disponibilidade>>> getDisponibilidadesDaMinhaCoordenacao(
			@RequestParam Integer semestre, @RequestParam Integer ano,
			@AuthenticationPrincipal UsuarioSecurityDto usuarioLogado) {
		Coordenacao coordenacao = coordenacaoService.getCoordenacaoByIdUsuarioAndInstituicao(usuarioLogado.getId(),
				usuarioLogado.getIdInstituicao());

		List<Disponibilidade> disponibilidades = disponibilidadeService.getAllByAnoSemestreInstituicaoCoordenacao(
				semestre, ano, usuarioLogado.getIdInstituicao(), coordenacao.getIdCoordenacao());

		ApiResponse<List<Disponibilidade>> response = new ApiResponse.Builder<List<Disponibilidade>>(
				HttpStatus.OK.value(), "Disponibilidades encontradas com sucesso").data(disponibilidades).build();
		return ResponseEntity.status(HttpStatus.OK).body(response);
	}

	/**
	 * Retorna as disponibilidades de todos os professores da instituição do
	 * coordenador logado para um período.
	 */
	@GetMapping("/disponibilidades/minha-instituicao")
	public ResponseEntity<ApiResponse<List<Disponibilidade>>> getDisponibilidadesDaMinhaInstituicao(
			@RequestParam Integer semestre, @RequestParam Integer ano,
			@AuthenticationPrincipal UsuarioSecurityDto usuarioLogado) {
		List<Disponibilidade> disponibilidades = disponibilidadeService.getAllByAnoSemestreInstituicao(semestre, ano,
				usuarioLogado.getIdInstituicao());
		ApiResponse<List<Disponibilidade>> response = new ApiResponse.Builder<List<Disponibilidade>>(
				HttpStatus.OK.value(), "Disponibilidades encontradas com sucesso").data(disponibilidades).build();
		return ResponseEntity.status(HttpStatus.OK).body(response);
	}

	@PostMapping("/grade")
	public ResponseEntity<ApiResponse<Grade>> salvarGrade(@RequestBody GradeDto gradeDto,
			@AuthenticationPrincipal UsuarioSecurityDto usuarioLogado) {
		Coordenacao coordenacao = coordenacaoService.getCoordenacaoByIdUsuarioAndInstituicao(usuarioLogado.getId(),
				usuarioLogado.getIdInstituicao());

		Grade grade = gradeService.createGrade(gradeDto, usuarioLogado.getIdInstituicao(),
				coordenacao.getIdCoordenacao());
		ApiResponse<Grade> response = new ApiResponse.Builder<Grade>(HttpStatus.OK.value(),
				"Grade inserida com sucesso").data(grade).build();
		return ResponseEntity.status(HttpStatus.OK).body(response);
	}

	@GetMapping("/grade")
	public ResponseEntity<ApiResponse<Grade>> getGradeDaMinhaCoordenacao(@RequestParam Integer semestre,
			@RequestParam Integer ano, @AuthenticationPrincipal UsuarioSecurityDto usuarioLogado) {

		Coordenacao coordenacao = coordenacaoService.getCoordenacaoByIdUsuarioAndInstituicao(usuarioLogado.getId(),
				usuarioLogado.getIdInstituicao());

		Grade grade = gradeService.getGradeAtiva(ano, semestre, usuarioLogado.getIdInstituicao(),
				coordenacao.getIdCoordenacao());

		ApiResponse<Grade> response = ApiResponse
				.success("Grade ativa do " + semestre + "° de " + ano + " retornada com sucesso.", grade);
		return ResponseEntity.status(HttpStatus.OK).body(response);
	}

	// =========== Gerador de Grade (Sunny) ===========

	/**
	 * Aciona a geração automatizada de grade horária para a coordenação atual.
	 */
	@PostMapping("/sunny/gerar-grade/{ano}/{semestre}")
	public ResponseEntity<GradeResponse> gerarGradeCoordenador(@PathVariable Integer ano,
			@PathVariable Integer semestre, @AuthenticationPrincipal UsuarioSecurityDto usuarioLogado) {

		logger.info("Coordenador [{}] solicitou geração de grade para o período {}/{}", usuarioLogado.getUsername(),
				ano, semestre);

		// O controller apenas delega a execução e passa os dados extraídos do Token de
		// segurança
		GradeResponse resposta = sunnyService.gerarGradeParaCoordenador(ano, semestre, usuarioLogado.getId(),
				usuarioLogado.getIdInstituicao());

		return ResponseEntity.ok(resposta);
	}

	// =========== Gerador de Grade (Iron) ===========

	/**
	 * Aciona a geração automatizada de grade horária utilizando o motor Iron. URL:
	 * POST /coordenador/iron/gerar-grade/{ano}/{semestre}
	 */
	@PostMapping("/morpheus/gerar-grade/{ano}/{semestre}")
	public ResponseEntity<GradeResponse> gerarGradeCoordenadorMorpheus(@PathVariable Integer ano,
			@PathVariable Integer semestre, @AuthenticationPrincipal UsuarioSecurityDto usuarioLogado) {

		logger.info("Coordenador [{}] solicitou geração de grade via Morpheus para o período {}/{}",
				usuarioLogado.getUsername(), ano, semestre);

		// Delega a execução para o IronService passando os dados do token de segurança
		GradeResponse resposta = morpheusService.gerarGradeParaCoordenador(ano, semestre, usuarioLogado.getId(),
				usuarioLogado.getIdInstituicao());

		return ResponseEntity.ok(resposta);
	}

	// =========== Gerador de Grade (Rocket) ===========
	/**
	 * Aciona a geração automatizada de grade horária utilizando o motor Rocket.
	 * URL: POST /coordenador/rocket/gerar-grade/{ano}/{semestre}
	 */
	@PostMapping("/rocket/gerar-grade/{ano}/{semestre}")
	public ResponseEntity<GradeResponse> gerarGradeCoordenadorRocket(@PathVariable Integer ano,
			@PathVariable Integer semestre, @AuthenticationPrincipal UsuarioSecurityDto usuarioLogado) {

		logger.info("Coordenador [{}] solicitou geração de grade via ROCKET para o período {}/{}",
				usuarioLogado.getUsername(), ano, semestre);

		// Delega a execução para o RocketService passando os dados do token de
		// segurança
		GradeResponse resposta = rocketService.gerarGradeParaCoordenador(ano, semestre, usuarioLogado.getId(),
				usuarioLogado.getIdInstituicao());

		return ResponseEntity.ok(resposta);
	}

}
