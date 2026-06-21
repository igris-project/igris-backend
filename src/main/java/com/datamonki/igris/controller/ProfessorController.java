package com.datamonki.igris.controller;

import java.util.List;
import java.util.stream.Collectors;

import com.datamonki.igris.grade.model.AlocacaoGrade;
import com.datamonki.igris.grade.service.AlocacaoGradeService;
import com.datamonki.igris.academico.service.MatrizService;
import com.datamonki.igris.academico.model.Matriz;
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

import com.datamonki.igris.academico.dto.DisponibilidadeLimitadaDto;
import com.datamonki.igris.academico.model.Disponibilidade;
import com.datamonki.igris.academico.service.DisponibilidadeService;
import com.datamonki.igris.common.response.ApiResponse;
import com.datamonki.igris.usuario.dto.UsuarioDisciplinaDto;
import com.datamonki.igris.usuario.dto.UsuarioSecurityDto;
import com.datamonki.igris.usuario.model.UsuarioDisciplina;
import com.datamonki.igris.usuario.service.UsuarioDisciplinaService;
import com.datamonki.igris.usuario.service.UsuarioService;

@RestController
@RequestMapping("/professor")
@PreAuthorize("hasAuthority('ACESSO_PROFESSOR')")
public class ProfessorController {

	private final DisponibilidadeService disponibilidadeService;
	private final UsuarioDisciplinaService usuarioDisciplinaService;
	private final UsuarioService usuarioService;
	private final MatrizService matrizService;
	private AlocacaoGradeService alocacaoGradeService;

	@Autowired
	public ProfessorController(DisponibilidadeService disponibilidadeService,
	                           UsuarioDisciplinaService usuarioDisciplinaService,
	                           UsuarioService usuarioService, AlocacaoGradeService alocacaoGradeService,
	                           MatrizService matrizService) {
		this.disponibilidadeService = disponibilidadeService;
		this.usuarioDisciplinaService = usuarioDisciplinaService;
		this.usuarioService = usuarioService;
		this.alocacaoGradeService = alocacaoGradeService;
		this.matrizService = matrizService;
	}





	@GetMapping("/matrizes")
	public ResponseEntity<Object> getAllMatrizes() {
		List<Matriz> matrizes = matrizService.getAllMatrizes();
		ApiResponse<List<Matriz>> response = ApiResponse.successForList("Matrizes encontradas com sucesso", matrizes);
		return ResponseEntity.status(HttpStatus.OK).body(response);
	}

	// ================== Disponibilidade ==================

	/**
	 * Salva/Atualiza a lista de disponibilidades do professor logado para um determinado ano/semestre.
	 * Sobrescreve as disponibilidades anteriores para o mesmo período.
	 */
	@PostMapping("/minhas-disponibilidades")
	public ResponseEntity<ApiResponse<List<Disponibilidade>>> createOrUpdateMinhasDisponibilidades(
			@RequestBody List<DisponibilidadeLimitadaDto> disponibilidadesDto,
			@AuthenticationPrincipal UsuarioSecurityDto usuarioLogado) {

		List<Disponibilidade> disponibilidadesSalvas = disponibilidadeService
				.createAllDisponibilidadesProfessor(disponibilidadesDto);

		ApiResponse<List<Disponibilidade>> response = new ApiResponse.Builder<List<Disponibilidade>>(
				HttpStatus.CREATED.value(), "Disponibilidades salvas com sucesso").data(disponibilidadesSalvas).build();

		return ResponseEntity.status(HttpStatus.CREATED).body(response);
	}

	/**
	 * Busca as disponibilidades do professor logado para um ano e semestre específicos.
	 */
	@GetMapping("/minhas-disponibilidades")
	public ResponseEntity<ApiResponse<List<Disponibilidade>>> getMinhasDisponibilidades(
	        @RequestParam Integer ano,
	        @RequestParam Integer semestre,
	        @AuthenticationPrincipal UsuarioSecurityDto usuarioLogado) {

	    List<Disponibilidade> disponibilidades = disponibilidadeService.getAllByUsuarioIdAnoSemestreInstituicao(
	            usuarioLogado.getId(),
	            semestre,
	            ano,
	            usuarioLogado.getIdInstituicao());

	    ApiResponse<List<Disponibilidade>> response = new ApiResponse.Builder<List<Disponibilidade>>(
	            HttpStatus.OK.value(), "Disponibilidades encontradas com sucesso").data(disponibilidades).build();

	    return ResponseEntity.status(HttpStatus.OK).body(response);
	}



	
	// ================== Disciplinas de Preferência ==================

