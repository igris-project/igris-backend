package com.datamonki.igris.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.datamonki.igris.academico.dto.CursoDto;
import com.datamonki.igris.academico.model.Curso;
import com.datamonki.igris.academico.service.CursoService;
import com.datamonki.igris.common.dynamicsetting.model.ConfigSistema;
import com.datamonki.igris.common.dynamicsetting.service.ConfigSistemaService;
import com.datamonki.igris.common.response.ApiResponse;
import com.datamonki.igris.instituicao.dto.CoordenacaoDto;
import com.datamonki.igris.instituicao.dto.CoordenacaoVinculoDto;
import com.datamonki.igris.instituicao.model.Coordenacao;
import com.datamonki.igris.instituicao.model.CoordenacaoVinculo;
import com.datamonki.igris.instituicao.model.CoordenadorCursoInstituicao;
import com.datamonki.igris.instituicao.dto.CoordenadorCursoInstituicaoDto;
import com.datamonki.igris.instituicao.service.CoordenacaoService;
import com.datamonki.igris.instituicao.service.CoordenacaoVinculoService;
import com.datamonki.igris.instituicao.service.CoordenadorCursoInstituicaoService;
import com.datamonki.igris.instituicao.dto.CoordenacaoComResponsaveisDto;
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
 * Requer autoridade ACESSO_INSTITUICAO.
 */
@RestController
@RequestMapping("/adm-instituicao")
@PreAuthorize("hasAuthority('ACESSO_INSTITUICAO')")
public class AdminInstituicaoController {

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private UsuarioPerfilService usuarioPerfilService;

    @Autowired
    private CursoService cursoService;
    
    @Autowired
    private CoordenacaoService coordenacaoService;
    
    @Autowired
    private CoordenacaoVinculoService coordenacaoVinculoService;

    @Autowired
    private CoordenadorCursoInstituicaoService coordenadorCursoInstituicaoService;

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
     * Lista todos os coordenadores (visão simplificada) de uma instituição.
     */
    @GetMapping("/coordenadores")
    public ResponseEntity<ApiResponse<List<UsuarioOverViewDto>>> getAllCoordenadores(@RequestParam Integer idInstituicao) {
        List<UsuarioOverViewDto> usuarios = usuarioService.getAllUsuariosCoordenador(idInstituicao);
        return ResponseEntity.ok(ApiResponse.success("Coordenadores encontrados", usuarios));
    }

    /**
     * Lista todos os professores (visão simplificada) de uma instituição.
     */
    @GetMapping("/professores")
    public ResponseEntity<ApiResponse<List<UsuarioOverViewDto>>> getAllProfessores(@RequestParam Integer idInstituicao) {
        List<UsuarioOverViewDto> usuarios = usuarioService.getAllUsuariosProfessor(idInstituicao);
        return ResponseEntity.ok(ApiResponse.success("Professores encontrados", usuarios));
    }

