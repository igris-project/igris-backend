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

import com.datamonki.igris.academico.dto.DisciplinaCursoDto;
import com.datamonki.igris.academico.model.DisciplinaCurso;
import com.datamonki.igris.academico.service.DisciplinaCursoService;
import com.datamonki.igris.common.response.ApiResponse;

@RestController
@RequestMapping("/disciplina-curso")
public class DisciplinaCursoController {

    @Autowired
    private DisciplinaCursoService disciplinaCursoService;

    @PostMapping
    @PreAuthorize("hasAnyAuthority('ACESSO_ADMIN', 'ACESSO_COORDENADOR')")
    public ResponseEntity<Object> create(@RequestBody DisciplinaCursoDto disciplinaCursoDto) {
        DisciplinaCurso disciplinaCurso = disciplinaCursoService.create(disciplinaCursoDto);

        ApiResponse<DisciplinaCurso> response = ApiResponse.success("Disciplina-Curso criada com sucesso",
                disciplinaCurso);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Object> getById(@PathVariable Integer id) {
        DisciplinaCurso disciplinaCurso = disciplinaCursoService.getById(id);

        ApiResponse<DisciplinaCurso> response = ApiResponse.success("Disciplina-Curso encontrada com sucesso",
                disciplinaCurso);

        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @GetMapping
    public ResponseEntity<Object> getAll() {
        List<DisciplinaCurso> disciplinaCursos = disciplinaCursoService.getAll();

        ApiResponse<List<DisciplinaCurso>> response = ApiResponse
                .successForList("Disciplina-Cursos encontradas com sucesso", disciplinaCursos);

        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @GetMapping("/disciplina/{id}")
    public ResponseEntity<Object> getByIdDisciplina(@PathVariable Integer id) {
        List<DisciplinaCurso> disciplinaCursos = disciplinaCursoService.getByIdDisciplina(id);

        ApiResponse<List<DisciplinaCurso>> response = ApiResponse.successForList(
                "Disciplina-Cursos com o id da disciplina " + id + " encontradas com sucesso", disciplinaCursos);

        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @GetMapping("/curso/{id}")
    public ResponseEntity<Object> getByIdCurso(@PathVariable Integer id) {
        List<DisciplinaCurso> disciplinaCursos = disciplinaCursoService.getByIdCurso(id);

        ApiResponse<List<DisciplinaCurso>> response = ApiResponse.successForList(
                "Disciplina-Cursos com o id do curso " + id + " encontradas com sucesso", disciplinaCursos);

        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ACESSO_ADMIN','ACESSO_COORDENADOR')")
    public ResponseEntity<Object> delete(@PathVariable Integer id) {
        DisciplinaCurso disciplinaCurso = disciplinaCursoService.deleteById(id);

        ApiResponse<DisciplinaCurso> response = ApiResponse.success("Disciplina-Curso deletada com sucesso",
                disciplinaCurso);

        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @DeleteMapping
    @PreAuthorize("hasAnyAuthority('ACESSO_ADMIN','ACESSO_COORDENADOR')")
    public ResponseEntity<Object> delete() {
        List<DisciplinaCurso> disciplinaCursos = disciplinaCursoService.deleteAll();

        ApiResponse<List<DisciplinaCurso>> response = ApiResponse.success("Disciplina-Cursos deletadas com sucesso",
                disciplinaCursos);

        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ACESSO_ADMIN', 'ACESSO_COORDENADOR')")
    public ResponseEntity<Object> update(@PathVariable Integer id, @RequestBody DisciplinaCursoDto disciplinaCursoDto) {
        DisciplinaCurso disciplinaCurso = disciplinaCursoService.update(id, disciplinaCursoDto);

        ApiResponse<DisciplinaCurso> response = ApiResponse.success("Disciplina-Curso atualizada com sucesso",
                disciplinaCurso);

        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @DeleteMapping("/curso/{id}")
    @PreAuthorize("hasAnyAuthority('ACESSO_ADMIN','ACESSO_COORDENADOR')")
    public ResponseEntity<Object> deleteByCursoId(@PathVariable Integer id) {
        List<DisciplinaCurso> disciplinaCursos = disciplinaCursoService.deleteByCursoId(id);

        ApiResponse<List<DisciplinaCurso>> response = ApiResponse.success("Disciplina-Cursos deletadas com sucesso",
                disciplinaCursos);

        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @DeleteMapping("/disciplina/{id}")
    @PreAuthorize("hasAnyAuthority('ACESSO_ADMIN','ACESSO_COORDENADOR')")
    public ResponseEntity<Object> deleteByDisciplinaId(@PathVariable Integer id) {
        List<DisciplinaCurso> disciplinaCursos = disciplinaCursoService.deleteByDisciplinaId(id);

        ApiResponse<List<DisciplinaCurso>> response = ApiResponse.success("Disciplina-Cursos deletadas com sucesso",
                disciplinaCursos);

        return ResponseEntity.status(HttpStatus.OK).body(response);
    }
}