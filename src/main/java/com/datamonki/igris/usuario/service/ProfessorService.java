package com.datamonki.igris.usuario.service;

import java.util.List;

import com.datamonki.igris.usuario.dto.UsuarioOverViewDto;
import com.datamonki.igris.usuario.dto.UsuarioProfessorCompletoDto;


public interface ProfessorService {
	
	//Listar todos os professores
	List<UsuarioOverViewDto> getAllUsuariosProfessor(Integer idInstituicao);
	
	UsuarioProfessorCompletoDto getUsuarioProfessorCompleto(Integer idUsuario, Integer idInstituicao);
	
	List<UsuarioOverViewDto> getAllUsuariosProfessorInativo(Integer idInstituicao);
	
	Void atualizarStatusProfessor(String login, Integer idInstituicao, Boolean status);
}
