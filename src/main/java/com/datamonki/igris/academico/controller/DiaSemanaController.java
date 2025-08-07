package com.datamonki.igris.academico.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.datamonki.igris.academico.model.DiaSemana;
import com.datamonki.igris.academico.service.DiaSemanaService;
import com.datamonki.igris.common.response.ApiResponse;

@RestController
@RequestMapping("/dia-semana")
public class DiaSemanaController {

    @Autowired
    private DiaSemanaService service;

    @GetMapping
    public ResponseEntity<Object> getAll() {
        List<DiaSemana> dias = service.getAll();

        ApiResponse<List<DiaSemana>> response = ApiResponse.successForList("Dias da semana encontrados com sucesso",
                dias);

        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

}
