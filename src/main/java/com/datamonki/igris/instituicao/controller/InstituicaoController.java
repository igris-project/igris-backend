package com.datamonki.igris.instituicao.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam; // Importado
import org.springframework.web.bind.annotation.RestController;

import com.datamonki.igris.common.response.ApiResponse;
import com.datamonki.igris.instituicao.dto.InstituicaoDto;
import com.datamonki.igris.instituicao.model.Instituicao;
import com.datamonki.igris.instituicao.service.InstituicaoService;

/**
 * Controller para gerenciar entidades Instituicao.
 * Operações de escrita requerem ACESSO_ADMIN.
 * Operações de leitura requerem autenticação.
 */
@RestController
@RequestMapping("/instituicao")
public class InstituicaoController {

    private final InstituicaoService instituicaoService;

    @Autowired // Injeção via construtor
    public InstituicaoController(InstituicaoService instituicaoService) {
        this.instituicaoService = instituicaoService;
    }

    /**
     * Cria uma nova instituição.
     * @param instituicaoDto DTO com os dados da instituição.
     * @return ResponseEntity com a instituição criada.
     */
    @PostMapping
    @PreAuthorize("hasAuthority('ACESSO_ADMIN')")
    public ResponseEntity<ApiResponse<Instituicao>> createInstituicao(@RequestBody InstituicaoDto instituicaoDto) {
        Instituicao instituicao = instituicaoService.createInstituicao(instituicaoDto);
        ApiResponse<Instituicao> response = ApiResponse.success("Instituição criada com sucesso", instituicao);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Obtém uma instituição pelo seu ID.
     * @param id O ID da instituição.
     * @return ResponseEntity com a instituição encontrada.
     */
    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()") // Qualquer usuário autenticado pode ver
    public ResponseEntity<ApiResponse<Instituicao>> getInstituicaoById(@PathVariable Integer id) {
        Instituicao instituicao = instituicaoService.getInstituicaoById(id);
        ApiResponse<Instituicao> response = ApiResponse.success("Instituição encontrada com sucesso", instituicao);
        return ResponseEntity.ok(response);
    }

    /**
     * Lista todas as instituições cadastradas.
     * @return ResponseEntity com a lista de instituições.
     */
    @GetMapping
    @PreAuthorize("isAuthenticated()") // Qualquer usuário autenticado pode ver
    public ResponseEntity<ApiResponse<List<Instituicao>>> getAllInstituicoes() {
        List<Instituicao> instituicoes = instituicaoService.getAllInstituicoes(); // Nome do método corrigido
        ApiResponse<List<Instituicao>> response = ApiResponse.successForList("Instituições encontradas com sucesso", instituicoes);
        return ResponseEntity.ok(response);
    }

    // Endpoint getInstituicaoByNome REMOVIDO

    /**
     * Atualiza uma instituição existente.
     * @param id O ID da instituição a ser atualizada.
     * @param instituicaoDto DTO com os novos dados.
     * @return ResponseEntity com a instituição atualizada.
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('ACESSO_ADMIN')")
    public ResponseEntity<ApiResponse<Instituicao>> updateInstituicao(@PathVariable Integer id, @RequestBody InstituicaoDto instituicaoDto) {
        Instituicao instituicao = instituicaoService.updateInstituicao(id, instituicaoDto);
        ApiResponse<Instituicao> response = ApiResponse.success("Instituição atualizada com sucesso", instituicao);
        return ResponseEntity.ok(response);
    }

    /**
     * Deleta uma instituição pelo seu ID.
     * @param id O ID da instituição a ser deletada.
     * @return ResponseEntity com a instituição deletada.
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ACESSO_ADMIN')")
    public ResponseEntity<ApiResponse<Instituicao>> deleteInstituicaoById(@PathVariable Integer id) { // Nome do método corrigido
        Instituicao instituicao = instituicaoService.deleteInstituicaoById(id); // Nome do método corrigido
        ApiResponse<Instituicao> response = ApiResponse.success("Instituição deletada com sucesso", instituicao);
        return ResponseEntity.ok(response);
    }

    /**
     * Deleta todas as instituições.
     * @return ResponseEntity com a lista das instituições deletadas.
     */
    @DeleteMapping
    @PreAuthorize("hasAuthority('ACESSO_ADMIN')")
    public ResponseEntity<ApiResponse<List<Instituicao>>> deleteAllInstituicoes() { // Nome do método corrigido
        List<Instituicao> instituicoes = instituicaoService.deleteAllInstituicoes(); // Nome do método corrigido
        ApiResponse<List<Instituicao>> response = ApiResponse.successForList("Instituições deletadas com sucesso", instituicoes);
        return ResponseEntity.ok(response);
    }
}

