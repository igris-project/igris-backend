package com.datamonki.GradeMaker.academico.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.datamonki.GradeMaker.academico.dto.DisciplinaDto;
import com.datamonki.GradeMaker.academico.service.DisciplinaService;
import com.datamonki.GradeMaker.common.response.ApiResponse;

import org.springframework.security.access.prepost.PreAuthorize;

@RestController
@RequestMapping("/disciplina")
public class DisciplinaController {
    
    @Autowired
    private DisciplinaService disciplinaService;
    
    @PostMapping
    @PreAuthorize("hasAnyAuthority('ACESSO_ADMIN')")
    public ResponseEntity<ApiResponse> create(@RequestBody DisciplinaDto disciplinaDto){
        return disciplinaService.create(disciplinaDto);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse> getById(@PathVariable Integer id){
        return disciplinaService.getById(id);
    }
    
    @GetMapping
    public ResponseEntity<ApiResponse> getAll(){ 
        return disciplinaService.getAll();
    }
    
    @GetMapping("/nome/{nome}")
    public ResponseEntity<ApiResponse> getByNome(@PathVariable String nome) {
        return disciplinaService.getByNome(nome);
    }

    @GetMapping("/nome/order")
    public ResponseEntity<ApiResponse> getByOrderNome() {
        return disciplinaService.getByOrderNome();
    }
    
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ACESSO_ADMIN','ACESSO_COORDENADOR')")
    public ResponseEntity<ApiResponse> delete(@PathVariable Integer id){
        return disciplinaService.deleteById(id);
    }
    
    @DeleteMapping
    @PreAuthorize("hasAnyAuthority('ACESSO_ADMIN','ACESSO_COORDENADOR')")
    public ResponseEntity<ApiResponse> delete(){
        return disciplinaService.deleteAll();
    }
    
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ACESSO_ADMIN', 'ACESSO_COORDENADOR')")
    public ResponseEntity<ApiResponse> update(@PathVariable Integer id, @RequestBody DisciplinaDto disciplinaDto){
        return disciplinaService.update(id, disciplinaDto);
    }
}