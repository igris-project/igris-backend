package com.datamonki.GradeMaker.usuario.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import com.datamonki.GradeMaker.common.response.ApiResponse;
import com.datamonki.GradeMaker.security.AuthController;
import com.datamonki.GradeMaker.usuario.dto.UsuarioDto;
import com.datamonki.GradeMaker.usuario.model.Usuario;
import com.datamonki.GradeMaker.usuario.service.UsuarioService;

@Controller
@RequestMapping("/public/usuarios")
public class UsuarioController {

	@Autowired
	private UsuarioService usuarioService;


	@PostMapping
	public ResponseEntity<ApiResponse> save(@RequestBody UsuarioDto usuarioDto) {
		return usuarioService.save(usuarioDto);
	}
	
	
	
	
	
}