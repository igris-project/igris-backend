package com.datamonki.igris.academico.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.datamonki.igris.academico.dto.DisponibilidadeDto;
import com.datamonki.igris.academico.dto.DisponibilidadeLimitadaDto;
import com.datamonki.igris.academico.model.Disponibilidade;
import com.datamonki.igris.academico.service.DisponibilidadeService;
import com.datamonki.igris.common.response.ApiResponse;
import com.datamonki.igris.security.CustomUserDetailService;
import com.datamonki.igris.usuario.dto.UsuarioSecurityDto;

@RestController
@RequestMapping("/disponibilidade")
public class DisponibilidadeController {

	@Autowired
	private DisponibilidadeService disponibilidadeService;

	// Faz a requisicao para criar uma disponibilidade
	@PostMapping("/coordenador")
	public ResponseEntity<Object> createByCoordenador(@RequestBody DisponibilidadeDto disponibilidadeDto) {
		Disponibilidade disponibilidade = disponibilidadeService.createByCoordenador(disponibilidadeDto);

		ApiResponse<Disponibilidade> response = ApiResponse.success("Disponibilidade criada com sucesso",
				disponibilidade);

		return ResponseEntity.status(HttpStatus.CREATED).body(response);
	}

	// Faz a requisicao para criar uma disponibilidade
	@PostMapping("/coordenador/lista")
	public ResponseEntity<Object> createAllByCoordenador(@RequestBody List<DisponibilidadeDto> disponibilidadesDto) {
		List<Disponibilidade> disponibilidades = disponibilidadeService.createAllByCoordenador(disponibilidadesDto);

		ApiResponse<List<Disponibilidade>> response = ApiResponse.success("Disponibilidades criadas com sucesso",
				disponibilidades);

		return ResponseEntity.status(HttpStatus.CREATED).body(response);
	}

	// Faz a requisicao para criar uma disponibilidade
	@PostMapping("/professor")
	public ResponseEntity<Object> createByProfessor(@RequestBody DisponibilidadeLimitadaDto disponibilidadeDto) {
		Disponibilidade disponibilidade = disponibilidadeService.createByProfessor(disponibilidadeDto);

		ApiResponse<Disponibilidade> response = ApiResponse.success("Disponibilidade criada com sucesso",
				disponibilidade);

		return ResponseEntity.status(HttpStatus.CREATED).body(response);
	}

	// Faz a requisicao para criar uma disponibilidade
	@PostMapping("/professor/lista")
	public ResponseEntity<Object> createAllByProfessor(
			@RequestBody List<DisponibilidadeLimitadaDto> disponibilidadesDto) {
		List<Disponibilidade> disponibilidades = disponibilidadeService.createAllByProfessor(disponibilidadesDto);

		ApiResponse<List<Disponibilidade>> response = ApiResponse.success("Disponibilidades criadas com sucesso",
				disponibilidades);

		return ResponseEntity.status(HttpStatus.CREATED).body(response);
	}

	// Get de todas as disponbilidades cadastradas
	@GetMapping("professor/{semestre}/{ano}")
	public ResponseEntity<Object> getAllByIdProfessorLogadoAnoSemestre(
			@PathVariable Integer semestre, @PathVariable Integer ano) {
		UsuarioSecurityDto usuarioLogado = CustomUserDetailService.getAuthenticatedUser();
		List<Disponibilidade> disponibilidades = disponibilidadeService.getAllByIdProfessorAnoSemestreInstituicao(
				usuarioLogado.getId(), semestre, ano, usuarioLogado.getIdInstituicao());

		ApiResponse<List<Disponibilidade>> response = ApiResponse
				.successForList("Disponibilidades encontradas com sucesso", disponibilidades);

		return ResponseEntity.status(HttpStatus.OK).body(response);
	}

