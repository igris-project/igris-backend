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
import com.datamonki.GradeMaker.instituicao.dto.InstituicaoDto;
import com.datamonki.GradeMaker.instituicao.service.InstituicaoService;

@RestController
@RequestMapping("/instituicao")
public class InstituicaoController {

    @Autowired
    private InstituicaoService instituicaoService;

    // Endpoint para criar uma nova instituição
    @PostMapping

    public ResponseEntity<ApiResponse> create(@RequestBody InstituicaoDto instituicaoDto) {
        return instituicaoService.create(instituicaoDto);
    }

    // Endpoint para obter uma instituição pelo ID
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse> getById(@PathVariable Integer id) {
        return instituicaoService.getById(id);
    }

    // Endpoint para obter todas as instituições
    @GetMapping
    public ResponseEntity<ApiResponse> getAll() {
        return instituicaoService.getAll();
    }

    // Endpoint para obter instituição pelo nome
    @GetMapping("/nome/{nome}")
    public ResponseEntity<ApiResponse> getByNome(@PathVariable String nome) {
        return instituicaoService.getByNome(nome);
    }

    // Endpoint para atualizar uma instituição existente
    @PutMapping("/{id}")
   
    public ResponseEntity<ApiResponse> update(@PathVariable Integer id, @RequestBody InstituicaoDto instituicaoDto) {
        return instituicaoService.update(id, instituicaoDto);
    }

    // Endpoint para deletar uma instituição pelo ID
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse> deleteById(@PathVariable Integer id) {
        return instituicaoService.deleteById(id);
    }

    // Endpoint para deletar todas as instituições
    @DeleteMapping
    public ResponseEntity<ApiResponse> deleteAll() {
        return instituicaoService.deleteAll();
    }
}
