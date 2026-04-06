package com.datamonki.igris.academico.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import com.datamonki.igris.academico.dto.MatrizDto;
import com.datamonki.igris.academico.model.Matriz;
import com.datamonki.igris.academico.service.MatrizService;
import com.datamonki.igris.common.response.ApiResponse;
import com.datamonki.igris.instituicao.model.Coordenacao;
import com.datamonki.igris.instituicao.service.CoordenacaoService;
import com.datamonki.igris.usuario.dto.UsuarioSecurityDto;

@RestController
@RequestMapping("/matriz")
public class MatrizController {

    @Autowired
    private MatrizService matrizService;

    // Injetado para validar acesso do Coordenador
    @Autowired
    private CoordenacaoService coordenacaoService;

    // Retorna o ID da coordenação se o usuário for um Coordenador
    private Optional<Integer> getIdCoordenacaoIfCoordenador(UsuarioSecurityDto usuarioLogado) {
        if (usuarioLogado.getPerfilAtivo().equals("ACESSO_COORDENADOR")) {
            Coordenacao coordenacao = coordenacaoService.getCoordenacaoByIdUsuarioAndInstituicao(usuarioLogado.getId(),
                    usuarioLogado.getIdInstituicao());
            return Optional.of(coordenacao.getIdCoordenacao());
        }
        return Optional.empty();
    }

    @PostMapping
    @PreAuthorize("hasAnyAuthority('ACESSO_ADMIN', 'ACESSO_COORDENADOR')")
    public ResponseEntity<Object> createMatriz(@RequestBody MatrizDto matrizDto,
            @AuthenticationPrincipal UsuarioSecurityDto usuarioLogado) {
        
        Optional<Integer> idCoordenacao = getIdCoordenacaoIfCoordenador(usuarioLogado);
        Matriz matriz = matrizService.createMatriz(matrizDto, idCoordenacao);

        ApiResponse<Matriz> response = ApiResponse.success("Matriz criada com sucesso", matriz);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ACESSO_ADMIN', 'ACESSO_COORDENADOR', 'ACESSO_PROFESSOR', 'ACESSO_COMUM')")
    public ResponseEntity<Object> getMatrizById(@PathVariable Integer id) {
        Matriz matriz = matrizService.getMatrizById(id);
        ApiResponse<Matriz> response = ApiResponse.success("Matriz encontrada com sucesso", matriz);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @GetMapping("/turma")
    @PreAuthorize("hasAnyAuthority('ACESSO_ADMIN', 'ACESSO_COORDENADOR', 'ACESSO_PROFESSOR', 'ACESSO_COMUM')")
    public ResponseEntity<Object> getMatrizesByIdTurma(@RequestParam Integer idTurma) {
        List<Matriz> matrizes = matrizService.getMatrizesByIdTurma(idTurma);
        ApiResponse<List<Matriz>> response = ApiResponse.successForList("Matrizes encontradas com sucesso", matrizes);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @GetMapping("/disciplina")
    @PreAuthorize("hasAnyAuthority('ACESSO_ADMIN', 'ACESSO_COORDENADOR', 'ACESSO_PROFESSOR', 'ACESSO_COMUM')")
    public ResponseEntity<Object> getMatrizesByIdDisciplina(@RequestParam Integer idDisciplina) {
        List<Matriz> matrizes = matrizService.getMatrizesByIdDisciplina(idDisciplina);
        ApiResponse<List<Matriz>> response = ApiResponse.successForList("Matrizes encontradas com sucesso", matrizes);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @GetMapping
    @PreAuthorize("hasAnyAuthority('ACESSO_ADMIN', 'ACESSO_COORDENADOR', 'ACESSO_PROFESSOR', 'ACESSO_COMUM')")
    public ResponseEntity<Object> getAllMatrizes() {
        List<Matriz> matrizes = matrizService.getAllMatrizes();
        ApiResponse<List<Matriz>> response = ApiResponse.successForList("Matrizes encontradas com sucesso", matrizes);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ACESSO_ADMIN','ACESSO_COORDENADOR')")
    public ResponseEntity<Object> deleteMatrizById(@PathVariable Integer id,
            @AuthenticationPrincipal UsuarioSecurityDto usuarioLogado) {
        
        Optional<Integer> idCoordenacao = getIdCoordenacaoIfCoordenador(usuarioLogado);
        Matriz matriz = matrizService.deleteMatrizById(id, idCoordenacao);

        ApiResponse<Matriz> response = ApiResponse.success("Matriz deletada com sucesso", matriz);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @DeleteMapping
    @PreAuthorize("hasAnyAuthority('ACESSO_ADMIN')") // Apenas ADMIN pode deletar tudo
    public ResponseEntity<Object> deleteAllMatrizes() {
        List<Matriz> matrizes = matrizService.deleteAllMatrizes();
        ApiResponse<List<Matriz>> response = ApiResponse.successForList("Matrizes deletadas com sucesso", matrizes);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @DeleteMapping("/turma")
    @PreAuthorize("hasAnyAuthority('ACESSO_ADMIN','ACESSO_COORDENADOR')")
    public ResponseEntity<Object> deleteMatrizesByIdTurma(@RequestParam Integer idTurma,
            @AuthenticationPrincipal UsuarioSecurityDto usuarioLogado) {
        
        Optional<Integer> idCoordenacao = getIdCoordenacaoIfCoordenador(usuarioLogado);
        List<Matriz> matrizes = matrizService.deleteMatrizesByIdTurma(idTurma, idCoordenacao);

        ApiResponse<List<Matriz>> response = ApiResponse.successForList("Matrizes deletadas com sucesso", matrizes);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ACESSO_ADMIN', 'ACESSO_COORDENADOR')")
    public ResponseEntity<Object> updateMatriz(@PathVariable Integer id, @RequestBody MatrizDto matrizDto,
            @AuthenticationPrincipal UsuarioSecurityDto usuarioLogado) {
        
        Optional<Integer> idCoordenacao = getIdCoordenacaoIfCoordenador(usuarioLogado);
        Matriz matriz = matrizService.updateMatriz(id, matrizDto, idCoordenacao);

        ApiResponse<Matriz> response = ApiResponse.success("Matriz atualizada com sucesso", matriz);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @PostMapping("/lista")
    @PreAuthorize("hasAnyAuthority('ACESSO_ADMIN', 'ACESSO_COORDENADOR')")
    public ResponseEntity<Object> createAllMatrizes(@RequestBody List<MatrizDto> matrizesDto,
            @AuthenticationPrincipal UsuarioSecurityDto usuarioLogado) {
        
        Optional<Integer> idCoordenacao = getIdCoordenacaoIfCoordenador(usuarioLogado);
        
        // Chama o serviço que salva em lote
        List<Matriz> matrizes = matrizService.createAllMatrizes(matrizesDto, idCoordenacao);

        ApiResponse<List<Matriz>> response = ApiResponse.successForList("Grade da turma atualizada com sucesso", matrizes);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}