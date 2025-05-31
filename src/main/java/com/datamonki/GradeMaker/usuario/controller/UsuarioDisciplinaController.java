package com.datamonki.GradeMaker.usuario.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.datamonki.GradeMaker.common.response.ApiResponse;
import com.datamonki.GradeMaker.usuario.dto.UsuarioDisciplinaDto;
import com.datamonki.GradeMaker.usuario.service.UsuarioDisciplinaService;

@RestController
@RequestMapping("/usuario-disciplina")
public class UsuarioDisciplinaController {

    @Autowired
    private UsuarioDisciplinaService usuarioDisciplinaService;

    // Criar relação usuário-disciplina (um único registro)
    @PostMapping("/coordenador")
    public ResponseEntity<ApiResponse> create(@RequestBody UsuarioDisciplinaDto dto) {
        return usuarioDisciplinaService.create(dto);
    }

    @PostMapping("/professor")
    public ResponseEntity<ApiResponse> createByUsuarioProfessor(@RequestBody UsuarioDisciplinaDto dto) {
        return usuarioDisciplinaService.createByUsuarioProfessor(dto);
    }

        
    // Criar várias relações usuário-disciplina (lista)
    @PostMapping("/professor/lista")
    public ResponseEntity<ApiResponse> createAllByUsuarioProfessor(@RequestBody List<UsuarioDisciplinaDto> dtos) {
        return usuarioDisciplinaService.createAllByUsuarioProfessor(dtos);
    }

    // Buscar todas as relações
    @GetMapping
    public ResponseEntity<ApiResponse> getAll() {
        return usuarioDisciplinaService.getAll();
    }

    // Buscar relação pelo id
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse> getById(@PathVariable Integer id) {
        return usuarioDisciplinaService.getById(id);
    }

    // Buscar relações por id de usuário
    @GetMapping("/usuario/{idUsuario}")
    public ResponseEntity<ApiResponse> findByUsuarioId(@PathVariable Integer idUsuario) {
        return usuarioDisciplinaService.findByUsuarioId(idUsuario);
    }

    // Deletar todas as relações
    @DeleteMapping
    public ResponseEntity<ApiResponse> deleteAll() {
        return usuarioDisciplinaService.deleteAll();
    }

    // Deletar relação pelo id
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse> deleteById(@PathVariable Integer id) {
        return usuarioDisciplinaService.deleteById(id);
    }

    // Deletar todas relações por usuário
    @DeleteMapping("/usuario/{idUsuario}")
    public ResponseEntity<ApiResponse> deleteByUsuarioId(@PathVariable Integer idUsuario) {
        return usuarioDisciplinaService.deleteByUsuarioId(idUsuario);
    }

    // Deletar todas relações por disciplina
    @DeleteMapping("/disciplina/{idDisciplina}")
    public ResponseEntity<ApiResponse> deleteByDisciplinaId(@PathVariable Integer idDisciplina) {
        return usuarioDisciplinaService.deleteByDisciplinaId(idDisciplina);
    }
}
