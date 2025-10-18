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

import com.datamonki.igris.common.link.InformacoesTokenDto;
import com.datamonki.igris.common.response.ApiResponse;
import com.datamonki.igris.security.CustomUserDetailService;
import com.datamonki.igris.usuario.dto.UsuarioComEmailDto;
import com.datamonki.igris.usuario.dto.UsuarioDto;
import com.datamonki.igris.usuario.dto.UsuarioOverViewDto;
import com.datamonki.igris.usuario.dto.UsuarioProfessorCompletoDto;
import com.datamonki.igris.usuario.dto.UsuarioSecurityDto;
import com.datamonki.igris.usuario.model.PerfilEnum;
import com.datamonki.igris.usuario.model.Usuario;
import com.datamonki.igris.usuario.service.ProfessorService;
import com.datamonki.igris.usuario.service.UsuarioService;

@RestController
@RequestMapping("/professor")
public class ProfessorController {
	@Autowired
	private ProfessorService professorService;

	@Autowired
	private UsuarioService usuarioService;

	private static final Logger logger = LoggerFactory.getLogger(ProfessorController.class);

	private UsuarioSecurityDto usuarioLogado() {
		return CustomUserDetailService.getAuthenticatedUser();
	}

	@GetMapping("/{idInstituicao}")
	@PreAuthorize("hasRole('ACESSO_ADMIN')")
	public ResponseEntity<Object> getAllProfessorForAnyInstitution(@PathVariable Integer idInstituicao) {
		List<UsuarioOverViewDto> usuarios = professorService.getAllUsuariosProfessor(idInstituicao);
		ApiResponse<List<UsuarioOverViewDto>> response = ApiResponse.successForList("Usuários encontrados com sucesso",
				usuarios);

		return ResponseEntity.status(HttpStatus.OK).body(response);
	}

	@PreAuthorize("hasRole('ACESSO_ADMIN') or hasRole('ACESSO_COORDENADOR')")
	@GetMapping
	public ResponseEntity<Object> getAllProfessorForOwnInstitution() {
		UsuarioSecurityDto usuario = usuarioLogado();
		logger.info(usuario.getPerfilAtivo());
		List<UsuarioOverViewDto> usuarios = professorService.getAllUsuariosProfessor(usuario.getIdInstituicao());
		ApiResponse<List<UsuarioOverViewDto>> response = ApiResponse.successForList("Usuários encontrados com sucesso",
				usuarios);

		return ResponseEntity.status(HttpStatus.OK).body(response);
	}

	@PreAuthorize("hasAnyAuthority('ACESSO_ADMIN','ACESSO_COORDENADOR')")
	@PostMapping
	public ResponseEntity<Object> saveProfessorForOwnInstitution(@RequestBody UsuarioComEmailDto usuarioDto) {
		UsuarioSecurityDto usuarioLogado = usuarioLogado();

		Usuario usuario = usuarioService.saveComPerfil(usuarioDto, PerfilEnum.ACESSO_PROFESSOR,
				usuarioLogado.getIdInstituicao());
		ApiResponse<Usuario> response = ApiResponse.success("Usuário criado com sucesso", usuario);

		return ResponseEntity.status(HttpStatus.CREATED).body(response);
	}

	@PreAuthorize("hasRole('ACESSO_ADMIN') or hasRole('ACESSO_COORDENADOR')")
	@GetMapping("completo/{idUsuario}")
	public ResponseEntity<Object> getProfessorCompletoByIdUsuario(@PathVariable Integer idUsuario) {
		UsuarioSecurityDto usuarioLogado = usuarioLogado();
		logger.info(usuarioLogado.getPerfilAtivo());
		UsuarioProfessorCompletoDto usuario = professorService.getUsuarioProfessorCompleto(idUsuario,
				usuarioLogado.getIdInstituicao());
		ApiResponse<UsuarioProfessorCompletoDto> response = ApiResponse.success("Usuários encontrados com sucesso",
				usuario);

		return ResponseEntity.status(HttpStatus.OK).body(response);
	}

	@GetMapping("/link-cadastro/professores")
	public ResponseEntity<ApiResponse<String>> getLinkCadastroProfessores() {
		String link = usuarioService.gerarLinkCadastroProfessores();
		ApiResponse<String> response = new ApiResponse.Builder<String>(HttpStatus.OK.value(),
				"Usuários encontrados com sucesso").data(link).build();
		return ResponseEntity.status(HttpStatus.OK).body(response);
	}

	@PreAuthorize("hasRole('ACESSO_COORDENADOR')")
	@GetMapping("/inativos")
	public ResponseEntity<Object> getAllProfessoresInativosDaPropriaInstituicao() {
		UsuarioSecurityDto usuario = usuarioLogado();
		List<UsuarioOverViewDto> usuarios = professorService.getAllUsuariosProfessorInativo(usuario.getIdInstituicao());
		ApiResponse<List<UsuarioOverViewDto>> response = ApiResponse
				.successForList("professores com perfil inativo na instituicão encontrados com sucesso", usuarios);
		return ResponseEntity.status(HttpStatus.OK).body(response);
	}

	@PreAuthorize("hasAnyAuthority('ACESSO_ADMIN','ACESSO_COORDENADOR')")
	@PostMapping("/ativar")
	public ResponseEntity<Object> ativarPerfilDoProfessorDaPropriaInstituicao(@RequestParam String login) {
		UsuarioSecurityDto usuarioLogado = usuarioLogado();
		professorService.atualizarStatusProfessor(login, usuarioLogado.getIdInstituicao(), true);
		ApiResponse<Void> response = ApiResponse.success("Perfil do usuário ativado com sucesso");
		return ResponseEntity.status(HttpStatus.CREATED).body(response);
	}

}
