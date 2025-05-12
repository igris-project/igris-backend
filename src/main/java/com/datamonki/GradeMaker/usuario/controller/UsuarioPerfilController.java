package com.datamonki.GradeMaker.usuario.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.datamonki.GradeMaker.common.response.ApiResponse;
import com.datamonki.GradeMaker.usuario.dto.UsuarioPerfilDto;
import com.datamonki.GradeMaker.usuario.service.UsuarioPerfilService;

@Controller
@RequestMapping("/public/dar-acesso")
public class UsuarioPerfilController {

	@Autowired
	private UsuarioPerfilService usuarioPerfilService;

	@PostMapping
	public ResponseEntity<ApiResponse> save(@RequestBody UsuarioPerfilDto dto) {
		return usuarioPerfilService.adicionarPerfilAoUsuario(dto);
	}

	@DeleteMapping
	public ResponseEntity<ApiResponse> delete(
			@RequestParam("usuarioEmail") String usuarioEmail,
			@RequestParam("idRole") Integer idRole,
			@RequestParam("idInstituicao") Integer idInstituicao,
			@RequestParam("emailUsuario") String emailUsuario){
		UsuarioPerfilDto dto = new UsuarioPerfilDto(usuarioEmail, idRole, idInstituicao, emailUsuario);
		return usuarioPerfilService.removerRoleDoUsuario(dto);
	}
}