package com.datamonki.GradeMaker.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.datamonki.GradeMaker.dto.UsuarioRoleDto;
import com.datamonki.GradeMaker.exceptions.ValidationException;
import com.datamonki.GradeMaker.model.Role;
import com.datamonki.GradeMaker.model.Usuario;
import com.datamonki.GradeMaker.repository.RoleRepository;
import com.datamonki.GradeMaker.repository.UsuarioRepository;
import com.datamonki.GradeMaker.response.ApiResponse;

import jakarta.transaction.Transactional;

@Service
public class UsuarioRoleService {
	
	@Autowired
	private UsuarioRepository usuarioRepository;
	@Autowired
	private RoleRepository roleRepository;

	private void verificar(UsuarioRoleDto dto) {
		List<String> messages = new ArrayList<>();
		if (dto.usuarioId() == null) {
			messages.add("O campo  idUsuario está vazio");
		}else if (dto.roleId() == null) {
			messages.add("O campo  role está vazio");
		}else if(usuarioRepository.findById(dto.usuarioId()).isEmpty()) {
			messages.add("Usuário  não cadastrado");
		}else if(roleRepository.findById(dto.roleId()).isEmpty()) {
			messages.add("Role não cadastrada");
		}	
		
		if (!messages.isEmpty()) {
			throw new ValidationException(messages);
		}
	}
	//Uma maneira diferente de adcionar mais um elemento em uma tabela intermediária com spring
	@Transactional
    public ResponseEntity<ApiResponse> adicionarRoleAoUsuario(UsuarioRoleDto dto) {
		
		verificar(dto);
		Usuario usuario = usuarioRepository.findById(dto.usuarioId()).get();
		Role role =  roleRepository.findById(dto.roleId()).get();
		usuario.getRole().add(role);
		return ResponseEntity.ok(new ApiResponse("Acesso concedido com sucesso", usuario.getUsername()));
	}
	
	//Uma maneira diferente de remover um elemento da tabela intermediária com spring
	@Transactional
    public ResponseEntity<ApiResponse> removerRoleDoUsuario(UsuarioRoleDto dto) {
		verificar(dto);
		Usuario usuario = usuarioRepository.findById(dto.usuarioId()).get();
		Role role =  roleRepository.findById(dto.roleId()).get();
		usuario.getRole().remove(role);
		return ResponseEntity.ok(new ApiResponse("Acesso removido com sucesso", usuario.getUsername()));
	}
	
	
}
