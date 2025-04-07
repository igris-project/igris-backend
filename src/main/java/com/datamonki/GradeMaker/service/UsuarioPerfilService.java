package com.datamonki.GradeMaker.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.datamonki.GradeMaker.dto.UsuarioPerfilDto;
import com.datamonki.GradeMaker.exceptions.ValidationException;
import com.datamonki.GradeMaker.model.Instituicao;
import com.datamonki.GradeMaker.model.Perfil;
import com.datamonki.GradeMaker.model.Usuario;
import com.datamonki.GradeMaker.model.UsuarioPerfil;
import com.datamonki.GradeMaker.repository.InstituicaoRepository;
import com.datamonki.GradeMaker.repository.PerfilRepository;
import com.datamonki.GradeMaker.repository.UsuarioPerfilRepository;
import com.datamonki.GradeMaker.repository.UsuarioRepository;
import com.datamonki.GradeMaker.response.ApiResponse;

import jakarta.transaction.Transactional;

@Service
public class UsuarioPerfilService {
	
	@Autowired
	private UsuarioRepository usuarioRepository;
	@Autowired
	private PerfilRepository perfilRepository;
	@Autowired
	private InstituicaoRepository instituicaoRepository;
	@Autowired
	private UsuarioPerfilRepository usuarioPerfilRepository;
	

	private void verificar(UsuarioPerfilDto dto) {
		List<String> messages = new ArrayList<>();
		if (dto.usuarioEmail() == null) {
			messages.add("O campo  email do usuário está vazio");
		}else if (dto.perfilId() == null) {
			messages.add("O campo  role está vazio");
		}else if(usuarioRepository.findByEmail(dto.usuarioEmail()).isEmpty()) {
			messages.add("Usuário  não cadastrado");
		}else if(perfilRepository.findById(dto.perfilId()).isEmpty()) {
			messages.add("Perfil não cadastrada");
		}	
		
		if (!messages.isEmpty()) {
			throw new ValidationException(messages);
		}
	}
	
	@Transactional
	public ResponseEntity<ApiResponse> adicionarPerfilAoUsuario(UsuarioPerfilDto dto) {
	    verificar(dto); // Verifica se os dados são válidos
	    
	    Usuario usuario = usuarioRepository.findByEmail(dto.usuarioEmail())
	        .orElseThrow(() -> new ValidationException(List.of("Usuário não encontrado")));
	    Perfil perfil = perfilRepository.findById(dto.perfilId())
	        .orElseThrow(() -> new ValidationException(List.of("Perfil não encontrado")));
	    Instituicao instituicao = instituicaoRepository.findById(dto.instituicaoId())
	        .orElseThrow(() -> new ValidationException(List.of("Instituição não encontrada")));

	    // Cria a relação na tabela intermediária 'usuario_perfil'
	    UsuarioPerfil usuarioPerfil = new UsuarioPerfil();
	    usuarioPerfil.setUsuario(usuario);
	    usuarioPerfil.setPerfil(perfil);
	    usuarioPerfil.setInstituicao(instituicao);

	    usuarioPerfilRepository.save(usuarioPerfil);

	    return ResponseEntity.ok(new ApiResponse("Acesso concedido com sucesso", usuario.getUsername()));
	}


	//Uma maneira diferente de remover um elemento da tabela intermediária com spring
	@Transactional
    public ResponseEntity<ApiResponse> removerRoleDoUsuario(UsuarioPerfilDto dto) {
		verificar(dto);
		Usuario usuario = usuarioRepository.findByEmail(dto.usuarioEmail()).get();
		Perfil role =  perfilRepository.findById(dto.perfilId()).get();
		usuario.getPerfis().remove(role);
		return ResponseEntity.ok(new ApiResponse("Acesso removido com sucesso", usuario.getUsername()));
	}
	
	
}
