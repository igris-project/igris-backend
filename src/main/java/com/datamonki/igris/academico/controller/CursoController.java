package com.datamonki.igris.academico.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.datamonki.igris.academico.dto.CursoDto;
import com.datamonki.igris.academico.model.Curso;
import com.datamonki.igris.academico.service.CursoService;
import com.datamonki.igris.common.response.ApiResponse;
import com.datamonki.igris.instituicao.model.Coordenacao;
import com.datamonki.igris.instituicao.service.CoordenacaoService;
import com.datamonki.igris.usuario.dto.UsuarioSecurityDto;

@RestController
@RequestMapping("/curso")
public class CursoController {

    @Autowired
    private CursoService cursoService;

    @Autowired
    private CoordenacaoService coordenacaoService;

    @PostMapping
    @PreAuthorize("hasAnyAuthority('ACESSO_ADMIN')")
    public ResponseEntity<Object> createCurso(@RequestBody CursoDto cursoDto) {
        Curso curso = cursoService.createCurso(cursoDto);
        ApiResponse<Curso> response = ApiResponse.success("Curso criado com sucesso", curso);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ACESSO_ADMIN', 'ACESSO_COORDENADOR', 'ACESSO_PROFESSOR', 'ACESSO_COMUM')")
    public ResponseEntity<Object> getCursoById(@PathVariable Integer id) {
        Curso curso = cursoService.getCursoById(id);
        ApiResponse<Curso> response = ApiResponse.success("Curso encontrado com sucesso", curso);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @GetMapping
    @PreAuthorize("hasAnyAuthority('ACESSO_ADMIN', 'ACESSO_COORDENADOR', 'ACESSO_PROFESSOR', 'ACESSO_COMUM')")
    public ResponseEntity<Object> getAllCursos() {
        List<Curso> cursos = cursoService.getAllCursos();
        // Assumindo que ApiResponse.success também lida com listas, ou você tem um .successForList
        ApiResponse<List<Curso>> response = ApiResponse.success("Cursos encontrados com sucesso", cursos);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ACESSO_ADMIN')")
    public ResponseEntity<Object> deleteCursoById(@PathVariable Integer id) {
        Curso curso = cursoService.deleteCursoById(id);
        ApiResponse<Curso> response = ApiResponse.success("Curso deletado com sucesso", curso);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @DeleteMapping
    @PreAuthorize("hasAnyAuthority('ACESSO_ADMIN')")
    public ResponseEntity<Object> deleteAllCursos() {
        List<Curso> cursos = cursoService.deleteAllCursos();
        ApiResponse<List<Curso>> response = ApiResponse.success("Cursos deletados com sucesso", cursos);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ACESSO_ADMIN')")
    public ResponseEntity<Object> updateCurso(@PathVariable Integer id, @RequestBody CursoDto cursoDto) {
        Curso curso = cursoService.updateCurso(id, cursoDto);
        ApiResponse<Curso> response = ApiResponse.success("Curso atualizado com sucesso", curso);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    // Endpoint para ADMIN filtrar cursos por qualquer instituição
    @GetMapping("/by-instituicao")
    @PreAuthorize("hasAnyAuthority('ACESSO_ADMIN')")
    public ResponseEntity<Object> getCursosByInstituicao(@RequestParam Integer idInstituicao) {
        List<Curso> cursos = cursoService.getByIdInstituicao(idInstituicao);
        ApiResponse<List<Curso>> response = ApiResponse.success("Cursos encontrados com sucesso", cursos);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    // Endpoint para COORDENADOR buscar cursos da SUA PRÓPRIA instituição
    @GetMapping("/minha-instituicao")
    @PreAuthorize("hasAnyAuthority('ACESSO_COORDENADOR')")
    public ResponseEntity<Object> getCursosDaMinhaInstituicao(@AuthenticationPrincipal UsuarioSecurityDto usuarioLogado) {
        List<Curso> cursos = cursoService.getByIdInstituicao(usuarioLogado.getIdInstituicao());
        ApiResponse<List<Curso>> response = ApiResponse.success("Cursos encontrados com sucesso", cursos);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    // Endpoint para COORDENADOR buscar cursos da SUA PRÓPRIA coordenação
    @GetMapping("/minha-coordenacao")
    @PreAuthorize("hasAnyAuthority('ACESSO_COORDENADOR')")
    public ResponseEntity<Object> getCursosDaMinhaCoordenacao(@AuthenticationPrincipal UsuarioSecurityDto usuarioLogado) {
        // Busca a coordenação vinculada ao usuário logado
        Coordenacao coordenacao = coordenacaoService.getCoordenacaoByIdUsuarioAndInstituicao(usuarioLogado.getId(),
                usuarioLogado.getIdInstituicao());
        
        List<Curso> cursos = cursoService.getByIdInstituicaoCoordenacao(coordenacao.getIdCoordenacao(),
                usuarioLogado.getIdInstituicao());

        ApiResponse<List<Curso>> response = ApiResponse.success("Cursos encontrados com sucesso", cursos);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }
}