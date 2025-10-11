package com.datamonki.igris.academico.controller;

import java.util.List;
import java.util.Optional;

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

import com.datamonki.igris.academico.dto.TurmaDto;
import com.datamonki.igris.academico.model.Turma;
import com.datamonki.igris.academico.service.TurmaService;
import com.datamonki.igris.common.response.ApiErrorResponse;
import com.datamonki.igris.common.response.ApiResponse;
import com.datamonki.igris.instituicao.model.Coordenacao;
import com.datamonki.igris.instituicao.service.CoordenacaoService;
import com.datamonki.igris.security.CustomUserDetailService;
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
	public ResponseEntity<Object> create(@RequestBody TurmaDto turmaDto) {
		Turma turma = turmaService.create(turmaDto);
		ApiResponse<Turma> response = ApiResponse.success("Turma criada com sucesso", turma);

		return ResponseEntity.status(HttpStatus.CREATED).body(response);
	}

	@GetMapping("/{id}")
	public ResponseEntity<Object> getById(@PathVariable Integer id) {
		Turma turma = turmaService.getById(id);
		ApiResponse<Turma> response = ApiResponse.success("Turma encontrada com sucesso", turma);

		return ResponseEntity.status(HttpStatus.OK).body(response);
	}

	@GetMapping
	public ResponseEntity<Object> getAll() {
		List<Turma> turmas = turmaService.getAll();

		ApiResponse<List<Turma>> response = ApiResponse.successForList("Turmas encontradas com sucesso", turmas);

		return ResponseEntity.status(HttpStatus.OK).body(response);
	}

	@DeleteMapping("/{id}")
	@PreAuthorize("hasAnyAuthority('ACESSO_ADMIN','ACESSO_COORDENADOR')")
	public ResponseEntity<Object> delete(@PathVariable Integer id) {
		Turma turma = turmaService.deleteById(id);

		ApiResponse<Turma> response = ApiResponse.success("Turma deletada com sucesso", turma);

		return ResponseEntity.status(HttpStatus.OK).body(response);
	}

	@DeleteMapping
	@PreAuthorize("hasAnyAuthority('ACESSO_ADMIN','ACESSO_COORDENADOR')")
	public ResponseEntity<Object> delete() {
		List<Turma> turmas = turmaService.deleteAll();

		ApiResponse<List<Turma>> response = ApiResponse.successForList("Turmas deletadas com sucesso", turmas);

		return ResponseEntity.status(HttpStatus.OK).body(response);
	}

	@PutMapping("/{id}")
	@PreAuthorize("hasAnyAuthority('ACESSO_ADMIN')")
	public ResponseEntity<Object> update(@PathVariable Integer id, @RequestBody TurmaDto turmaDto) {
		Turma turma = turmaService.update(id, turmaDto);

		ApiResponse<Turma> response = ApiResponse.success("Turma atualizada com sucesso", turma);

		return ResponseEntity.status(HttpStatus.OK).body(response);
	}

	@GetMapping("/curso/{id}")
	public ResponseEntity<Object> getByIdCurso(@PathVariable Integer id) {
		List<Turma> turmas = turmaService.getByIdCurso(id);

		ApiResponse<List<Turma>> response = ApiResponse.successForList("Turmas encontradas com sucesso", turmas);

		return ResponseEntity.status(HttpStatus.OK).body(response);
	}

	@DeleteMapping("/curso/{id}")
	@PreAuthorize("hasAnyAuthority('ACESSO_ADMIN')")
	public ResponseEntity<Object> deleteByIdCurso(@PathVariable Integer id) {
		List<Turma> turmas = turmaService.deleteByIdCurso(id);

		ApiResponse<List<Turma>> response = ApiResponse.successForList("Turmas deletadas com sucesso", turmas);

		return ResponseEntity.status(HttpStatus.OK).body(response);
	}

	@PreAuthorize("hasAnyAuthority('ACESSO_ADMIN')")
	@GetMapping("/coordenacao/{idCoordenacao}")
	public ResponseEntity<Object> getByIdCoordenacao(@PathVariable Integer idCoordenacao) {

		List<Turma> turmas = turmaService.getByIdCoordenacao(idCoordenacao);

		ApiResponse<List<Turma>> response = ApiResponse.successForList("Turmas encontradas com sucesso", turmas);

		return ResponseEntity.status(HttpStatus.OK).body(response);
	}

	@PreAuthorize("hasAnyAuthority('ACESSO_COORDENADOR')")
	@GetMapping("/coordenacao/coordenadores")
	public ResponseEntity<Object> getByCoordenadorLogado() {
		UsuarioSecurityDto usuarioLogado = CustomUserDetailService.getAuthenticatedUser();
		Optional<Coordenacao> coordenacao = coordenacaoService
				.getCoordenacaoByCoordenadorAndInstituicao(usuarioLogado.getId(), usuarioLogado.getIdInstituicao());
		if (coordenacao.isEmpty()) {
		      ApiErrorResponse.Builder errorBuilder = new ApiErrorResponse.Builder(
		                HttpStatus.NOT_FOUND.value(),
		                "Nenhuma coordenação encontrada para este usuário"
		        );
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorBuilder);
		}
		List<Turma> turmas = turmaService.getByIdCoordenacao(coordenacao.get().getIdCoordenacao());

		ApiResponse<List<Turma>> response = ApiResponse.successForList("Turmas encontradas com sucesso", turmas);

		return ResponseEntity.status(HttpStatus.OK).body(response);
	}

	@GetMapping("/turno/{idTurno}")
	public ResponseEntity<Object> getByTurno(@PathVariable Integer idTurno) {

		List<Turma> turmas = turmaService.getAll();

		ApiResponse<List<Turma>> response = ApiResponse.successForList("Turmas encontradas com sucesso", turmas);

		return ResponseEntity.status(HttpStatus.OK).body(response);
	}

}