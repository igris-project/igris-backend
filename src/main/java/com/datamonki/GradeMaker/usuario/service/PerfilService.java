package com.datamonki.GradeMaker.usuario.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.datamonki.GradeMaker.common.exception.ValidationException;
import com.datamonki.GradeMaker.common.response.ApiResponse;
import com.datamonki.GradeMaker.usuario.dto.PerfilDto;
import com.datamonki.GradeMaker.usuario.model.Perfil;
import com.datamonki.GradeMaker.usuario.repository.PerfilRepository;

@Service
public class PerfilService {
	@Autowired
	private PerfilRepository perfilRepository;
	
	private void verificarRole(PerfilDto perfilDto) {
		List<String> messages = new ArrayList<>();
		if (perfilDto.nome().isBlank()) {
			messages.add("O campo  name está vazio");
		}else if (perfilDto.descricao().isBlank()) {
			messages.add("O campo  descricao está vazio");
		}else if(perfilDto.nome().length() < 5) {
			messages.add("O nome precisa ter mais de 5 caracateres");
		}else if(perfilRepository.findByNome(perfilDto.nome()).isPresent()) {
			messages.add("Usuário  já cadastrado");
		}	
		if (!messages.isEmpty()) {
			throw new ValidationException(messages);
		}
	}
	
	public ResponseEntity<ApiResponse> save(PerfilDto perfilDto){
		verificarRole(perfilDto);
		Perfil role = new Perfil();
		role.setNome(perfilDto.nome());
		role.setDescricao(perfilDto.descricao());
		perfilRepository.save(role);
		return ResponseEntity.ok(new ApiResponse("Acesso criado com sucesso", role));
	}
	 
	public ResponseEntity<ApiResponse> getAll(){
		List<Perfil> roles = perfilRepository.findAll();
		return ResponseEntity.ok(new ApiResponse("Sucesso! Lista de roles cadastradas", roles));
	}
	
}
