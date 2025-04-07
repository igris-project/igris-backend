package com.datamonki.GradeMaker.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.datamonki.GradeMaker.dto.UsuarioDto;
import com.datamonki.GradeMaker.dto.UsuarioPerfilDto;
import com.datamonki.GradeMaker.exceptions.ValidationException;
import com.datamonki.GradeMaker.model.Instituicao;
import com.datamonki.GradeMaker.model.Usuario;
import com.datamonki.GradeMaker.repository.UsuarioRepository;
import com.datamonki.GradeMaker.response.ApiResponse;


@Service
public class UsuarioService {
	@Autowired
	private UsuarioRepository usuarioRepository;
	@Autowired
	private PasswordEncoder passwordEncoder;
	
	private void verificarUsuario(UsuarioDto usuarioDto) {
		List<String> messages = new ArrayList<>();
		if (usuarioDto.email().isBlank()) {
			messages.add("O campo  email está vazio");
		}else if (usuarioDto.password().isBlank()) {
			messages.add("O campo  password está vazio");
		}else if(usuarioRepository.findByEmail(usuarioDto.email()).isPresent()) {
			messages.add("Email já cadastrado");
		}else if(usuarioDto.password().length() < 5) {
			messages.add("A senha precisa ter mais de 5 caracateres");
		}	
		
		if (!messages.isEmpty()) {
			throw new ValidationException(messages);
		}
	
	}
	

	public ResponseEntity<ApiResponse> save (UsuarioDto usuarioDto){
		verificarUsuario(usuarioDto);
		String senhaCodificada = passwordEncoder.encode(usuarioDto.password());
		Usuario usuario = new Usuario();
		usuario.setEmail(usuarioDto.email());
		usuario.setNome(usuarioDto.nome());
		usuario.setPassword(senhaCodificada);
		usuarioRepository.save(usuario);
		return ResponseEntity.ok(new ApiResponse("Usuário cadastrado com sucesso", usuario.getUsername()));
		
	}
	

	

	
}
