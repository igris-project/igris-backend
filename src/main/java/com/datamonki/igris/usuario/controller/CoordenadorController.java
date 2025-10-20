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
import com.datamonki.igris.usuario.service.ProfessorService;
import com.datamonki.igris.usuario.service.UsuarioService;

@RestController
@PreAuthorize("hasRole('ACESSO_COORDENADOR')")
@RequestMapping("/coordenador")
public class CoordenadorController {

	@Autowired
	private ProfessorService professorService;

	@Autowired
	private UsuarioService usuarioService;

	@Autowired
	private CoordenacaoService coordenacaoService;

	private static final Logger logger = LoggerFactory.getLogger(ProfessorController.class);

	private UsuarioSecurityDto usuarioLogado() {
		return CustomUserDetailService.getAuthenticatedUser();
	}

	@GetMapping("/professor")
	public ResponseEntity<Object> getAllProfessorDaPropriaInstituicao() {
		UsuarioSecurityDto usuario = usuarioLogado();
		List<UsuarioOverViewDto> usuarios = professorService.getAllUsuariosProfessor(usuario.getIdInstituicao());
		ApiResponse<List<UsuarioOverViewDto>> response = ApiResponse.successForList("Usuários encontrados com sucesso",
				usuarios);
		return ResponseEntity.status(HttpStatus.OK).body(response);
	}

	@GetMapping("professor/completo/{idUsuario}")
	public ResponseEntity<Object> getProfessorCompletoByIdUsuario(@PathVariable Integer idUsuario) {
		UsuarioSecurityDto usuarioLogado = usuarioLogado();
		logger.info(usuarioLogado.getPerfilAtivo());
		UsuarioProfessorCompletoDto usuario = professorService.getUsuarioProfessorCompleto(idUsuario,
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
		List<UsuarioOverViewDto> usuarios = professorService.getAllUsuariosProfessorInativo(usuario.getIdInstituicao());
		ApiResponse<List<UsuarioOverViewDto>> response = ApiResponse
				.successForList("professores com perfil inativo na instituicão encontrados com sucesso", usuarios);
		return ResponseEntity.status(HttpStatus.OK).body(response);
	}

	@PostMapping("professor/ativar")
	public ResponseEntity<Object> ativarPerfilDoProfessorDaPropriaInstituicao(@RequestParam String login) {
		UsuarioSecurityDto usuarioLogado = usuarioLogado();
		professorService.atualizarStatusProfessor(login, usuarioLogado.getIdInstituicao(), true);
		ApiResponse<Void> response = ApiResponse.success("Perfil do usuário ativado com sucesso");
		return ResponseEntity.status(HttpStatus.CREATED).body(response);
	}

	@PostMapping("professor/desativar")
	public ResponseEntity<Object> desativarPerfilDoProfessorDaPropriaInstituicao(@RequestParam String login) {
		UsuarioSecurityDto usuarioLogado = usuarioLogado();
		professorService.atualizarStatusProfessor(login, usuarioLogado.getIdInstituicao(), false);
		ApiResponse<Void> response = ApiResponse.success("Perfil do usuário ativado com sucesso");
		return ResponseEntity.status(HttpStatus.CREATED).body(response);
	}

	@GetMapping("/coordenacao")
	public ResponseEntity<Object> getCoordenacaoUsuarioLogado() {
		UsuarioSecurityDto usuario = usuarioLogado();
		Coordenacao coordenacao = coordenacaoService.getCoordenacaoByIdUsuarioAndInstituicao(usuario.getId(),
				usuario.getIdInstituicao());
		ApiResponse<Coordenacao> response = ApiResponse
				.success("Coordenacao do usuario retornada com sucesso", coordenacao);
		return ResponseEntity.status(HttpStatus.OK).body(response);
	}

}
