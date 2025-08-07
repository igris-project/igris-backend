package com.datamonki.igris.instituicao.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.datamonki.igris.common.response.ApiResponse;
import com.datamonki.igris.instituicao.model.ConfigFaculdade;
import com.datamonki.igris.instituicao.service.ConfigFaculdadeService;

@RestController
@RequestMapping("/config")
public class ConfigFaculdadeController {

    @Autowired
    private ConfigFaculdadeService configFaculdadeService;


    // Buscar configuração por ID
    @GetMapping("/{id}")
    public ResponseEntity<Object> getById(@PathVariable Integer id) {

        ConfigFaculdade configFaculdade = configFaculdadeService.getById(id);

        ApiResponse<ConfigFaculdade> response = ApiResponse.success("Configuração encontrada com sucesso", configFaculdade);

        return ResponseEntity.status(HttpStatus.OK).body(response);

    }

    // Listar todas as configurações
    @GetMapping
    public ResponseEntity<Object> getAll() {
        List<ConfigFaculdade> configFaculdades = configFaculdadeService.getAll();

        ApiResponse<List<ConfigFaculdade>> response = ApiResponse.successForList("Configurações encontradas com sucesso", configFaculdades);

        return ResponseEntity.status(HttpStatus.OK).body(response);
    }
    
}
