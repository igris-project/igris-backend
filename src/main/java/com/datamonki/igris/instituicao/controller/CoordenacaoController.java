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
import com.datamonki.igris.instituicao.dto.CoordenacaoDto;
import com.datamonki.igris.instituicao.model.Coordenacao;
import com.datamonki.igris.instituicao.service.CoordenacaoService;

@RestController
@RequestMapping("/coordenacao")
public class CoordenacaoController {

    @Autowired
    private CoordenacaoService coordenacaoService;

    // Endpoint para criar uma coordenação
    @PostMapping
    @PreAuthorize("hasAnyAuthority('ACESSO_ADMIN')")
    public ResponseEntity<Object> createCoordenacao(@RequestBody CoordenacaoDto coordenacaoDto,
            @RequestParam Integer idInstituicao) { // CORRIGIDO: idInstituicao como @RequestParam
        Coordenacao coordenacao = coordenacaoService.createCoordenacao(coordenacaoDto, idInstituicao);
        ApiResponse<Coordenacao> response = ApiResponse.success("Coordenação criada com sucesso", coordenacao);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Endpoint para buscar uma coordenação por ID
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ACESSO_ADMIN', 'ACESSO_COORDENADOR')")
    public ResponseEntity<Object> getCoordenacaoById(@PathVariable Integer id) {
        Coordenacao coordenacao = coordenacaoService.getCoordenacaoById(id);
        ApiResponse<Coordenacao> response = ApiResponse.success("Coordenação encontrada com sucesso", coordenacao);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    // Endpoint para listar todas as coordenações
    @GetMapping
    @PreAuthorize("hasAnyAuthority('ACESSO_ADMIN', 'ACESSO_COORDENADOR')")
    public ResponseEntity<Object> getAllCoordenacoes() {
        List<Coordenacao> coordenacoes = coordenacaoService.getAllCoordenacoes();
        ApiResponse<List<Coordenacao>> response = ApiResponse.successForList("Coordenações encontradas com sucesso",
                coordenacoes);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    // Endpoint para atualizar uma coordenação
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ACESSO_ADMIN')")
    public ResponseEntity<Object> updateCoordenacao(@PathVariable Integer id, @RequestBody CoordenacaoDto coordenacaoDto,
            @RequestParam Integer idInstituicao) {
        Coordenacao coordenacao = coordenacaoService.updateCoordenacao(id, coordenacaoDto, idInstituicao);
        ApiResponse<Coordenacao> response = ApiResponse.success("Coordenação atualizada com sucesso", coordenacao);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    // Endpoint para deletar uma coordenação pelo ID
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ACESSO_ADMIN')")
    public ResponseEntity<Object> deleteCoordenacaoById(@PathVariable Integer id) {
        Coordenacao coordenacao = coordenacaoService.deleteCoordenacaoById(id);
        ApiResponse<Coordenacao> response = ApiResponse.success("Coordenação deletada com sucesso", coordenacao);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    // Endpoint para deletar todas as coordenações
    @DeleteMapping
    @PreAuthorize("hasAnyAuthority('ACESSO_ADMIN')")
    public ResponseEntity<Object> deleteAllCoordenacoes() {
        List<Coordenacao> coordenacoes = coordenacaoService.deleteAllCoordenacoes();
        ApiResponse<List<Coordenacao>> response = ApiResponse.successForList("Coordenações deletadas com sucesso",
                coordenacoes);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }
}
