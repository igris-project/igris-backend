package com.datamonki.igris.usuario.controller;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.datamonki.igris.academico.dto.DisponibilidadeDto;
import com.datamonki.igris.academico.dto.TurmaDto;
import com.datamonki.igris.academico.model.Curso;
import com.datamonki.igris.academico.model.Disponibilidade;
import com.datamonki.igris.academico.model.Turma;
import com.datamonki.igris.academico.service.CursoService;
import com.datamonki.igris.academico.service.DisponibilidadeService;
import com.datamonki.igris.academico.service.TurmaService;
import com.datamonki.igris.common.response.ApiResponse;
import com.datamonki.igris.instituicao.model.Coordenacao;
import com.datamonki.igris.instituicao.service.CoordenacaoService;
import com.datamonki.igris.security.CustomUserDetailService;
import com.datamonki.igris.usuario.dto.UsuarioComEmailDto;
import com.datamonki.igris.usuario.dto.UsuarioOverViewDto;
import com.datamonki.igris.usuario.dto.UsuarioProfessorCompletoDto;
import com.datamonki.igris.usuario.dto.UsuarioSecurityDto;
import com.datamonki.igris.usuario.model.PerfilEnum;
import com.datamonki.igris.usuario.model.Usuario;
import com.datamonki.igris.usuario.service.UsuarioService;

