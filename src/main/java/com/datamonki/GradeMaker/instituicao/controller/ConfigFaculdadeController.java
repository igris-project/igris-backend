package com.datamonki.GradeMaker.instituicao.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.datamonki.GradeMaker.common.response.ApiResponse;
import com.datamonki.GradeMaker.instituicao.service.ConfigFaculdadeService;
import com.datamonki.GradeMaker.usuario.dto.ConfigDto;



@RestController
@RequestMapping("/config")
public class ConfigFaculdadeController {

    @Autowired
    private ConfigFaculdadeService configFaculdadeService;


    // Buscar configuração por ID
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse> getById(@PathVariable Integer id) {
        return configFaculdadeService.getById(id);
    }

    // Listar todas as configurações
    @GetMapping
    public ResponseEntity<ApiResponse> getAll() {
        return configFaculdadeService.getAll();
    }

    
}