	/**
	 * Adiciona uma disciplina à lista de preferências do professor logado.
	 */
	@PostMapping("/minhas-disciplinas")
	public ResponseEntity<ApiResponse<UsuarioDisciplina>> addMinhaDisciplinaPreferencia(
			@RequestParam Integer idDisciplina,
			@AuthenticationPrincipal UsuarioSecurityDto usuarioLogado) {

		UsuarioDisciplinaDto dto = new UsuarioDisciplinaDto(usuarioLogado.getId(), idDisciplina);

		UsuarioDisciplina vinculo = usuarioDisciplinaService.createVinculoByProfessorLogado(dto);

		ApiResponse<UsuarioDisciplina> response = new ApiResponse.Builder<UsuarioDisciplina>(HttpStatus.CREATED.value(),
				"Disciplina adicionada às preferências com sucesso").data(vinculo).build();
		return ResponseEntity.status(HttpStatus.CREATED).body(response);
	}

	/**
	 * Salva/Atualiza a lista completa de disciplinas de preferência do professor logado.
	 * Sobrescreve as preferências anteriores.
	 */
	@PostMapping("/minhas-disciplinas/lista")
	public ResponseEntity<ApiResponse<List<UsuarioDisciplina>>> createOrUpdateMinhasDisciplinasPreferencia(
			@RequestBody List<Integer> idsDisciplinas,
			@AuthenticationPrincipal UsuarioSecurityDto usuarioLogado) {

	    List<UsuarioDisciplinaDto> dtos = idsDisciplinas.stream()
	            .map(idDisc -> new UsuarioDisciplinaDto(usuarioLogado.getId(), idDisc))
	            .collect(Collectors.toList());

		List<UsuarioDisciplina> vinculosSalvos = usuarioDisciplinaService.createAllVinculosByProfessorLogado(dtos);

		ApiResponse<List<UsuarioDisciplina>> response = new ApiResponse.Builder<List<UsuarioDisciplina>>(
				HttpStatus.CREATED.value(), "Preferências de disciplina salvas com sucesso").data(vinculosSalvos).build();
		return ResponseEntity.status(HttpStatus.CREATED).body(response);
	}

	/**
	 * Busca a lista de disciplinas de preferência do professor logado.
	 */
	@GetMapping("/minhas-disciplinas")
	public ResponseEntity<ApiResponse<List<UsuarioDisciplina>>> getMinhasDisciplinasPreferencia(
			@AuthenticationPrincipal UsuarioSecurityDto usuarioLogado) {

		List<UsuarioDisciplina> vinculos = usuarioDisciplinaService.getVinculosByUsuarioId(usuarioLogado.getId());

		ApiResponse<List<UsuarioDisciplina>> response = new ApiResponse.Builder<List<UsuarioDisciplina>>(
				HttpStatus.OK.value(), "Preferências de disciplina encontradas com sucesso").data(vinculos).build();
		return ResponseEntity.status(HttpStatus.OK).body(response);
	}

	/**
	 * Remove uma disciplina da lista de preferências do professor logado.
	 */
	@DeleteMapping("/minhas-disciplinas")
	public ResponseEntity<ApiResponse<Void>> deleteMinhaDisciplinaPreferencia(
			@RequestParam Integer idDisciplina,
			@AuthenticationPrincipal UsuarioSecurityDto usuarioLogado) {

		usuarioDisciplinaService.deleteVinculoByUsuarioIdAndDisciplinaId(usuarioLogado.getId(), idDisciplina);

		ApiResponse<Void> response = new ApiResponse.Builder<Void>(HttpStatus.OK.value(),
				"Disciplina removida das preferências com sucesso").build();
		return ResponseEntity.status(HttpStatus.OK).body(response);
	}

	@GetMapping("/meus-horarios")
	public ResponseEntity<ApiResponse<List<AlocacaoGrade>>> buscarMeusHorariosAtivos(
			@RequestParam Integer semestre, @RequestParam Integer ano,
			@AuthenticationPrincipal UsuarioSecurityDto usuarioLogado) {
		List<AlocacaoGrade> alocacoes =  alocacaoGradeService.getAlocacoesUsuarioByAnoSemestre(ano, semestre, usuarioLogado.getIdInstituicao(), usuarioLogado.getId());
		ApiResponse<List<AlocacaoGrade>> response = new ApiResponse.Builder<List<AlocacaoGrade>>(
				HttpStatus.OK.value(), "Horários encontrados com sucesso").data(alocacoes).build();
		return ResponseEntity.status(HttpStatus.OK).body(response);
	}

	@GetMapping("/minha-grade-ativa")
	public ResponseEntity<ApiResponse<List<AlocacaoGrade>>> buscarMinhaGradeAtiva(
			@AuthenticationPrincipal UsuarioSecurityDto usuarioLogado) {
		List<AlocacaoGrade> alocacoes = alocacaoGradeService.getAlocacoesAtivasDoUsuario(
				usuarioLogado.getIdInstituicao(), usuarioLogado.getId());
		ApiResponse<List<AlocacaoGrade>> response = new ApiResponse.Builder<List<AlocacaoGrade>>(
				HttpStatus.OK.value(), "Grade ativa encontrada com sucesso").data(alocacoes).build();
		return ResponseEntity.status(HttpStatus.OK).body(response);
	}

}
