package com.datamonki.igris.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.datamonki.igris.academico.model.DiaSemana;
import com.datamonki.igris.academico.model.Disciplina;
import com.datamonki.igris.academico.model.Turno;
import com.datamonki.igris.academico.service.DiaSemanaService;
import com.datamonki.igris.academico.service.DisciplinaService;
import com.datamonki.igris.academico.service.TurnoService;
import com.datamonki.igris.common.response.ApiResponse;

@RestController
@RequestMapping("/public")
public class PublicController {

	@Autowired
	private DisciplinaService disciplinaService;

	@Autowired
	private TurnoService turnoService;

	@Autowired
	private DiaSemanaService diaSemanaService;

	@GetMapping
	public String home() {
		return "ARISE";
	}

	@GetMapping("/disciplinas")
	public ResponseEntity<ApiResponse<List<Disciplina>>> getAllDisciplinas() {
		List<Disciplina> disciplinas = disciplinaService.getAllDisciplinas();
		ApiResponse<List<Disciplina>> response = ApiResponse.successForList("Disciplinas encontradas com sucesso", disciplinas);
		return ResponseEntity.status(HttpStatus.OK).body(response);
	}

	@GetMapping("/turnos")
	public ResponseEntity<ApiResponse<List<Turno>>> getAllTurnos() {
		List<Turno> turnos = turnoService.getAll();
		ApiResponse<List<Turno>> response = ApiResponse.successForList("Turnos encontrados com sucesso", turnos);
		return ResponseEntity.status(HttpStatus.OK).body(response);
	}

	@GetMapping("/dias-semana")
	public ResponseEntity<ApiResponse<List<DiaSemana>>> getAllDiasSemana() {
		List<DiaSemana> diasSemana = diaSemanaService.getAll();
		ApiResponse<List<DiaSemana>> response = ApiResponse.successForList("Dias da semana encontrados com sucesso", diasSemana);
		return ResponseEntity.status(HttpStatus.OK).body(response);
	}
}
