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
import org.springframework.web.bind.annotation.RequestParam;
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
    public ResponseEntity<Object> createDisciplinaCurso(@RequestBody DisciplinaCursoDto disciplinaCursoDto) {
        DisciplinaCurso disciplinaCurso = disciplinaCursoService.createDisciplinaCurso(disciplinaCursoDto);
        ApiResponse<DisciplinaCurso> response = ApiResponse.success("Disciplina-Curso criada com sucesso",
                disciplinaCurso);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ACESSO_ADMIN', 'ACESSO_COORDENADOR')")
    public ResponseEntity<Object> getDisciplinaCursoById(@PathVariable Integer id) {
        DisciplinaCurso disciplinaCurso = disciplinaCursoService.getDisciplinaCursoById(id);
        ApiResponse<DisciplinaCurso> response = ApiResponse.success("Disciplina-Curso encontrada com sucesso",
                disciplinaCurso);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @GetMapping
    @PreAuthorize("hasAnyAuthority('ACESSO_ADMIN', 'ACESSO_COORDENADOR')")
    public ResponseEntity<Object> getAllDisciplinaCursos() {
        List<DisciplinaCurso> disciplinaCursos = disciplinaCursoService.getAllDisciplinaCursos();
        ApiResponse<List<DisciplinaCurso>> response = ApiResponse
                .successForList("Disciplina-Cursos encontradas com sucesso", disciplinaCursos);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @GetMapping("/disciplina")
    @PreAuthorize("hasAnyAuthority('ACESSO_ADMIN', 'ACESSO_COORDENADOR')")
    public ResponseEntity<Object> getDisciplinaCursosByDisciplina(@RequestParam Integer idDisciplina) {
        List<DisciplinaCurso> disciplinaCursos = disciplinaCursoService.getDisciplinaCursosByIdDisciplina(idDisciplina);
        ApiResponse<List<DisciplinaCurso>> response = ApiResponse.successForList(
                "Disciplina-Cursos com o id da disciplina " + idDisciplina + " encontradas com sucesso", disciplinaCursos);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @GetMapping("/curso")
    @PreAuthorize("hasAnyAuthority('ACESSO_ADMIN', 'ACESSO_COORDENADOR')")
    public ResponseEntity<Object> getDisciplinaCursosByCurso(@RequestParam Integer idCurso) {
        List<DisciplinaCurso> disciplinaCursos = disciplinaCursoService.getDisciplinaCursosByIdCurso(idCurso);
        ApiResponse<List<DisciplinaCurso>> response = ApiResponse.successForList(
                "Disciplina-Cursos com o id do curso " + idCurso + " encontradas com sucesso", disciplinaCursos);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ACESSO_ADMIN','ACESSO_COORDENADOR')")
    public ResponseEntity<Object> deleteDisciplinaCursoById(@PathVariable Integer id) {
        DisciplinaCurso disciplinaCurso = disciplinaCursoService.deleteDisciplinaCursoById(id);
        ApiResponse<DisciplinaCurso> response = ApiResponse.success("Disciplina-Curso deletada com sucesso",
                disciplinaCurso);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @DeleteMapping
    @PreAuthorize("hasAnyAuthority('ACESSO_ADMIN','ACESSO_COORDENADOR')")
    public ResponseEntity<Object> deleteAllDisciplinaCursos() {
        List<DisciplinaCurso> disciplinaCursos = disciplinaCursoService.deleteAllDisciplinaCursos();
        ApiResponse<List<DisciplinaCurso>> response = ApiResponse.successForList("Disciplina-Cursos deletadas com sucesso",
                disciplinaCursos);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ACESSO_ADMIN', 'ACESSO_COORDENADOR')")
    public ResponseEntity<Object> updateDisciplinaCurso(@PathVariable Integer id, @RequestBody DisciplinaCursoDto disciplinaCursoDto) {
        DisciplinaCurso disciplinaCurso = disciplinaCursoService.updateDisciplinaCurso(id, disciplinaCursoDto);
        ApiResponse<DisciplinaCurso> response = ApiResponse.success("Disciplina-Curso atualizada com sucesso",
                disciplinaCurso);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @DeleteMapping("/curso")
    @PreAuthorize("hasAnyAuthority('ACESSO_ADMIN','ACESSO_COORDENADOR')")
    public ResponseEntity<Object> deleteDisciplinaCursosByCursoId(@RequestParam Integer idCurso) {
        List<DisciplinaCurso> disciplinaCursos = disciplinaCursoService.deleteDisciplinaCursosByCursoId(idCurso);
        ApiResponse<List<DisciplinaCurso>> response = ApiResponse.successForList("Disciplina-Cursos deletadas com sucesso",
                disciplinaCursos);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @DeleteMapping("/disciplina")
    @PreAuthorize("hasAnyAuthority('ACESSO_ADMIN','ACESSO_COORDENADOR')")
    public ResponseEntity<Object> deleteDisciplinaCursosByDisciplinaId(@RequestParam Integer idDisciplina) {
        List<DisciplinaCurso> disciplinaCursos = disciplinaCursoService.deleteDisciplinaCursosByDisciplinaId(idDisciplina);
        ApiResponse<List<DisciplinaCurso>> response = ApiResponse.successForList("Disciplina-Cursos deletadas com sucesso",
                disciplinaCursos);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }
}