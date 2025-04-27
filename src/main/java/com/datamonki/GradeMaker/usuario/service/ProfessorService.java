package com.datamonki.GradeMaker.usuario.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.datamonki.GradeMaker.common.response.ApiResponse;
import com.datamonki.GradeMaker.usuario.dto.UsuarioOverViewDto;
import com.datamonki.GradeMaker.usuario.dto.UsuarioProfessorDto;
import com.datamonki.GradeMaker.usuario.repository.UsuarioRepository;

@Service
public class ProfessorService {
	@Autowired
	private UsuarioRepository usuarioRepository;

	
	
	
	
	public ResponseEntity<ApiResponse> getAllUsuariosProfessor(Integer idInstituicao){
		//Usuario usuarioLogado = AuthController.getAuthenticatedUser();	
		List <UsuarioOverViewDto> usuarios = usuarioRepository.findByPerfilNomeAndInstituicaoId("ACESSO_PROFESSOR", idInstituicao).stream()
				.map(usuario->new UsuarioOverViewDto(usuario)).
				collect(Collectors.toList());
		
		return ResponseEntity.ok(new ApiResponse("Sucesso! Todos os itens retornados", usuarios));
	}
	


}
