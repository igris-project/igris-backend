package com.datamonki.igris.academico.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.datamonki.igris.academico.dto.DisponibilidadeDto;
import com.datamonki.igris.academico.dto.DisponibilidadeLimitadaDto;
import com.datamonki.igris.academico.model.Disponibilidade;
import com.datamonki.igris.academico.service.DisponibilidadeService;
import com.datamonki.igris.common.response.ApiResponse;
import com.datamonki.igris.usuario.dto.UsuarioSecurityDto;

@RestController
@RequestMapping("/disponibilidade")
public class DisponibilidadeController {

    @Autowired
    private DisponibilidadeService disponibilidadeService;

    @PostMapping("/coordenador")
    @PreAuthorize("hasAnyAuthority('ACESSO_COORDENADOR', 'ACESSO_ADMIN')")
    public ResponseEntity<ApiResponse<Disponibilidade>> createDisponibilidadeCoordenador(
            @RequestBody DisponibilidadeDto disponibilidadeDto) {
        Disponibilidade disponibilidade = disponibilidadeService.createDisponibilidadeCoordenador(disponibilidadeDto);

        ApiResponse<Disponibilidade> response = new ApiResponse.Builder<Disponibilidade>(HttpStatus.CREATED.value(),
                "Disponibilidade criada com sucesso").data(disponibilidade).build();

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/professor")
    @PreAuthorize("hasAnyAuthority('ACESSO_PROFESSOR')")
    public ResponseEntity<ApiResponse<Disponibilidade>> createDisponibilidadeProfessor(
            @RequestBody DisponibilidadeLimitadaDto disponibilidadeDto) {
        Disponibilidade disponibilidade = disponibilidadeService.createDisponibilidadeProfessor(disponibilidadeDto);

        ApiResponse<Disponibilidade> response = new ApiResponse.Builder<Disponibilidade>(HttpStatus.CREATED.value(),
                "Disponibilidade criada com sucesso").data(disponibilidade).build();

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/professor/lista")
    @PreAuthorize("hasAnyAuthority('ACESSO_PROFESSOR')")
    public ResponseEntity<ApiResponse<List<Disponibilidade>>> createAllDisponibilidadesProfessor(
            @RequestBody List<DisponibilidadeLimitadaDto> disponibilidadesDto) {
        List<Disponibilidade> disponibilidades = disponibilidadeService
                .createAllDisponibilidadesProfessor(disponibilidadesDto);

        ApiResponse<List<Disponibilidade>> response = new ApiResponse.Builder<List<Disponibilidade>>(
                HttpStatus.CREATED.value(), "Disponibilidades criadas com sucesso").data(disponibilidades).build();

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/minhas")
    @PreAuthorize("hasAnyAuthority('ACESSO_PROFESSOR')")
    public ResponseEntity<ApiResponse<List<Disponibilidade>>> getMinhasDisponibilidades(
            @RequestParam Integer semestre, @RequestParam Integer ano,
            @AuthenticationPrincipal UsuarioSecurityDto usuarioLogado) {
        
        Long idUsuario = (long) usuarioLogado.getId();

        List<Disponibilidade> disponibilidades = disponibilidadeService.getAllByUsuarioIdAnoSemestreInstituicao(
                idUsuario, semestre, ano, usuarioLogado.getIdInstituicao());

        ApiResponse<List<Disponibilidade>> response = new ApiResponse.Builder<List<Disponibilidade>>(
                HttpStatus.OK.value(), "Disponibilidades encontradas com sucesso").data(disponibilidades).build();

        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @GetMapping("/instituicao")
    @PreAuthorize("hasAnyAuthority('ACESSO_COORDENADOR', 'ACESSO_ADMIN')")
    public ResponseEntity<ApiResponse<List<Disponibilidade>>> getDisponibilidadesInstituicao(
            @RequestParam Integer semestre, @RequestParam Integer ano,
            @AuthenticationPrincipal UsuarioSecurityDto usuarioLogado) {
        
        List<Disponibilidade> disponibilidades = disponibilidadeService.getAllByAnoSemestreInstituicao(semestre, ano,
                usuarioLogado.getIdInstituicao());

        ApiResponse<List<Disponibilidade>> response = new ApiResponse.Builder<List<Disponibilidade>>(
                HttpStatus.OK.value(), "Disponibilidades encontradas com sucesso").data(disponibilidades).build();

        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @GetMapping
    @PreAuthorize("hasAnyAuthority('ACESSO_ADMIN')")
    public ResponseEntity<ApiResponse<List<Disponibilidade>>> getAllDisponibilidades() {
        List<Disponibilidade> disponibilidades = disponibilidadeService.getAllDisponibilidades();

        ApiResponse<List<Disponibilidade>> response = new ApiResponse.Builder<List<Disponibilidade>>(
                HttpStatus.OK.value(), "Disponibilidades encontradas com sucesso").data(disponibilidades).build();

        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @GetMapping("/usuario")
    @PreAuthorize("hasAnyAuthority('ACESSO_COORDENADOR', 'ACESSO_ADMIN')")
    public ResponseEntity<ApiResponse<List<Disponibilidade>>> getDisponibilidadesByUsuarioId(@RequestParam Long idUsuario) {
        List<Disponibilidade> disponibilidades = disponibilidadeService.getDisponibilidadesByUsuarioId(idUsuario);

        ApiResponse<List<Disponibilidade>> response = new ApiResponse.Builder<List<Disponibilidade>>(
                HttpStatus.OK.value(), "Disponibilidades encontradas com sucesso").data(disponibilidades).build();

        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @GetMapping("/usuario-periodo")
    @PreAuthorize("hasAnyAuthority('ACESSO_COORDENADOR', 'ACESSO_ADMIN')")
    public ResponseEntity<ApiResponse<List<Disponibilidade>>> getDisponibilidadesUsuarioIdPeriodo(
            @RequestParam Long idUsuario, @RequestParam Integer semestre, @RequestParam Integer ano,
            @AuthenticationPrincipal UsuarioSecurityDto usuarioLogado) {
        
        List<Disponibilidade> disponibilidades = disponibilidadeService.getAllByUsuarioIdAnoSemestreInstituicao(
                idUsuario, semestre, ano, usuarioLogado.getIdInstituicao());
        
        ApiResponse<List<Disponibilidade>> response = new ApiResponse.Builder<List<Disponibilidade>>(
                HttpStatus.OK.value(), "Disponibilidades encontradas com sucesso").data(disponibilidades).build();

        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @DeleteMapping("/usuario")
    @PreAuthorize("hasAnyAuthority('ACESSO_COORDENADOR', 'ACESSO_ADMIN')")
    public ResponseEntity<ApiResponse<List<Disponibilidade>>> deleteDisponibilidadesByUsuarioId(@RequestParam Long idUsuario) {
        List<Disponibilidade> disponibilidades = disponibilidadeService.deleteDisponibilidadesByUsuarioId(idUsuario);

        ApiResponse<List<Disponibilidade>> response = new ApiResponse.Builder<List<Disponibilidade>>(
                HttpStatus.OK.value(), "Disponibilidades deletadas com sucesso").data(disponibilidades).build();

        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @DeleteMapping("/usuario-periodo")
    @PreAuthorize("hasAnyAuthority('ACESSO_COORDENADOR', 'ACESSO_ADMIN')")
    public ResponseEntity<ApiResponse<List<Disponibilidade>>> deleteDisponibilidadesByUsuarioIdAnoSemestre(
            @RequestParam("idUsuario") Long idUsuario, @RequestParam("ano") Integer ano,
            @RequestParam("semestre") Integer semestre) {
        List<Disponibilidade> disponibilidades = disponibilidadeService.deleteDisponibilidadesByUsuarioIdAnoSemestre(idUsuario,
                semestre, ano);

        ApiResponse<List<Disponibilidade>> response = new ApiResponse.Builder<List<Disponibilidade>>(
                HttpStatus.OK.value(), "Disponibilidades deletadas com sucesso").data(disponibilidades).build();

        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @DeleteMapping
    @PreAuthorize("hasAnyAuthority('ACESSO_ADMIN')")
    public ResponseEntity<ApiResponse<List<Disponibilidade>>> deleteAllDisponibilidades() {
        List<Disponibilidade> disponibilidades = disponibilidadeService.deleteAllDisponibilidades();

        ApiResponse<List<Disponibilidade>> response = new ApiResponse.Builder<List<Disponibilidade>>(
                HttpStatus.OK.value(), "Disponibilidades deletadas com sucesso").data(disponibilidades).build();

        return ResponseEntity.status(HttpStatus.OK).body(response);
    }
}