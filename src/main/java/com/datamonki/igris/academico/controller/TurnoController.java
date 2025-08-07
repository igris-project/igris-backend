package com.datamonki.igris.academico.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.datamonki.igris.academico.model.Turno;
import com.datamonki.igris.academico.service.TurnoService;
import com.datamonki.igris.common.response.ApiResponse;

@RestController
@RequestMapping("/turno")
public class TurnoController {
	
	@Autowired
	private TurnoService turnoService;
	
	
    @GetMapping
	public ResponseEntity<Object> getAll(){ 
        List<Turno> turnos = turnoService.getAll();

        ApiResponse<List<Turno>> response = ApiResponse.successForList("Turnos encontrados com sucesso", turnos);
            
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }
	
}
