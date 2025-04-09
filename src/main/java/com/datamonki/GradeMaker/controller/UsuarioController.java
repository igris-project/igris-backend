package com.datamonki.GradeMaker.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import com.datamonki.GradeMaker.dto.UsuarioDto;
import com.datamonki.GradeMaker.model.Usuario;
import com.datamonki.GradeMaker.response.ApiResponse;
import com.datamonki.GradeMaker.security.AuthController;
import com.datamonki.GradeMaker.service.UsuarioService;

@Controller
@RequestMapping("/public/usuarios")
public class UsuarioController {

	@Autowired
	private UsuarioService usuarioService;


	@PostMapping
	public ResponseEntity<ApiResponse> save(@RequestBody UsuarioDto usuarioDto) {
		return usuarioService.save(usuarioDto);
	}
	
	@GetMapping
	public ResponseEntity<ApiResponse> getAll() {
		return usuarioService.getAllUsuariosSimples();
	}
	
	@GetMapping("/professores")
	public ResponseEntity<ApiResponse> getUsuariosProfessor(){
		return usuarioService.getUsuariosProfessor();
	}
	
	
	
	
	
}