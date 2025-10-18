package com.datamonki.igris.academico.controller;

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
import org.springframework.web.bind.annotation.RestController;

import com.datamonki.igris.academico.dto.CursoDto;
import com.datamonki.igris.academico.model.Curso;
import com.datamonki.igris.academico.service.CursoService;
import com.datamonki.igris.common.response.ApiResponse;

//Classe que representa o controller, responsavel pelas requisicoes de curso para a api
@RestController
@RequestMapping("/curso")
public class CursoController {

	@Autowired
	private CursoService cursoService;

	@PostMapping
	@PreAuthorize("hasAnyAuthority('ACESSO_ADMIN')")
	public ResponseEntity<Object> create(@RequestBody CursoDto cursoDto) {
		Curso curso = cursoService.create(cursoDto);

		ApiResponse<Curso> response = ApiResponse.success("Curso criado com sucesso", curso);

		return ResponseEntity.status(HttpStatus.CREATED).body(response);
	}

	@GetMapping("/{id}")
	@PreAuthorize("hasAnyAuthority('ACESSO_ADMIN', 'ACESSO_COORDENADOR')")
	public ResponseEntity<Object> getById(@PathVariable Integer id) {
		Curso curso = cursoService.getById(id);

		ApiResponse<Curso> response = ApiResponse.success("Curso encontrado com sucesso", curso);

		return ResponseEntity.status(HttpStatus.OK).body(response);
	}

	@GetMapping
	@PreAuthorize("hasAnyAuthority('ACESSO_ADMIN', 'ACESSO_COORDENADOR')")
	public ResponseEntity<Object> getAll() {
		List<Curso> cursos = cursoService.getAll();

		ApiResponse<List<Curso>> response = ApiResponse.success("Cursos encontrados com sucesso", cursos);

		return ResponseEntity.status(HttpStatus.OK).body(response);
	}

	@DeleteMapping("/{id}")
	@PreAuthorize("hasAnyAuthority('ACESSO_COORDENADOR')")
	public ResponseEntity<Object> delete(@PathVariable Integer id) {
		Curso curso = cursoService.deleteById(id);

		ApiResponse<Curso> response = ApiResponse.success("Curso deletado com sucesso", curso);

		return ResponseEntity.status(HttpStatus.OK).body(response);
	}

	@DeleteMapping
	@PreAuthorize("hasAnyAuthority('ACESSO_ADMIN')")
	public ResponseEntity<Object> delete() {
		List<Curso> cursos = cursoService.deleteAll();

		ApiResponse<List<Curso>> response = ApiResponse.success("Cursos deletados com sucesso", cursos);

		return ResponseEntity.status(HttpStatus.OK).body(response);
	}

	@PutMapping("/{id}")
	@PreAuthorize("hasAnyAuthority('ACESSO_ADMIN')")
	public ResponseEntity<Object> update(@PathVariable Integer id, @RequestBody CursoDto cursoDto) {
		Curso curso = cursoService.update(id, cursoDto);

		ApiResponse<Curso> response = ApiResponse.success("Curso atualizado com sucesso", curso);

		return ResponseEntity.status(HttpStatus.OK).body(response);
	}

	@GetMapping("/instituicao/{idInstituicao}")
	@PreAuthorize("hasAnyAuthority('ACESSO_ADMIN','ACESSO_COORDENADOR')")
	public ResponseEntity<Object> getByIdInstituicao(@PathVariable Integer idInstituicao) {
		List<Curso> cursos = cursoService.getByIdInstituicao(idInstituicao);

		ApiResponse<List<Curso>> response = ApiResponse.success("Cursos encontrados com sucesso", cursos);

		return ResponseEntity.status(HttpStatus.OK).body(response);
	}
	
	
	@GetMapping("/instituicao/{idCoordenacao}/{idInstituicao}")
	@PreAuthorize("hasAnyAuthority('ACESSO_ADMIN','ACESSO_COORDENADOR')")
	public ResponseEntity<Object> getByIdInstituicaoCoordenacao(@PathVariable Integer idCoordenacao, @PathVariable Integer idInstituicao) {
		List<Curso> cursos = cursoService.getByIdInstituicaoCoordenacao(idCoordenacao, idInstituicao);

		ApiResponse<List<Curso>> response = ApiResponse.success("Cursos encontrados com sucesso", cursos);

		return ResponseEntity.status(HttpStatus.OK).body(response);
	}
	
	
}