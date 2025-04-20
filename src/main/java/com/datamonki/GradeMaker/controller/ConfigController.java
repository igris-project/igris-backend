package com.datamonki.GradeMaker.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.datamonki.GradeMaker.dto.ConfigDto;
import com.datamonki.GradeMaker.response.ApiResponse;
import com.datamonki.GradeMaker.service.ConfigService;

@RestController
@RequestMapping("/config")
public class ConfigController {

    @Autowired
    private ConfigService configService;

    // Criar nova configuração
    @PostMapping
    @PreAuthorize("hasAuthority('ACESSO_ADMIN')")
    public ResponseEntity<ApiResponse> create(@RequestBody ConfigDto configDto) {
        return configService.create(configDto);
    }

    // Buscar configuração por ID
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse> getById(@PathVariable Integer id) {
        return configService.getById(id);
    }

    // Listar todas as configurações
    @GetMapping
    public ResponseEntity<ApiResponse> getAll() {
        return configService.getAll();
    }

    // Atualizar uma configuração
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('ACESSO_ADMIN')")
    public ResponseEntity<ApiResponse> update(@PathVariable Integer id, @RequestBody ConfigDto configDto) {
        return configService.update(id, configDto);
    }

    // Deletar uma configuração específica
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ACESSO_ADMIN')")
    public ResponseEntity<ApiResponse> deleteById(@PathVariable Integer id) {
        return configService.deleteById(id);
    }

    // Deletar todas as configurações
    @DeleteMapping
    @PreAuthorize("hasAuthority('ACESSO_ADMIN')")
    public ResponseEntity<ApiResponse> deleteAll() {
        return configService.deleteAll();
    }
}
