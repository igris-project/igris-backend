package com.datamonki.igris.academico.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.datamonki.igris.academico.dto.MatrizDto;
import com.datamonki.igris.academico.model.Matriz;
import com.datamonki.igris.academico.service.MatrizService;
import com.datamonki.igris.common.response.ApiResponse;

import org.springframework.security.access.prepost.PreAuthorize;

@RestController
@RequestMapping("/matriz")
public class MatrizController {
    
    @Autowired
    private MatrizService matrizService;
    
    @PostMapping
	@PreAuthorize("hasAnyAuthority('ACESSO_ADMIN', 'ACESSO_COORDENADOR')")
    public ResponseEntity<Object> create(@RequestBody MatrizDto matrizDto) {
        Matriz matriz = matrizService.create(matrizDto);

        ApiResponse<Matriz> response = ApiResponse.success("Matriz criada com sucesso", matriz);
            
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    @GetMapping("/{id}")
	@PreAuthorize("hasAnyAuthority('ACESSO_ADMIN', 'ACESSO_COORDENADOR')")
    public ResponseEntity<Object> getById(@PathVariable Integer id) {
        Matriz matriz = matrizService.getById(id);

        ApiResponse<Matriz> response = ApiResponse.success("Matriz encontrada com sucesso", matriz);
            
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @GetMapping("/turma/{id}")
	@PreAuthorize("hasAnyAuthority('ACESSO_ADMIN', 'ACESSO_COORDENADOR')")
    public ResponseEntity<Object> getByIdTurma(@PathVariable Integer id) {
        List<Matriz> matrizes = matrizService.getByIdTurma(id);

        ApiResponse<List<Matriz>> response = ApiResponse.successForList("Matrizes encontradas com sucesso", matrizes);
            
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @GetMapping("/disciplina/{id}")
	@PreAuthorize("hasAnyAuthority('ACESSO_ADMIN', 'ACESSO_COORDENADOR')")
    public ResponseEntity<Object> getByIdDisciplina(@PathVariable Integer id) {
        List<Matriz> matrizes = matrizService.getByIdDisciplina(id);

        ApiResponse<List<Matriz>> response = ApiResponse.successForList("Matrizes encontradas com sucesso", matrizes);
            
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @GetMapping
	@PreAuthorize("hasAnyAuthority('ACESSO_ADMIN', 'ACESSO_COORDENADOR')")
    public ResponseEntity<Object> getAll() {
        List<Matriz> matrizes = matrizService.getAll();

        ApiResponse<List<Matriz>> response = ApiResponse.successForList("Matrizes encontradas com sucesso", matrizes);
            
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }
    
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ACESSO_ADMIN','ACESSO_COORDENADOR')")
    public ResponseEntity<Object> delete(@PathVariable Integer id) {
        Matriz matriz = matrizService.deleteById(id);

        ApiResponse<Matriz> response = ApiResponse.success("Matriz deletada com sucesso", matriz);
            
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }
    
    @DeleteMapping
    @PreAuthorize("hasAnyAuthority('ACESSO_ADMIN','ACESSO_COORDENADOR')")
    public ResponseEntity<Object> delete() {
        List<Matriz> matrizes = matrizService.deleteAll();

        ApiResponse<List<Matriz>> response = ApiResponse.successForList("Matrizes deletadas com sucesso", matrizes);
            
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @DeleteMapping("/turma/{id}")
    @PreAuthorize("hasAnyAuthority('ACESSO_ADMIN','ACESSO_COORDENADOR')")
    public ResponseEntity<Object> deleteByIdTurma(@PathVariable Integer id) {
        List<Matriz> matrizes = matrizService.deleteByIdTurma(id);

        ApiResponse<List<Matriz>> response = ApiResponse.successForList("Matrizes deletadas com sucesso", matrizes);
            
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @DeleteMapping("/disciplina/{id}")
    @PreAuthorize("hasAnyAuthority('ACESSO_ADMIN','ACESSO_COORDENADOR')")
    public ResponseEntity<Object> deleteByIdDisciplina(@PathVariable Integer id) {
        List<Matriz> matrizes = matrizService.deleteByIdDisciplina(id);

        ApiResponse<List<Matriz>> response = ApiResponse.successForList("Matrizes deletadas com sucesso", matrizes);
            
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }
    
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ACESSO_ADMIN', 'ACESSO_COORDENADOR')")
    public ResponseEntity<Object> update(@PathVariable Integer id, @RequestBody MatrizDto matrizDto) {
        Matriz matriz = matrizService.update(id, matrizDto);

        ApiResponse<Matriz> response = ApiResponse.success("Matriz atualizada com sucesso", matriz);
            
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }
}