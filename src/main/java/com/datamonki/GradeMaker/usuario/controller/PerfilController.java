package com.datamonki.GradeMaker.usuario.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import com.datamonki.GradeMaker.common.response.ApiResponse;
import com.datamonki.GradeMaker.usuario.dto.PerfilDto;
import com.datamonki.GradeMaker.usuario.service.PerfilService;

@Controller
@RequestMapping("/public/acessos")
public class PerfilController {

	@Autowired
	private PerfilService perfilService;

	@PostMapping
	public ResponseEntity<ApiResponse> save(@RequestBody PerfilDto perfilDto) {
		return perfilService.save(perfilDto);
	}

	@GetMapping
	public ResponseEntity<ApiResponse> getAll() {
		return perfilService.getAll();
	}
}