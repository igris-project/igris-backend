package com.datamonki.igris.instituicao.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize; // Importado
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam; // Importado
import org.springframework.web.bind.annotation.RestController;

import com.datamonki.igris.common.response.ApiResponse;
import com.datamonki.igris.instituicao.dto.CoordenadorCursoInstituicaoDto;
import com.datamonki.igris.instituicao.model.CoordenadorCursoInstituicao;
import com.datamonki.igris.instituicao.service.CoordenadorCursoInstituicaoService;

@RestController
@RequestMapping("/coordenador-curso-instituicao")
@PreAuthorize("hasAnyAuthority('ACESSO_ADMIN')") 
public class CoordenadorCursoInstituicaoController {

    @Autowired
    private CoordenadorCursoInstituicaoService coordenadorCursoInstituicaoService;

    // Método para criar um vínculo
    @PostMapping
    public ResponseEntity<Object> createVinculo(@RequestBody CoordenadorCursoInstituicaoDto dto) {
        CoordenadorCursoInstituicao vinculo = coordenadorCursoInstituicaoService.createVinculo(dto);
        ApiResponse<CoordenadorCursoInstituicao> response = ApiResponse.success("Vínculo criado com sucesso", vinculo);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Método para criar múltiplos vínculos
    @PostMapping("/lista")
    public ResponseEntity<Object> createAllVinculos(@RequestBody List<CoordenadorCursoInstituicaoDto> dtos) {
        List<CoordenadorCursoInstituicao> vinculos = coordenadorCursoInstituicaoService.createAllVinculos(dtos);
        ApiResponse<List<CoordenadorCursoInstituicao>> response = ApiResponse.successForList("Vínculos criados com sucesso",
                vinculos);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Método para obter todos os vínculos
    @GetMapping
    public ResponseEntity<Object> getAllVinculos() {
        List<CoordenadorCursoInstituicao> vinculos = coordenadorCursoInstituicaoService.getAllVinculos();
        ApiResponse<List<CoordenadorCursoInstituicao>> response = ApiResponse.successForList("Vínculos encontrados com sucesso",
                vinculos);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    // Método para obter vínculos de uma instituição específica
    @GetMapping("/instituicao")
    public ResponseEntity<Object> getVinculosByInstituicaoId(@RequestParam Integer idInstituicao) { // Parâmetro alterado
        List<CoordenadorCursoInstituicao> vinculos = coordenadorCursoInstituicaoService
                .getVinculosByInstituicaoId(idInstituicao);
        ApiResponse<List<CoordenadorCursoInstituicao>> response = ApiResponse.successForList("Vínculos encontrados com sucesso",
                vinculos);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    // Método para deletar um vínculo pelo ID
    @DeleteMapping("/{id}")
    public ResponseEntity<Object> deleteVinculoById(@PathVariable Integer id) {
        CoordenadorCursoInstituicao vinculo = coordenadorCursoInstituicaoService.deleteVinculoById(id);
        ApiResponse<CoordenadorCursoInstituicao> response = ApiResponse.success("Vínculo deletado com sucesso", vinculo);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }
}
