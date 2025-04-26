package com.datamonki.GradeMaker.usuario.controller;

import java.util.Arrays;
import java.util.Base64;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.datamonki.GradeMaker.common.response.ApiResponse;
import com.datamonki.GradeMaker.security.AuthController;
import com.datamonki.GradeMaker.usuario.dto.SenhaDto;
import com.datamonki.GradeMaker.usuario.dto.UsuarioDto;
import com.datamonki.GradeMaker.usuario.model.Usuario;
import com.datamonki.GradeMaker.usuario.service.UsuarioService;


import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/public/usuarios")
public class UsuarioController {

	@Autowired
	private UsuarioService usuarioService;

	
	@PostMapping
	public ResponseEntity<ApiResponse> save(@RequestBody UsuarioDto usuarioDto) {
		return usuarioService.save(usuarioDto);
	}
	
	@PostMapping("/esqueci-senha")
	public ResponseEntity<ApiResponse> esqueciSenha(@RequestParam String email){
		return usuarioService.esqueciSenha(email);
	}
	

	@GetMapping("/trocar-senha/{token}")
	public ResponseEntity<ApiResponse> validarTokenTrocarSenha(@PathVariable String token, @RequestBody SenhaDto senhaDto) {
	    return usuarioService.validarToken(token, senhaDto);
	}
	

		
	
	


}