package com.datamonki.igris.usuario.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*; // Usar wildcard para imports do web

import com.datamonki.igris.common.link.dto.InformacoesTokenDto;
// import com.datamonki.igris.common.link.dto.ValidacaoLinkDto; // Não usado diretamente aqui
import com.datamonki.igris.common.response.ApiResponse;
import com.datamonki.igris.usuario.dto.UsuarioComEmailDto;
import com.datamonki.igris.usuario.dto.UsuarioDto;
// import com.datamonki.igris.usuario.dto.UsuarioSecurityDto; // Não usado aqui
import com.datamonki.igris.usuario.model.Usuario;
import com.datamonki.igris.usuario.service.UsuarioService;

/**
 * Controller para endpoints públicos relacionados a usuários,
 * como registro e validação/uso de links.
 */
@RestController
@RequestMapping("/public/usuarios")
public class PublicUsuarioController {

	private final UsuarioService usuarioService;

	@Autowired
	public PublicUsuarioController(UsuarioService usuarioService) {
		this.usuarioService = usuarioService;
	}

	/**
	 * Endpoint público para criar um novo usuário básico.
	 * O perfil padrão (ACESSO_COMUM) é associado via trigger no banco.
	 * @param usuarioDto DTO com login, nome e senha.
	 * @return ResponseEntity com o usuário criado.
	 */
	@PostMapping
	public ResponseEntity<ApiResponse<Usuario>> createUsuarioPublico(@RequestBody UsuarioDto usuarioDto) {
		Usuario usuario = usuarioService.createUsuario(usuarioDto);
		ApiResponse<Usuario> response = new ApiResponse.Builder<Usuario>(HttpStatus.CREATED.value(),
				"Usuário criado com sucesso").data(usuario).build();
		return ResponseEntity.status(HttpStatus.CREATED).body(response);
	}

	/**
	 * Endpoint público para registrar um professor usando um token de link válido.
	 * @param token O token JWT recebido no link.
	 * @param usuarioDto DTO com os dados do professor (login, nome, senha, email).
	 * @return ResponseEntity com as informações do token (se bem-sucedido).
	 */
	@PostMapping("/link/cadastro-professor/{token}")
	public ResponseEntity<ApiResponse<InformacoesTokenDto>> registrarProfessorViaLink(@PathVariable String token,
			@RequestBody UsuarioComEmailDto usuarioDto) {
		InformacoesTokenDto infoToken = usuarioService.validarTokenECadastrarProfessor(token, usuarioDto);
		ApiResponse<InformacoesTokenDto> response = ApiResponse.success("Professor registrado com sucesso", infoToken);
		return ResponseEntity.status(HttpStatus.CREATED).body(response);
	}

	/**
	 * Endpoint público para validar se um token de cadastro de professor é válido (tipo, assinatura, expiração, existência).
	 * Usado geralmente antes de exibir o formulário de cadastro.
	 * @param token O token JWT recebido no link.
	 * @return ResponseEntity indicando se o token é válido ou não.
	 */
	@PostMapping("/link/validar-token-professor/{token}") // Usar POST é mais semântico para validação que pode ter "efeitos" (embora aqui não tenha)
	public ResponseEntity<ApiResponse<Boolean>> validarTokenCadastroProfessor(@PathVariable String token) {
		boolean resultado = usuarioService.isTokenCadastroProfessorValido(token);
		String mensagem = resultado ? "Token válido para cadastro de professor." : "Token inválido ou expirado.";
		ApiResponse<Boolean> response = new ApiResponse.Builder<Boolean>(HttpStatus.OK.value(), mensagem).data(resultado).build();
		return ResponseEntity.status(HttpStatus.OK).body(response);
	}

}
