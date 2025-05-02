package com.datamonki.GradeMaker.instituicao.controller;

import com.datamonki.GradeMaker.common.response.ApiResponse;
import com.datamonki.GradeMaker.instituicao.dto.CoordenadorCursoInstituicaoDto;
import com.datamonki.GradeMaker.instituicao.service.CoordenadorCursoInstituicaoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/coordenador-curso-instituicao")
public class CoordenadorCursoInstituicaoController {

    private final CoordenadorCursoInstituicaoService coordenadorCursoInstituicaoService;

    @Autowired
    public CoordenadorCursoInstituicaoController(CoordenadorCursoInstituicaoService coordenadorCursoInstituicaoService) {
        this.coordenadorCursoInstituicaoService = coordenadorCursoInstituicaoService;
    }

    // Método para salvar um coordenador de curso em uma instituição
    @PostMapping
    public ResponseEntity<ApiResponse> save(@RequestBody CoordenadorCursoInstituicaoDto dto) {
        return coordenadorCursoInstituicaoService.save(dto);
    }

    // Método para salvar múltiplos coordenadores de cursos em instituições
    @PostMapping("/save-all")
    public ResponseEntity<ApiResponse> saveAll(@RequestBody List<CoordenadorCursoInstituicaoDto> dtos) {
        return coordenadorCursoInstituicaoService.saveAll(dtos);
    }

    // Método para obter todos os coordenadores de cursos em instituições
    @GetMapping
    public ResponseEntity<ApiResponse> getAll() {
        return coordenadorCursoInstituicaoService.getAll();
    }

    // Método para obter coordenadores de cursos de uma instituição específica
    @GetMapping("/{instituicaoId}")
    public ResponseEntity<ApiResponse> getByInstituicaoId(@PathVariable Integer instituicaoId) {
        return coordenadorCursoInstituicaoService.getByInstituicaoId(instituicaoId);
    }

    // Método para deletar um coordenador de curso em uma instituição pelo ID
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse> deleteById(@PathVariable Integer id) {
        return coordenadorCursoInstituicaoService.deleteById(id);
    }
}