@RestController
@PreAuthorize("hasRole('ACESSO_COORDENADOR')")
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

	private static final Logger logger = LoggerFactory.getLogger(ProfessorController.class);

	private UsuarioSecurityDto usuarioLogado() {
		return CustomUserDetailService.getAuthenticatedUser();
	}

	@GetMapping("/professor-instituicao")
	public ResponseEntity<Object> getAllProfessorDaPropriaInstituicao() {
		UsuarioSecurityDto usuario = usuarioLogado();
		List<UsuarioOverViewDto> usuarios = usuarioService.getAllUsuariosProfessor(usuario.getIdInstituicao());
		ApiResponse<List<UsuarioOverViewDto>> response = ApiResponse.successForList("Usuários encontrados com sucesso",
				usuarios);
		return ResponseEntity.status(HttpStatus.OK).body(response);
	}

	@GetMapping("/professor-coordenacao")
	public ResponseEntity<Object> getAllProfessorDaCoordenacao() {
		UsuarioSecurityDto usuario = usuarioLogado();
		Coordenacao coordenacao = coordenacaoService.getCoordenacaoByIdUsuarioAndInstituicao(usuario.getId(),
				usuario.getIdInstituicao());
		List<UsuarioOverViewDto> usuarios = usuarioService.getAllUsuariosProfessorPelaInstituicaoCoordenacao(
				usuario.getIdInstituicao(), coordenacao.getIdCoordenacao());
		ApiResponse<List<UsuarioOverViewDto>> response = ApiResponse.successForList("Usuários encontrados com sucesso",
				usuarios);
		return ResponseEntity.status(HttpStatus.OK).body(response);
	}

	@GetMapping("professor/completo/{idUsuario}")
	public ResponseEntity<Object> getProfessorCompletoByIdUsuario(@PathVariable Integer idUsuario) {
		UsuarioSecurityDto usuarioLogado = usuarioLogado();
		logger.info(usuarioLogado.getPerfilAtivo());
		UsuarioProfessorCompletoDto usuario = usuarioService.getUsuarioProfessorCompleto(idUsuario,
				usuarioLogado.getIdInstituicao());
		ApiResponse<UsuarioProfessorCompletoDto> response = ApiResponse.success("Usuários encontrados com sucesso",
				usuario);

		return ResponseEntity.status(HttpStatus.OK).body(response);
	}

	@PostMapping("/professor")
	public ResponseEntity<Object> saveProfessorNaPropriaInstituicao(@RequestBody UsuarioComEmailDto usuarioDto) {
		UsuarioSecurityDto usuarioLogado = usuarioLogado();

		Usuario usuario = usuarioService.saveComPerfil(usuarioDto, PerfilEnum.ACESSO_PROFESSOR,
				usuarioLogado.getIdInstituicao());
		ApiResponse<Usuario> response = ApiResponse.success("Usuário criado com sucesso", usuario);

		return ResponseEntity.status(HttpStatus.CREATED).body(response);
	}

	@GetMapping("/professor/link-cadastro")
	public ResponseEntity<ApiResponse<String>> getLinkCadastroProfessores() {
		String link = usuarioService.gerarLinkCadastroProfessores();
		ApiResponse<String> response = new ApiResponse.Builder<String>(HttpStatus.OK.value(),
				"Usuários encontrados com sucesso").data(link).build();
		return ResponseEntity.status(HttpStatus.OK).body(response);
	}

	@GetMapping("/professor/inativos")
	public ResponseEntity<Object> getAllProfessoresInativosDaPropriaInstituicao() {
		UsuarioSecurityDto usuario = usuarioLogado();
		List<UsuarioOverViewDto> usuarios = usuarioService.getAllUsuariosProfessorInativo(usuario.getIdInstituicao());
		ApiResponse<List<UsuarioOverViewDto>> response = ApiResponse
				.successForList("professores com perfil inativo na instituicão encontrados com sucesso", usuarios);
		return ResponseEntity.status(HttpStatus.OK).body(response);
	}

	@PostMapping("professor/ativar")
	public ResponseEntity<Object> ativarPerfilDoProfessorDaPropriaInstituicao(@RequestParam String login) {
		UsuarioSecurityDto usuarioLogado = usuarioLogado();
		usuarioService.atualizarStatusProfessor(login, usuarioLogado.getIdInstituicao(), true);
		ApiResponse<Void> response = ApiResponse.success("Perfil do usuário ativado com sucesso");
		return ResponseEntity.status(HttpStatus.CREATED).body(response);
	}

	@PostMapping("professor/desativar")
	public ResponseEntity<Object> desativarPerfilDoProfessorDaPropriaInstituicao(@RequestParam String login) {
		UsuarioSecurityDto usuarioLogado = usuarioLogado();
		usuarioService.atualizarStatusProfessor(login, usuarioLogado.getIdInstituicao(), false);
		ApiResponse<Void> response = ApiResponse.success("Perfil do usuário ativado com sucesso");
		return ResponseEntity.status(HttpStatus.CREATED).body(response);
	}

	@GetMapping("/coordenacao")
	public ResponseEntity<Object> getCoordenacaoUsuarioLogado() {
		UsuarioSecurityDto usuario = usuarioLogado();
		Coordenacao coordenacao = coordenacaoService.getCoordenacaoByIdUsuarioAndInstituicao(usuario.getId(),
				usuario.getIdInstituicao());
		ApiResponse<Coordenacao> response = ApiResponse.success("Coordenacao do usuario retornada com sucesso",
				coordenacao);
		return ResponseEntity.status(HttpStatus.OK).body(response);
	}

	@GetMapping("/curso")
	public ResponseEntity<Object> getCursoByPropriaInstituicaoCoordenacao() {
		UsuarioSecurityDto usuario = usuarioLogado();
		Coordenacao coordenacao = coordenacaoService.getCoordenacaoByIdUsuarioAndInstituicao(usuario.getId(),
				usuario.getIdInstituicao());
		List<Curso> cursos = cursoService.getByIdInstituicaoCoordenacao(coordenacao.getIdCoordenacao(),
				usuario.getIdInstituicao());

		ApiResponse<List<Curso>> response = ApiResponse.success("Cursos encontrados com sucesso", cursos);

		return ResponseEntity.status(HttpStatus.OK).body(response);
	}

	@GetMapping("/turma")
	public ResponseEntity<Object> getByCoordenadorLogado() {
		UsuarioSecurityDto usuarioLogado = usuarioLogado();
		Coordenacao coordenacao = coordenacaoService.getCoordenacaoByIdUsuarioAndInstituicao(usuarioLogado.getId(),
				usuarioLogado.getIdInstituicao());
		List<Turma> turmas = turmaService.getByIdCoordenacao(coordenacao.getIdCoordenacao());
		ApiResponse<List<Turma>> response = ApiResponse.successForList("Turmas encontradas com sucesso", turmas);
		return ResponseEntity.status(HttpStatus.OK).body(response);
	}

	@PostMapping("/turma")
	public ResponseEntity<Object> saveTurma(@RequestBody TurmaDto turmaDto) {
		UsuarioSecurityDto usuarioLogado = usuarioLogado();
		Turma turma = turmaService.saveComIdInstituicao(turmaDto, usuarioLogado.getIdInstituicao());
		ApiResponse<Turma> response = ApiResponse.success("Turma criada com sucesso", turma);

		return ResponseEntity.status(HttpStatus.CREATED).body(response);
	}

	@PostMapping("/disponibilidade/lista")
	public ResponseEntity<ApiResponse<List<Disponibilidade>>> saveDisponibilidadeByCoordenador(
			@RequestBody List<DisponibilidadeDto> disponibilidadesDto) {
		List<Disponibilidade> disponibilidades = disponibilidadeService.createAllByCoordenador(disponibilidadesDto);
		ApiResponse<List<Disponibilidade>> response = new ApiResponse.Builder<List<Disponibilidade>>(
				HttpStatus.CREATED.value(), "Disponibilidades criadas com sucesso").data(disponibilidades).build();

		return ResponseEntity.status(HttpStatus.CREATED).body(response);
	}

	@GetMapping("/disponibilidade/coordenacao")
	public ResponseEntity<ApiResponse<List<Disponibilidade>>> getAllPorCoordenacaoDoUsuarioLogado(
			@RequestParam Integer semestre, @RequestParam Integer ano) {
		UsuarioSecurityDto usuarioLogado = CustomUserDetailService.getAuthenticatedUser();
		Coordenacao coordenacao = coordenacaoService.getCoordenacaoByIdUsuarioAndInstituicao(usuarioLogado.getId(),
				usuarioLogado.getIdInstituicao());

		List<Disponibilidade> disponibilidades = disponibilidadeService.getAllByAnoSemestreInstituicaoCoordenacao(ano,
				semestre, usuarioLogado.getIdInstituicao(), coordenacao.getIdCoordenacao());

		ApiResponse<List<Disponibilidade>> response = new ApiResponse.Builder<List<Disponibilidade>>(
				HttpStatus.OK.value(), "Disponibilidades encontradas com sucesso").data(disponibilidades).build();

		return ResponseEntity.status(HttpStatus.OK).body(response);
	}

	@GetMapping("/disponibilidade/instituicao")
	public ResponseEntity<ApiResponse<List<Disponibilidade>>> getAllByAnoSemestreInstituicao(
			@RequestParam Integer semestre, @RequestParam Integer ano) {
		UsuarioSecurityDto usuarioLogado = CustomUserDetailService.getAuthenticatedUser();
		List<Disponibilidade> disponibilidades = disponibilidadeService.getAllByAnoSemestreInstituicao(semestre, ano,
				usuarioLogado.getIdInstituicao());

		ApiResponse<List<Disponibilidade>> response = new ApiResponse.Builder<List<Disponibilidade>>(
				HttpStatus.OK.value(), "Disponibilidades encontradas com sucesso").data(disponibilidades).build();

		return ResponseEntity.status(HttpStatus.OK).body(response);
	}

}
