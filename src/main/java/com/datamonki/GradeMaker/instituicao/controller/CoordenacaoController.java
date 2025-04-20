package com.datamonki.GradeMaker.instituicao.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.datamonki.GradeMaker.common.response.ApiResponse;
import com.datamonki.GradeMaker.instituicao.dto.CoordenacaoDto;
import com.datamonki.GradeMaker.instituicao.service.CoordenacaoService;

// Classe que representa o controller, responsável pelas requisições de coordenação para a API
@RestController
@RequestMapping("/coordenacao")
public class CoordenacaoController {

    @Autowired
    private CoordenacaoService coordenacaoService;

    // Endpoint para criar uma coordenação
    @PostMapping
    @PreAuthorize("hasAnyAuthority('ACESSO_ADMIN')")
    public ResponseEntity<ApiResponse> create(@RequestBody CoordenacaoDto coordenacaoDto, @RequestBody Integer idInstituicao) {
        return coordenacaoService.create(coordenacaoDto, idInstituicao);
    }

    // Endpoint para buscar uma coordenação por ID
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse> getById(@PathVariable Integer id) {
        return coordenacaoService.getById(id);
    }

    // Endpoint para listar todas as coordenações
    @GetMapping
    public ResponseEntity<ApiResponse> getAll() {
        return coordenacaoService.getAll();
    }


    // Endpoint para atualizar uma coordenação
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ACESSO_ADMIN', 'ACESSO_COORDENADOR')")
    public ResponseEntity<ApiResponse> update(@PathVariable Integer id, @RequestBody CoordenacaoDto coordenacaoDto, @RequestBody Integer idInstituicao) {
        return coordenacaoService.update(id, coordenacaoDto, idInstituicao);
    }

    // Endpoint para deletar uma coordenação pelo ID
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ACESSO_ADMIN', 'ACESSO_COORDENADOR')")
    public ResponseEntity<ApiResponse> delete(@PathVariable Integer id) {
        return coordenacaoService.deleteById(id);
    }

    // Endpoint para deletar todas as coordenações (em caso de limpeza de dados, por exemplo)
    @DeleteMapping
    @PreAuthorize("hasAnyAuthority('ACESSO_ADMIN', 'ACESSO_COORDENADOR')")
    public ResponseEntity<ApiResponse> deleteAll() {
        return coordenacaoService.deleteAll();
    }
}
