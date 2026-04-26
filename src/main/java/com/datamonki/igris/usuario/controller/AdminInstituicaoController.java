package com.datamonki.igris.usuario.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.datamonki.igris.common.dynamicsetting.model.ConfigSistema;
import com.datamonki.igris.common.dynamicsetting.service.ConfigSistemaService;
import com.datamonki.igris.common.response.ApiResponse;
import com.datamonki.igris.usuario.dto.UsuarioComEmailDto;
import com.datamonki.igris.usuario.dto.UsuarioOverViewDto;
import com.datamonki.igris.usuario.dto.UsuarioPerfilDto;
import com.datamonki.igris.usuario.model.PerfilEnum;
import com.datamonki.igris.usuario.model.Usuario;
import com.datamonki.igris.usuario.model.UsuarioPerfil;
import com.datamonki.igris.usuario.service.UsuarioPerfilService;
import com.datamonki.igris.usuario.service.UsuarioService;

/**
 * Controller para ações administrativas gerais relacionadas a usuários e perfis.
 * Requer autoridade ACESSO_ADMIN.
 */
@RestController
@RequestMapping("/adm-instituicao")
@PreAuthorize("hasAuthority('ACESSO_ADMIN')")
public class AdminInstituicaoController {

    private final UsuarioService usuarioService;
    private final UsuarioPerfilService usuarioPerfilService;
    
    @Autowired
    public AdminInstituicaoController(UsuarioService usuarioService, UsuarioPerfilService usuarioPerfilService) {
        this.usuarioService = usuarioService;
        this.usuarioPerfilService = usuarioPerfilService;
    }

    /**
     * Lista todos os usuários do sistema (visão simplificada).
     * @return ResponseEntity com a lista de usuários.
     */
    @GetMapping("/usuarios")
    public ResponseEntity<ApiResponse<List<UsuarioOverViewDto>>> getAllUsuariosSimples() {
        List<UsuarioOverViewDto> usuarios = usuarioService.getAllUsuariosSimples();
        ApiResponse<List<UsuarioOverViewDto>> response = new ApiResponse.Builder<List<UsuarioOverViewDto>>(
                HttpStatus.OK.value(), "Usuários encontrados com sucesso").data(usuarios).build();
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    /**
     * Cria um novo usuário com perfil de Administrador (ACESSO_ADMIN).
     * Assume instituição padrão ID 1 (GRADE MAKER).
     * @param usuarioDto DTO com dados do novo administrador.
     * @return ResponseEntity com o usuário criado.
     */
    @PostMapping("/usuarios/admin")
    public ResponseEntity<ApiResponse<Usuario>> createAdmin(@RequestBody UsuarioComEmailDto usuarioDto) {
        Usuario usuario = usuarioService.createUsuarioComPerfil(usuarioDto, PerfilEnum.ACESSO_ADMIN, 1);
        ApiResponse<Usuario> response = new ApiResponse.Builder<Usuario>(HttpStatus.CREATED.value(),
                "Administrador criado com sucesso").data(usuario).build();
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Adiciona um perfil (role) a um usuário em uma instituição específica.
     * @param dto DTO contendo login do usuário, ID do perfil, ID da instituição e email.
     * @return ResponseEntity com o vínculo UsuarioPerfil criado.
     */
    @PostMapping("/perfis/adicionar")
    public ResponseEntity<ApiResponse<UsuarioPerfil>> adicionarPerfil(@RequestBody UsuarioPerfilDto dto) {
        UsuarioPerfil usuarioPerfil = usuarioPerfilService.adicionarPerfilAoUsuario(dto);
        ApiResponse<UsuarioPerfil> response = new ApiResponse.Builder<UsuarioPerfil>(HttpStatus.CREATED.value(), "Perfil adicionado ao usuário com sucesso").data(usuarioPerfil).build();
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Remove um perfil (role) de um usuário em uma instituição específica.
     * @param login Login do usuário.
     * @param idPerfil ID do perfil a ser removido.
     * @param idInstituicao ID da instituição.
     * @return ResponseEntity indicando sucesso ou falha.
     */
    @DeleteMapping("/perfis/remover")
    public ResponseEntity<ApiResponse<String>> removerPerfil(
            @RequestParam("login") String login,
            @RequestParam("idPerfil") Integer idPerfil,
            @RequestParam("idInstituicao") Integer idInstituicao) {

        UsuarioPerfilDto dto = new UsuarioPerfilDto(login, idPerfil, idInstituicao, null);
        String loginUsuarioAfetado = usuarioPerfilService.removerPerfilDoUsuario(dto);

        ApiResponse<String> response = new ApiResponse.Builder<String>(HttpStatus.OK.value(), "Perfil removido com sucesso do usuário").data(loginUsuarioAfetado).build();
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }
    
    
    
    
}