    /**
     * Cria um novo usuário com perfil de Administrador (ACESSO_INSTITUICAO).
     * Assume instituição padrão ID 1 (GRADE MAKER).
     * @param usuarioDto DTO com dados do novo administrador.
     * @return ResponseEntity com o usuário criado.
     */
    @PostMapping("/usuarios/admin")
    public ResponseEntity<ApiResponse<Usuario>> createAdmin(@RequestBody UsuarioComEmailDto usuarioDto) {
        Usuario usuario = usuarioService.createUsuarioComPerfil(usuarioDto, PerfilEnum.ACESSO_INSTITUICAO, 1);
        ApiResponse<Usuario> response = new ApiResponse.Builder<Usuario>(HttpStatus.CREATED.value(),
                "Administrador criado com sucesso").data(usuario).build();
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Cria um novo usuário com perfil de Coordenador (ACESSO_COORDENADOR).
     */
    @PostMapping("/usuarios/coordenador")
    public ResponseEntity<ApiResponse<Usuario>> createCoordenador(@RequestBody UsuarioComEmailDto usuarioDto) {
        Usuario usuario = usuarioService.createUsuarioComPerfil(usuarioDto, PerfilEnum.ACESSO_COORDENADOR, 1);
        ApiResponse<Usuario> response = ApiResponse.success("Coordenador criado com sucesso", usuario);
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
    
    // =========== Curso (leitura catálogo global) ===========
    @GetMapping("/cursos")
    public ResponseEntity<ApiResponse<List<Curso>>> getAllCursos() {
        List<Curso> cursos = cursoService.getAllCursos();
        return ResponseEntity.ok(ApiResponse.success("Cursos recuperados", cursos));
    }

    // =========== Coordenação ===========

    /**
     * Retorna as coordenações já vinculadas a esta instituição (com responsáveis).
     */
    @GetMapping("/coordenacoes")
    public ResponseEntity<ApiResponse<List<CoordenacaoComResponsaveisDto>>> getAllCoordenacoes(@RequestParam Integer idInstituicao) {
        List<CoordenacaoComResponsaveisDto> coordenacoes = coordenacaoService.getAllCoordenacoesComResponsaveis(idInstituicao);
        return ResponseEntity.ok(ApiResponse.success("Coordenações recuperadas", coordenacoes));
    }

    /**
     * Retorna o catálogo global de coordenações (para o modal de seleção).
     */
    @GetMapping("/coordenacoes/catalogo")
    public ResponseEntity<ApiResponse<List<Coordenacao>>> getCatalogoCoordenacoes() {
        List<Coordenacao> coordenacoes = coordenacaoService.getAllCoordenacoes();
        return ResponseEntity.ok(ApiResponse.success("Catálogo de coordenações recuperado", coordenacoes));
    }

    /**
     * Vincula uma coordenação existente a esta instituição inserindo um registro na tabela coordenacao_vinculo
     * sem professor atribuído (prioridade 0 indica vínculo institucional genérico).
     */
    @PostMapping("/coordenacoes/vincular")
    public ResponseEntity<ApiResponse<String>> vincularCoordenacao(
            @RequestParam Integer idCoordenacao,
            @RequestParam Integer idInstituicao) {
        coordenacaoService.vincularCoordenacaoAInstituicao(idCoordenacao, idInstituicao);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Coordenação vinculada à instituição com sucesso", null));
    }

    // =========== Vínculo de Coordenação ===========
    @PostMapping("/vinculos-coordenacao")
    public ResponseEntity<ApiResponse<CoordenacaoVinculo>> createVinculo(@RequestBody CoordenacaoVinculoDto dto) {
        CoordenacaoVinculo vinculo = coordenacaoVinculoService.createVinculo(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Vínculo criado com sucesso", vinculo));
    }

    @DeleteMapping("/vinculos-coordenacao/{id}")
    public ResponseEntity<ApiResponse<CoordenacaoVinculo>> deleteVinculo(@PathVariable Integer id) {
        CoordenacaoVinculo vinculo = coordenacaoVinculoService.deleteVinculo(id);
        return ResponseEntity.ok(ApiResponse.success("Vínculo deletado com sucesso", vinculo));
    }

    @GetMapping("/vinculos-coordenacao/usuario/{idUsuario}")
    public ResponseEntity<ApiResponse<List<CoordenacaoVinculo>>> getVinculosByUsuario(@PathVariable Long idUsuario) {
        List<CoordenacaoVinculo> vinculos = coordenacaoVinculoService.getVinculosByUsuario(idUsuario);
        return ResponseEntity.ok(ApiResponse.success("Vínculos recuperados com sucesso", vinculos));
    }

    @GetMapping("/vinculos-coordenacao/coordenacao/{idCoordenacao}")
    public ResponseEntity<ApiResponse<List<CoordenacaoVinculo>>> getVinculosByCoordenacao(@PathVariable Integer idCoordenacao) {
        List<CoordenacaoVinculo> vinculos = coordenacaoVinculoService.getVinculosByCoordenacao(idCoordenacao);
        return ResponseEntity.ok(ApiResponse.success("Vínculos recuperados com sucesso", vinculos));
    }

    @GetMapping("/vinculos-coordenacao/instituicao/{idInstituicao}")
    public ResponseEntity<ApiResponse<List<CoordenacaoVinculo>>> getVinculosByInstituicao(@PathVariable Integer idInstituicao) {
        List<CoordenacaoVinculo> vinculos = coordenacaoVinculoService.getVinculosByInstituicao(idInstituicao);
        return ResponseEntity.ok(ApiResponse.success("Vínculos recuperados com sucesso", vinculos));
    }

    // =========== Vínculo Coordenador-Curso-Instituição ===========
    @PostMapping("/coordenador-vinculos")
    public ResponseEntity<ApiResponse<CoordenadorCursoInstituicao>> createCoordenadorVinculo(@RequestBody CoordenadorCursoInstituicaoDto dto) {
        CoordenadorCursoInstituicao vinculo = coordenadorCursoInstituicaoService.createVinculo(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Vínculo do coordenador criado com sucesso", vinculo));
    }

    @DeleteMapping("/coordenador-vinculos/{id}")
    public ResponseEntity<ApiResponse<CoordenadorCursoInstituicao>> deleteCoordenadorVinculo(@PathVariable Integer id) {
        CoordenadorCursoInstituicao vinculo = coordenadorCursoInstituicaoService.deleteVinculoById(id);
        return ResponseEntity.ok(ApiResponse.success("Vínculo do coordenador deletado com sucesso", vinculo));
    }

    @GetMapping("/coordenador-vinculos/usuario/{idUsuario}")
    public ResponseEntity<ApiResponse<List<CoordenadorCursoInstituicao>>> getCoordenadorVinculosByUsuario(
            @PathVariable Long idUsuario, 
            @RequestParam Integer idInstituicao) {
        List<CoordenadorCursoInstituicao> vinculos = coordenadorCursoInstituicaoService.getVinculosByUsuarioIdAndInstituicaoId(idUsuario, idInstituicao);
        return ResponseEntity.ok(ApiResponse.success("Vínculos do coordenador recuperados com sucesso", vinculos));
    }

}
