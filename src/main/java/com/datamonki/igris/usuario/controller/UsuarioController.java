package com.datamonki.igris.usuario.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.datamonki.igris.common.response.ApiResponse;
import com.datamonki.igris.usuario.dto.CurrentUserDto;
import com.datamonki.igris.usuario.dto.UsuarioSecurityDto;
import com.datamonki.igris.usuario.dto.UsuarioTrocaSenhaDto;
import com.datamonki.igris.usuario.service.UsuarioService;

/**
 * Controller para endpoints relacionados às ações do próprio usuário autenticado.
 */
@RestController 
@RequestMapping("/usuario")
public class UsuarioController {

	private final UsuarioService usuarioService;

	@Autowired
	public UsuarioController(UsuarioService usuarioService) {
		this.usuarioService = usuarioService;
	}

	/**
	 * Endpoint para o usuário logado atualizar sua própria senha.
	 * Requer que o usuário esteja autenticado.
	 * @param dto DTO contendo a senha antiga, a nova senha e a confirmação.
	 * @return ResponseEntity indicando sucesso.
	 */
	@PostMapping("/minha-senha")
	@PreAuthorize("isAuthenticated()")
	public ResponseEntity<ApiResponse<Void>> updateMinhaSenha(@RequestBody UsuarioTrocaSenhaDto dto) {
		usuarioService.updateMinhaSenha(dto);
		ApiResponse<Void> response = new ApiResponse.Builder<Void>(HttpStatus.OK.value(),
				"Senha atualizada com sucesso").build();
		return ResponseEntity.ok(response); // Retorna 200 OK
	}

	/**
	 * Endpoint para o usuário logado obter suas informações básicas atuais
	 * (baseado no token JWT ativo).
	 * @param usuarioLogado O objeto UsuarioSecurityDto injetado pelo Spring Security.
	 * @return ResponseEntity com os dados do usuário encapsulados em CurrentUserDto.
	 */
    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<CurrentUserDto>> getMeuPerfil(
            @AuthenticationPrincipal UsuarioSecurityDto usuarioLogado) {
        
        CurrentUserDto currentUser = new CurrentUserDto(usuarioLogado);
        
        boolean precisaTrocar = usuarioService.verificarSenhaPadrao(usuarioLogado.getId());
        currentUser.setPrecisaTrocarSenha(precisaTrocar);

        ApiResponse<CurrentUserDto> response = ApiResponse.success(
                "Dados do usuário recuperados com sucesso", 
                currentUser
        );
        
        return ResponseEntity.ok(response);
    }

}

