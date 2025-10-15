package com.datamonki.igris.usuario.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.datamonki.igris.common.link.InformacoesTokenDto;
import com.datamonki.igris.common.link.ValidacaoLinkDto;
import com.datamonki.igris.common.response.ApiResponse;
import com.datamonki.igris.usuario.dto.UsuarioComEmailDto;
import com.datamonki.igris.usuario.dto.UsuarioDto;
import com.datamonki.igris.usuario.dto.UsuarioSecurityDto;
import com.datamonki.igris.usuario.model.Usuario;
import com.datamonki.igris.usuario.service.UsuarioService;

@RestController
@RequestMapping("/public/usuarios")
public class PublicUsuarioController {

	@Autowired
	private UsuarioService usuarioService;

	@PostMapping
	public ResponseEntity<ApiResponse<Usuario>> save(@RequestBody UsuarioDto usuarioDto) {
		Usuario usuario = usuarioService.save(usuarioDto);
		ApiResponse<Usuario> response = new ApiResponse.Builder<Usuario>(HttpStatus.CREATED.value(),
				"Usuário criado com sucesso").data(usuario).build();

		return ResponseEntity.status(HttpStatus.CREATED).body(response);
	}

	@PostMapping("/link/cadastro-professor/{token}")
	public ResponseEntity<Object> saveProfessorViaLink(@PathVariable String token,
			@RequestBody UsuarioComEmailDto usuarioDto) {

		InformacoesTokenDto usuario = usuarioService.validarTokenCadastrarUserProfessor(token, usuarioDto);
		ApiResponse<InformacoesTokenDto> response = ApiResponse.success("Usuário criado com sucesso", usuario);

		return ResponseEntity.status(HttpStatus.CREATED).body(response);
	}

	@PostMapping("/link/validar-token-professor/{token}")
	public ResponseEntity<Object> validarTokenCadastroProfessor(@PathVariable String token) {

		ValidacaoLinkDto resultado = usuarioService.validarTokenDeCadastroProfessor(token);

		ApiResponse<ValidacaoLinkDto> response;
		if (resultado.resultado()) {
			response = ApiResponse.success("Token válidado", resultado);
		} else {
			response = ApiResponse.success("Token inválidado", resultado);
		}

		return ResponseEntity.status(HttpStatus.CREATED).body(response);
	}

}