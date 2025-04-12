package com.datamonki.GradeMaker.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import com.datamonki.GradeMaker.response.ApiResponse;
import com.datamonki.GradeMaker.service.UsuarioService;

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
	public ResponseEntity<ApiResponse> getUsuariosProfessor(@PathVariable Integer idInstituicao){
		return usuarioService.getAllUsuariosProfessor(idInstituicao);
	}
	

}
