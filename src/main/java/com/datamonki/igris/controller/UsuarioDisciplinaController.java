package com.datamonki.igris.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import com.datamonki.igris.common.response.ApiResponse;
import com.datamonki.igris.usuario.dto.UsuarioDisciplinaDto;
import com.datamonki.igris.usuario.dto.UsuarioSecurityDto;
import com.datamonki.igris.usuario.model.UsuarioDisciplina;
import com.datamonki.igris.usuario.service.UsuarioDisciplinaService;

/**
 * Controller responsável pelas operações na entidade de associação UsuarioDisciplina.
 * Define endpoints para criar, listar e deletar vínculos entre usuários (professores) e disciplinas.
 */
@RestController
@RequestMapping("/usuario-disciplina")
public class UsuarioDisciplinaController {

    private final UsuarioDisciplinaService usuarioDisciplinaService;

    @Autowired
    public UsuarioDisciplinaController(UsuarioDisciplinaService usuarioDisciplinaService) {
        this.usuarioDisciplinaService = usuarioDisciplinaService;
    }

    /**
     * Cria um vínculo usuário-disciplina. Acessível por Coordenador ou Admin.
     * @param dto DTO contendo idUsuario (Long) e idDisciplina (Integer).
     * @return ResponseEntity com o vínculo criado.
     */
    @PostMapping("/admin-coordenador")
    @PreAuthorize("hasAnyAuthority('ACESSO_INSTITUICAO', 'ACESSO_COORDENADOR')")
    public ResponseEntity<ApiResponse<UsuarioDisciplina>> createVinculo(@RequestBody UsuarioDisciplinaDto dto) {
        UsuarioDisciplina usuarioDisciplina = usuarioDisciplinaService.createVinculo(dto);
        ApiResponse<UsuarioDisciplina> response = new ApiResponse.Builder<UsuarioDisciplina>(HttpStatus.CREATED.value(), "Vínculo usuário-disciplina criado com sucesso").data(usuarioDisciplina).build();
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    /**
     * Sincroniza (Deleta todos e cria novos) vínculos para um usuário específico (Admin/Coordenador).
     * @param dtos Lista de DTOs. Todos devem pertencer ao MESMO idUsuario.
     * @return ResponseEntity com a lista de vínculos criados.
     */
    @PostMapping("/admin-coordenador/lista")
    @PreAuthorize("hasAnyAuthority('ACESSO_INSTITUICAO', 'ACESSO_COORDENADOR')")
    public ResponseEntity<ApiResponse<List<UsuarioDisciplina>>> createAllVinculosCoordenador(@RequestBody List<UsuarioDisciplinaDto> dtos) {
        List<UsuarioDisciplina> usuarioDisciplinas = usuarioDisciplinaService.createAllVinculosByCoordenador(dtos);
        ApiResponse<List<UsuarioDisciplina>> response = new ApiResponse.Builder<List<UsuarioDisciplina>>(HttpStatus.CREATED.value(), "Vínculos de disciplina salvos com sucesso").data(usuarioDisciplinas).build();
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Cria um vínculo entre o professor logado e uma disciplina. Acessível apenas por Professor.
     * O idUsuario no DTO é ignorado, usa-se o do usuário logado.
     * @param dto DTO contendo idDisciplina (Integer).
     * @param usuarioLogado Usuário autenticado injetado.
     * @return ResponseEntity com o vínculo criado.
     */
    @PostMapping("/professor")
    @PreAuthorize("hasAuthority('ACESSO_PROFESSOR')")
    public ResponseEntity<ApiResponse<UsuarioDisciplina>> createMeuVinculo(@RequestBody UsuarioDisciplinaDto dto, @AuthenticationPrincipal UsuarioSecurityDto usuarioLogado) {
        UsuarioDisciplinaDto dtoCorrigido = new UsuarioDisciplinaDto(usuarioLogado.getId(), dto.idDisciplina());
        UsuarioDisciplina usuarioDisciplina = usuarioDisciplinaService.createVinculoByProfessorLogado(dtoCorrigido); // Usa o método de professor
        ApiResponse<UsuarioDisciplina> response = new ApiResponse.Builder<UsuarioDisciplina>(HttpStatus.CREATED.value(), "Vínculo de preferência criado com sucesso").data(usuarioDisciplina).build();
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Cria/Atualiza todos os vínculos (preferências) do professor logado. Acessível apenas por Professor.
     * Remove vínculos antigos e salva os novos.
     * @param dtos Lista de DTOs contendo idDisciplina (Integer).
     * @param usuarioLogado Usuário autenticado injetado.
     * @return ResponseEntity com a lista de vínculos criados.
     */
    @PostMapping("/professor/lista")
    @PreAuthorize("hasAuthority('ACESSO_PROFESSOR')")
    public ResponseEntity<ApiResponse<List<UsuarioDisciplina>>> createOrUpdateMeusVinculos(@RequestBody List<UsuarioDisciplinaDto> dtos, @AuthenticationPrincipal UsuarioSecurityDto usuarioLogado) {
         List<UsuarioDisciplinaDto> dtosCorrigidos = dtos.stream()
            .map(dto -> new UsuarioDisciplinaDto(usuarioLogado.getId(), dto.idDisciplina()))
            .toList();
        List<UsuarioDisciplina> usuarioDisciplinas = usuarioDisciplinaService.createAllVinculosByProfessorLogado(dtosCorrigidos);
        ApiResponse<List<UsuarioDisciplina>> response = new ApiResponse.Builder<List<UsuarioDisciplina>>(HttpStatus.CREATED.value(), "Preferências de disciplina salvas com sucesso").data(usuarioDisciplinas).build();
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Busca todos os vínculos usuário-disciplina. Acessível por Admin/Coordenador.
     * @return ResponseEntity com a lista de todos os vínculos.
     */
    @GetMapping
    @PreAuthorize("hasAnyAuthority('ACESSO_INSTITUICAO', 'ACESSO_COORDENADOR')")
    public ResponseEntity<ApiResponse<List<UsuarioDisciplina>>> getAllVinculos() {
        List<UsuarioDisciplina> usuarioDisciplinas = usuarioDisciplinaService.getAllVinculos();
        ApiResponse<List<UsuarioDisciplina>> response = new ApiResponse.Builder<List<UsuarioDisciplina>>(HttpStatus.OK.value(), "Vínculos encontrados com sucesso").data(usuarioDisciplinas).build();
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    /**
     * Busca um vínculo específico pelo seu ID. Acessível por Admin/Coordenador.
     * @param id ID do vínculo (Integer).
     * @return ResponseEntity com o vínculo encontrado.
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ACESSO_INSTITUICAO', 'ACESSO_COORDENADOR')")
    public ResponseEntity<ApiResponse<UsuarioDisciplina>> getVinculoById(@PathVariable Integer id) {
        UsuarioDisciplina usuarioDisciplina = usuarioDisciplinaService.getVinculoById(id);
        ApiResponse<UsuarioDisciplina> response = new ApiResponse.Builder<UsuarioDisciplina>(HttpStatus.OK.value(), "Vínculo encontrado com sucesso").data(usuarioDisciplina).build();
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    /**
     * Busca todos os vínculos de um usuário específico. Acessível por Admin/Coordenador.
     * @param idUsuario ID do usuário (Long).
     * @return ResponseEntity com a lista de vínculos do usuário.
     */
    @GetMapping("/usuario")
    @PreAuthorize("hasAnyAuthority('ACESSO_INSTITUICAO', 'ACESSO_COORDENADOR')")
    public ResponseEntity<ApiResponse<List<UsuarioDisciplina>>> getVinculosByUsuarioId(@RequestParam Long idUsuario) {
        List<UsuarioDisciplina> usuarioDisciplinas = usuarioDisciplinaService.getVinculosByUsuarioId(idUsuario);
        ApiResponse<List<UsuarioDisciplina>> response = new ApiResponse.Builder<List<UsuarioDisciplina>>(HttpStatus.OK.value(), "Vínculos encontrados para o usuário").data(usuarioDisciplinas).build();
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

     /**
     * Busca os vínculos (preferências) do professor logado. Acessível por Professor.
     * @param usuarioLogado Usuário autenticado injetado.
     * @return ResponseEntity com a lista de vínculos do professor logado.
     */
    @GetMapping("/minhas")
    @PreAuthorize("hasAuthority('ACESSO_PROFESSOR')")
    public ResponseEntity<ApiResponse<List<UsuarioDisciplina>>> getMeusVinculos(@AuthenticationPrincipal UsuarioSecurityDto usuarioLogado) {
        List<UsuarioDisciplina> usuarioDisciplinas = usuarioDisciplinaService.getVinculosByUsuarioId(usuarioLogado.getId());
        ApiResponse<List<UsuarioDisciplina>> response = new ApiResponse.Builder<List<UsuarioDisciplina>>(HttpStatus.OK.value(), "Suas preferências de disciplina").data(usuarioDisciplinas).build();
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    /**
     * Deleta todos os vínculos usuário-disciplina. Acessível apenas por Admin.
     * @return ResponseEntity com a lista de vínculos deletados.
     */
    @DeleteMapping
    @PreAuthorize("hasAuthority('ACESSO_INSTITUICAO')")
    public ResponseEntity<ApiResponse<List<UsuarioDisciplina>>> deleteAllVinculos() {
        List<UsuarioDisciplina> usuarioDisciplinas = usuarioDisciplinaService.deleteAllVinculos();
        ApiResponse<List<UsuarioDisciplina>> response = new ApiResponse.Builder<List<UsuarioDisciplina>>(HttpStatus.OK.value(), "Todos os vínculos usuário-disciplina foram deletados").data(usuarioDisciplinas).build();
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    /**
     * Deleta um vínculo específico pelo seu ID. Acessível por Admin/Coordenador.
     * @param id ID do vínculo (Integer).
     * @return ResponseEntity com o vínculo deletado.
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ACESSO_INSTITUICAO', 'ACESSO_COORDENADOR')")
    public ResponseEntity<ApiResponse<UsuarioDisciplina>> deleteVinculoById(@PathVariable Integer id) {
        UsuarioDisciplina usuarioDisciplina = usuarioDisciplinaService.deleteVinculoById(id);
        ApiResponse<UsuarioDisciplina> response = new ApiResponse.Builder<UsuarioDisciplina>(HttpStatus.OK.value(), "Vínculo deletado com sucesso").data(usuarioDisciplina).build();
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

     /**
     * Deleta um vínculo específico do professor logado com uma disciplina. Acessível por Professor.
     * @param idDisciplina ID da disciplina (Integer).
     * @param usuarioLogado Usuário autenticado injetado.
     * @return ResponseEntity indicando sucesso.
     */
    @DeleteMapping("/minha-preferencia")
    @PreAuthorize("hasAuthority('ACESSO_PROFESSOR')")
    public ResponseEntity<ApiResponse<Void>> deleteMinhaPreferencia(@RequestParam Integer idDisciplina, @AuthenticationPrincipal UsuarioSecurityDto usuarioLogado) {
        usuarioDisciplinaService.deleteVinculoByUsuarioIdAndDisciplinaId(usuarioLogado.getId(), idDisciplina);
        ApiResponse<Void> response = new ApiResponse.Builder<Void>(HttpStatus.OK.value(), "Preferência de disciplina removida com sucesso").build();
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }


    /**
     * Deleta todos os vínculos de um usuário específico. Acessível por Admin/Coordenador.
     * @param idUsuario ID do usuário (Long).
     * @return ResponseEntity com a lista de vínculos deletados.
     */
    @DeleteMapping("/usuario")
    @PreAuthorize("hasAnyAuthority('ACESSO_INSTITUICAO', 'ACESSO_COORDENADOR')")
    public ResponseEntity<ApiResponse<List<UsuarioDisciplina>>> deleteVinculosByUsuarioId(@RequestParam Long idUsuario) {
        List<UsuarioDisciplina> usuarioDisciplinas = usuarioDisciplinaService.deleteVinculosByUsuarioId(idUsuario);
        ApiResponse<List<UsuarioDisciplina>> response = new ApiResponse.Builder<List<UsuarioDisciplina>>(HttpStatus.OK.value(), "Vínculos do usuário deletados com sucesso").data(usuarioDisciplinas).build();
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    /**
     * Deleta todos os vínculos associados a uma disciplina específica. Acessível por Admin/Coordenador.
     * @param idDisciplina ID da disciplina (Integer).
     * @return ResponseEntity com a lista de vínculos deletados.
     */
    @DeleteMapping("/disciplina")
    @PreAuthorize("hasAnyAuthority('ACESSO_INSTITUICAO', 'ACESSO_COORDENADOR')")
    public ResponseEntity<ApiResponse<List<UsuarioDisciplina>>> deleteVinculosByDisciplinaId(@RequestParam Integer idDisciplina) {
        List<UsuarioDisciplina> usuarioDisciplinas = usuarioDisciplinaService.deleteVinculosByDisciplinaId(idDisciplina);
        ApiResponse<List<UsuarioDisciplina>> response = new ApiResponse.Builder<List<UsuarioDisciplina>>(HttpStatus.OK.value(), "Vínculos da disciplina deletados com sucesso").data(usuarioDisciplinas).build();
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }
}