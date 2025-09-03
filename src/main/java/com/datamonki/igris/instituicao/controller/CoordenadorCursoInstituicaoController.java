package com.datamonki.igris.instituicao.controller;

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
import org.springframework.web.bind.annotation.RestController;

import com.datamonki.igris.common.response.ApiResponse;
import com.datamonki.igris.instituicao.dto.CoordenadorCursoInstituicaoDto;
import com.datamonki.igris.instituicao.model.CoordenadorCursoInstituicao;
import com.datamonki.igris.instituicao.service.CoordenadorCursoInstituicaoService;

@RestController
@RequestMapping("/coordenador-curso-instituicao")
public class CoordenadorCursoInstituicaoController {

    @Autowired
    private CoordenadorCursoInstituicaoService coordenadorCursoInstituicaoService;

    // Método para salvar um coordenador de curso em uma instituição
    @PostMapping
    public ResponseEntity<Object> create(@RequestBody CoordenadorCursoInstituicaoDto dto) {
        CoordenadorCursoInstituicao coordenadorCursoInstituicao = coordenadorCursoInstituicaoService.create(dto);

        ApiResponse<CoordenadorCursoInstituicao> response = ApiResponse.success("Coordenador de curso em instituição criado com sucesso", coordenadorCursoInstituicao);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Método para salvar múltiplos coordenadores de cursos em instituições
    @PostMapping("/save-all")
    public ResponseEntity<Object> createAll(@RequestBody List<CoordenadorCursoInstituicaoDto> dtos) {
        List<CoordenadorCursoInstituicao> coordenadorCursoInstituicaos = coordenadorCursoInstituicaoService.createAll(dtos);

        ApiResponse<List<CoordenadorCursoInstituicao>> response = ApiResponse.successForList("Coordenadores de cursos em instituições criados com sucesso", coordenadorCursoInstituicaos);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Método para obter todos os coordenadores de cursos em instituições
    @GetMapping
    public ResponseEntity<Object> getAll() {
        List<CoordenadorCursoInstituicao> coordenadorCursoInstituicaos = coordenadorCursoInstituicaoService.getAll();

        ApiResponse<List<CoordenadorCursoInstituicao>> response = ApiResponse.successForList("Coordenadores de cursos em instituições encontrados com sucesso", coordenadorCursoInstituicaos);

        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    // Método para obter coordenadores de cursos de uma instituição específica
    @GetMapping("/{instituicaoId}")
    public ResponseEntity<Object> getByInstituicaoId(@PathVariable Integer instituicaoId) {
        List<CoordenadorCursoInstituicao> coordenadorCursoInstituicaos = coordenadorCursoInstituicaoService.getByInstituicaoId(instituicaoId);

        ApiResponse<List<CoordenadorCursoInstituicao>> response = ApiResponse.successForList("Coordenadores de cursos em instituições encontrados com sucesso", coordenadorCursoInstituicaos);

        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    // Método para deletar um coordenador de curso em uma instituição pelo ID
    @DeleteMapping("/{id}")
    public ResponseEntity<Object> deleteById(@PathVariable Integer id) {
        CoordenadorCursoInstituicao coordenadorCursoInstituicao = coordenadorCursoInstituicaoService.deleteById(id);

        ApiResponse<CoordenadorCursoInstituicao> response = ApiResponse.success("Coordenador de curso em instituição deletado com sucesso", coordenadorCursoInstituicao);

        return ResponseEntity.status(HttpStatus.OK).body(response);
    }
}
