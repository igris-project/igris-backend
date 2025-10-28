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

import com.datamonki.igris.academico.dto.TurmaDto;
import com.datamonki.igris.academico.model.Turma;
import com.datamonki.igris.academico.service.TurmaService;
import com.datamonki.igris.common.response.ApiResponse;
import com.datamonki.igris.instituicao.model.Coordenacao;
import com.datamonki.igris.instituicao.service.CoordenacaoService;
import com.datamonki.igris.usuario.dto.UsuarioSecurityDto;

@RestController
@RequestMapping("/turma")
public class TurmaController {

    @Autowired
    private TurmaService turmaService;

    @Autowired
    private CoordenacaoService coordenacaoService;

    @PostMapping
    @PreAuthorize("hasAnyAuthority('ACESSO_ADMIN')")
    public ResponseEntity<Object> createTurma(@RequestBody TurmaDto turmaDto) {
        Turma turma = turmaService.createTurma(turmaDto);
        ApiResponse<Turma> response = ApiResponse.success("Turma criada com sucesso", turma);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/minha-instituicao")
    @PreAuthorize("hasAnyAuthority('ACESSO_COORDENADOR')")
    public ResponseEntity<Object> createTurmaMinhaInstituicao(@RequestBody TurmaDto turmaDto,
            @AuthenticationPrincipal UsuarioSecurityDto usuarioLogado) {
        Turma turma = turmaService.createTurmaComIdInstituicao(turmaDto, usuarioLogado.getIdInstituicao());
        ApiResponse<Turma> response = ApiResponse.success("Turma criada com sucesso", turma);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ACESSO_ADMIN', 'ACESSO_COORDENADOR', 'ACESSO_PROFESSOR', 'ACESSO_COMUM')")
    public ResponseEntity<Object> getTurmaById(@PathVariable Integer id) {
        Turma turma = turmaService.getTurmaById(id);
        ApiResponse<Turma> response = ApiResponse.success("Turma encontrada com sucesso", turma);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @GetMapping
    @PreAuthorize("hasAnyAuthority('ACESSO_ADMIN', 'ACESSO_COORDENADOR', 'ACESSO_PROFESSOR', 'ACESSO_COMUM')")
    public ResponseEntity<Object> getAllTurmas() {
        List<Turma> turmas = turmaService.getAllTurmas();
        ApiResponse<List<Turma>> response = ApiResponse.successForList("Turmas encontradas com sucesso", turmas);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ACESSO_ADMIN')")
    public ResponseEntity<Object> deleteTurmaById(@PathVariable Integer id) {
        Turma turma = turmaService.deleteTurmaById(id);
        ApiResponse<Turma> response = ApiResponse.success("Turma deletada com sucesso", turma);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @DeleteMapping("/minha-coordenacao/{idTurma}")
    @PreAuthorize("hasAnyAuthority('ACESSO_COORDENADOR')")
    public ResponseEntity<Object> deleteTurmaMinhaCoordenacao(@PathVariable Integer idTurma,
            @AuthenticationPrincipal UsuarioSecurityDto usuarioLogado) {
        
        Coordenacao coordenacao = coordenacaoService
                .getCoordenacaoByIdUsuarioAndInstituicao(usuarioLogado.getId(), usuarioLogado.getIdInstituicao());
        
        Turma turma = turmaService.deleteTurmaByIdMinhaCoordenacao(idTurma, coordenacao.getIdCoordenacao());
        
        ApiResponse<Turma> response = ApiResponse.success("Turma deletada com sucesso", turma);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @DeleteMapping
    @PreAuthorize("hasAnyAuthority('ACESSO_ADMIN')")
    public ResponseEntity<Object> deleteAllTurmas() {
        List<Turma> turmas = turmaService.deleteAllTurmas();
        ApiResponse<List<Turma>> response = ApiResponse.successForList("Turmas deletadas com sucesso", turmas);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ACESSO_ADMIN')")
    public ResponseEntity<Object> updateTurma(@PathVariable Integer id, @RequestBody TurmaDto turmaDto) {
        Turma turma = turmaService.updateTurma(id, turmaDto);
        ApiResponse<Turma> response = ApiResponse.success("Turma atualizada com sucesso", turma);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @GetMapping("/by-curso")
    @PreAuthorize("hasAnyAuthority('ACESSO_ADMIN', 'ACESSO_COORDENADOR')")
    public ResponseEntity<Object> getTurmasByIdCurso(@RequestParam Integer idCurso) {
        List<Turma> turmas = turmaService.getTurmasByIdCurso(idCurso);
        ApiResponse<List<Turma>> response = ApiResponse.successForList("Turmas encontradas com sucesso", turmas);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @DeleteMapping("/by-curso")
    @PreAuthorize("hasAnyAuthority('ACESSO_ADMIN')")
    public ResponseEntity<Object> deleteTurmasByIdCurso(@RequestParam Integer idCurso) {
        List<Turma> turmas = turmaService.deleteTurmasByIdCurso(idCurso);
        ApiResponse<List<Turma>> response = ApiResponse.successForList("Turmas deletadas com sucesso", turmas);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @GetMapping("/by-coordenacao")
    @PreAuthorize("hasAnyAuthority('ACESSO_ADMIN')")
    public ResponseEntity<Object> getTurmasByIdCoordenacao(@RequestParam Integer idCoordenacao) {
        List<Turma> turmas = turmaService.getTurmasByIdCoordenacao(idCoordenacao);
        ApiResponse<List<Turma>> response = ApiResponse.successForList("Turmas encontradas com sucesso", turmas);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @GetMapping("/minha-coordenacao")
    @PreAuthorize("hasAnyAuthority('ACESSO_COORDENADOR')")
    public ResponseEntity<Object> getTurmasByCoordenadorLogado(@AuthenticationPrincipal UsuarioSecurityDto usuarioLogado) {
        Coordenacao coordenacao = coordenacaoService
                .getCoordenacaoByIdUsuarioAndInstituicao(usuarioLogado.getId(), usuarioLogado.getIdInstituicao());

        List<Turma> turmas = turmaService.getTurmasByIdCoordenacao(coordenacao.getIdCoordenacao());

        ApiResponse<List<Turma>> response = ApiResponse.successForList("Turmas encontradas com sucesso", turmas);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @GetMapping("/by-turno")
    @PreAuthorize("hasAnyAuthority('ACESSO_ADMIN', 'ACESSO_COORDENADOR')")
    public ResponseEntity<Object> getTurmasByIdTurno(@RequestParam Integer idTurno) {
        List<Turma> turmas = turmaService.getTurmasByIdTurno(idTurno);
        ApiResponse<List<Turma>> response = ApiResponse.successForList("Turmas encontradas com sucesso", turmas);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }
}