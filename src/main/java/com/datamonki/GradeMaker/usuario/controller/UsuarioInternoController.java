package com.datamonki.GradeMaker.usuario.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import com.datamonki.GradeMaker.common.response.ApiResponse;
import com.datamonki.GradeMaker.usuario.dto.UsuarioDto;
import com.datamonki.GradeMaker.usuario.dto.UsuarioTrocaSenhaDto;
import com.datamonki.GradeMaker.usuario.model.PerfilEnum;
import com.datamonki.GradeMaker.usuario.service.UsuarioService; 

@Controller
@RequestMapping("/usuario-interno")
public class UsuarioInternoController {

	@Autowired
	private UsuarioService usuarioService;

	
	@GetMapping
	public ResponseEntity<ApiResponse> getAll() {
		return usuarioService.getAllUsuariosSimples();
	}
	
	
	
	@GetMapping("/professores/{idInstituicao}")
	@PreAuthorize("hasRole('ACESSO_ADMIN')")
	public ResponseEntity<ApiResponse> getUsuariosProfessor(@PathVariable Integer idInstituicao){
		return usuarioService.getAllUsuariosProfessor(idInstituicao);
	}
	
	
	@PreAuthorize("hasAnyAuthority('ACESSO_ADMIN')")
	@GetMapping("/coordenadores/{idInstituicao}")
	public ResponseEntity<ApiResponse> getUsuariosCoordenador(@PathVariable Integer idInstituicao){
		return usuarioService.getAllUsuariosProfessor(idInstituicao);
	}
	
	
	@PostMapping("/cadastrar-admin")
	@PreAuthorize("hasAnyAuthority('ACESSO_ADMIN')")
	public ResponseEntity<ApiResponse> saveAdmin(@RequestBody UsuarioDto usuarioDto) {
		
		return usuarioService.saveComPerfil(usuarioDto, PerfilEnum.ACESSO_ADMIN.getNome(), 1);
	}
	
	
	@PostMapping("/trocar-senha")
	public ResponseEntity<ApiResponse> updateSeha(@RequestBody UsuarioTrocaSenhaDto dto) {
		
		return usuarioService.updateSenha(dto);
	}
	

	
	
	
}
