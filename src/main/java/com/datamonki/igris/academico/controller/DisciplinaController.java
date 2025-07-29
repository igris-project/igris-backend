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

import com.datamonki.igris.academico.dto.DisciplinaDto;
import com.datamonki.igris.academico.model.Disciplina;
import com.datamonki.igris.academico.service.DisciplinaService;
import com.datamonki.igris.common.response.ApiResponse;

@RestController
@RequestMapping("/disciplina")
public class DisciplinaController {
    
    @Autowired
    private DisciplinaService disciplinaService;
    
    @PostMapping
    @PreAuthorize("hasAnyAuthority('ACESSO_ADMIN')")
    public ResponseEntity<Object> create(@RequestBody DisciplinaDto disciplinaDto){
        Disciplina disciplina = disciplinaService.create(disciplinaDto);

        ApiResponse<Disciplina> response = ApiResponse.success("Disciplina criada com sucesso", disciplina);
            
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    @GetMapping("/{id}")
	public ResponseEntity<Object> getById(@PathVariable Integer id){
        Disciplina disciplina = disciplinaService.getById(id);

        ApiResponse<Disciplina> response = ApiResponse.success("Disciplina encontrada com sucesso", disciplina);
            
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }
    
    @GetMapping
	public ResponseEntity<Object> getAll(){ 
        List<Disciplina> disciplinas = disciplinaService.getAll();

        ApiResponse<List<Disciplina>> response = ApiResponse.success("Disciplinas encontradas com sucesso", disciplinas);
            
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }
    

    
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ACESSO_ADMIN')")
    public ResponseEntity<Object> delete(@PathVariable Integer id){
        Disciplina disciplina = disciplinaService.deleteById(id);

        ApiResponse<Disciplina> response = ApiResponse.success("Disciplina deletada com sucesso", disciplina);
            
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }
    
    @DeleteMapping
    @PreAuthorize("hasAnyAuthority('ACESSO_ADMIN')")
    public ResponseEntity<Object> delete(){
        List<Disciplina> disciplinas = disciplinaService.deleteAll();

        ApiResponse<List<Disciplina>> response = ApiResponse.success("Disciplinas deletadas com sucesso", disciplinas);
            
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }
    
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ACESSO_ADMIN')")
    public ResponseEntity<Object> update(@PathVariable Integer id, @RequestBody DisciplinaDto disciplinaDto){
        Disciplina disciplina = disciplinaService.update(id, disciplinaDto);

        ApiResponse<Disciplina> response = ApiResponse.success("Disciplina atualizada com sucesso", disciplina);
            
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }
}