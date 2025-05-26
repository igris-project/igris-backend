package com.datamonki.GradeMaker.academico.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.datamonki.GradeMaker.academico.dto.DisponibilidadeDto;
import com.datamonki.GradeMaker.academico.dto.DisponibilidadeLimitadaDto;
import com.datamonki.GradeMaker.academico.service.DisponibilidadeService;
import com.datamonki.GradeMaker.common.response.ApiResponse;
import com.datamonki.GradeMaker.security.CustomUserDetailService;
import com.datamonki.GradeMaker.usuario.dto.UsuarioSecurityDto;

import org.springframework.security.access.prepost.PreAuthorize;

@RestController
@RequestMapping("/disponibilidade")
public class DisponibilidadeController {
	
	@Autowired
	private DisponibilidadeService disponibilidadeService;
	
	//Faz a requisicao para criar uma disponibilidade
	@PostMapping("/coordenador")
	public ResponseEntity<ApiResponse> saveByCoordenador(@RequestBody DisponibilidadeDto disponibilidadeDto) {
		return disponibilidadeService.saveByCoordenador(disponibilidadeDto);
	}
	
	//Faz a requisicao para criar uma disponibilidade
	@PostMapping("/coordenador/lista")
	public ResponseEntity<ApiResponse> saveAllByCoordenador(@RequestBody List<DisponibilidadeDto> disponibilidadesDto) {
		return disponibilidadeService.saveAllByCoordenador(disponibilidadesDto);
	}
	
	

	//Faz a requisicao para criar uma disponibilidade
	@PostMapping("/professor")
	public ResponseEntity<ApiResponse> saveByProfessor(@RequestBody DisponibilidadeLimitadaDto disponibilidadeDto) {
		return disponibilidadeService.saveByProfessor(disponibilidadeDto);
	}
	
	//Faz a requisicao para criar uma disponibilidade
	@PostMapping("/professor/lista")
	public ResponseEntity<ApiResponse> saveAllByProfessor(@RequestBody List<DisponibilidadeLimitadaDto> disponibilidadesDto) {
		return disponibilidadeService.saveAllByProfessor(disponibilidadesDto);
	}
	
	
	//Get de todas as disponbilidades cadastradas 	
	@GetMapping ("professor/{semestre}/{ano}")
	public ResponseEntity<ApiResponse> getAllByIdProfessorLogadoAnoSemestre(
			 @PathVariable Integer semestre, @PathVariable Integer ano) {
		UsuarioSecurityDto usuarioLogado = CustomUserDetailService.getAuthenticatedUser();
		return disponibilidadeService.getAllByIdProfessorAnoSemestreInstituicao(usuarioLogado.getId() ,semestre, ano, usuarioLogado.getIdInstituicao());
	}
		
	
	//Get de todas as disponbilidades cadastradas 	
	@GetMapping ("coordenador/{idProfessor}/{semestre}/{ano}")
	public ResponseEntity<ApiResponse> getByIdProfessorAnoSemestre(
			 @PathVariable Integer idProfessor,@PathVariable Integer semestre, @PathVariable Integer ano) {
		UsuarioSecurityDto usuarioLogado = CustomUserDetailService.getAuthenticatedUser();
		return disponibilidadeService.getAllByIdProfessorAnoSemestreInstituicao(idProfessor,semestre, ano,usuarioLogado.getIdInstituicao());
	}
	
	//Get de todas as disponbilidades cadastradas 	
	@GetMapping ("coordenador/{semestre}/{ano}")
	public ResponseEntity<ApiResponse> getAllByAnoSemestreInstituicao(
			 @PathVariable Integer semestre, @PathVariable Integer ano) {
		UsuarioSecurityDto usuarioLogado = CustomUserDetailService.getAuthenticatedUser();
		return disponibilidadeService.getAllByAnoSemestreInstituicao(semestre, ano,usuarioLogado.getIdInstituicao());
	}
	
	
	
	
	
	
	
	
	//Get de todas as disponbilidades cadastradas 	
	@GetMapping 
	public ResponseEntity<ApiResponse> getAll() {
		return disponibilidadeService.getAll();
	}
	
	@GetMapping("/professor/{idProfessor}")
	public ResponseEntity<ApiResponse> getByidProfessor(@PathVariable Integer idProfessor) {
		return disponibilidadeService.getByIdProfessor(idProfessor);
	}
	
	@DeleteMapping("/professor/{idProfessor}")	
	public ResponseEntity<ApiResponse> deleteByIdProfessor(@PathVariable Integer idProfessor) {
		return disponibilidadeService.deleteByIdProfessor(idProfessor);
	}
	
	@DeleteMapping("/professor")	
	public ResponseEntity<ApiResponse> deleteByIdProfessorAnoSemestre(
			@RequestParam("idProfessor") Integer idProfessor,
			@RequestParam("ano") Integer ano, 
			@RequestParam("semestre") Integer semestre) {
		return disponibilidadeService.deleteByIdProfessorAnoSemestre(idProfessor, semestre, ano);
	}

	@DeleteMapping
	public ResponseEntity<ApiResponse> deleteAll() {
		return disponibilidadeService.deleteAll();
	}
}