	// Get de todas as disponbilidades cadastradas
	@GetMapping("coordenador/{idProfessor}/{semestre}/{ano}")
	public ResponseEntity<Object> getByIdProfessorAnoSemestre(
			@PathVariable Integer idProfessor, @PathVariable Integer semestre, @PathVariable Integer ano) {
		UsuarioSecurityDto usuarioLogado = CustomUserDetailService.getAuthenticatedUser();
		List<Disponibilidade> disponibilidades = disponibilidadeService.getAllByIdProfessorAnoSemestreInstituicao(
				idProfessor, semestre, ano, usuarioLogado.getIdInstituicao());

		ApiResponse<List<Disponibilidade>> response = ApiResponse
				.successForList("Disponibilidades encontradas com sucesso", disponibilidades);

		return ResponseEntity.status(HttpStatus.OK).body(response);
	}

	// Get de todas as disponbilidades cadastradas
	@GetMapping("coordenador/{semestre}/{ano}")
	public ResponseEntity<Object> getAllByAnoSemestreInstituicao(
			@PathVariable Integer semestre, @PathVariable Integer ano) {
		UsuarioSecurityDto usuarioLogado = CustomUserDetailService.getAuthenticatedUser();
		List<Disponibilidade> disponibilidades = disponibilidadeService.getAllByAnoSemestreInstituicao(semestre, ano,
				usuarioLogado.getIdInstituicao());

		ApiResponse<List<Disponibilidade>> response = ApiResponse
				.successForList("Disponibilidades encontradas com sucesso", disponibilidades);

		return ResponseEntity.status(HttpStatus.OK).body(response);
	}

	// Get de todas as disponbilidades cadastradas
	@GetMapping
	public ResponseEntity<Object> getAll() {
		List<Disponibilidade> disponibilidades = disponibilidadeService.getAllByAnoSemestreInstituicao(1, 2025, 2);

		ApiResponse<List<Disponibilidade>> response = ApiResponse
				.successForList("Disponibilidades encontradas com sucesso", disponibilidades);

		return ResponseEntity.status(HttpStatus.OK).body(response);
	}

	@GetMapping("/professor/{idProfessor}")
	public ResponseEntity<Object> getByidProfessor(@PathVariable Integer idProfessor) {
		List<Disponibilidade> disponibilidades = disponibilidadeService.getByIdProfessor(idProfessor);

		ApiResponse<List<Disponibilidade>> response = ApiResponse
				.successForList("Disponibilidades encontradas com sucesso", disponibilidades);

		return ResponseEntity.status(HttpStatus.OK).body(response);
	}

	@DeleteMapping("/professor/{idProfessor}")
	public ResponseEntity<Object> deleteByIdProfessor(@PathVariable Integer idProfessor) {
		List<Disponibilidade> disponibilidades = disponibilidadeService.deleteByIdProfessor(idProfessor);

		ApiResponse<List<Disponibilidade>> response = ApiResponse
				.successForList("Disponibilidades deletadas com sucesso", disponibilidades);

		return ResponseEntity.status(HttpStatus.OK).body(response);
	}

	@DeleteMapping("/professor")
	public ResponseEntity<Object> deleteByIdProfessorAnoSemestre(
			@RequestParam("idProfessor") Integer idProfessor,
			@RequestParam("ano") Integer ano,
			@RequestParam("semestre") Integer semestre) {
		List<Disponibilidade> disponibilidades = disponibilidadeService.deleteByIdProfessorAnoSemestre(idProfessor,
				semestre, ano);

		ApiResponse<List<Disponibilidade>> response = ApiResponse
				.successForList("Disponibilidades deletadas com sucesso", disponibilidades);

		return ResponseEntity.status(HttpStatus.OK).body(response);
	}

	@DeleteMapping
	public ResponseEntity<Object> deleteAll() {
		List<Disponibilidade> disponibilidades = disponibilidadeService.deleteAll();

		ApiResponse<List<Disponibilidade>> response = ApiResponse
				.successForList("Disponibilidades deletadas com sucesso", disponibilidades);

		return ResponseEntity.status(HttpStatus.OK).body(response);
	}
}