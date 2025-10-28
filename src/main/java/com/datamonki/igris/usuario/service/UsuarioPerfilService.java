package com.datamonki.igris.usuario.service;

import com.datamonki.igris.usuario.dto.UsuarioPerfilDto;
import com.datamonki.igris.usuario.model.UsuarioPerfil;

// Interface mantida, implementação corrigida para usar Long idUsuario internamente
public interface UsuarioPerfilService {

	/**
	 * Adiciona um perfil a um usuário em uma instituição.
	 * @param dto DTO com login, idPerfil, idInstituicao, email.
	 * @return A entidade UsuarioPerfil criada.
	 */
	UsuarioPerfil adicionarPerfilAoUsuario(UsuarioPerfilDto dto);

	/**
	 * Remove um perfil de um usuário em uma instituição.
	 * @param dto DTO com login, idPerfil, idInstituicao. Email não é necessário aqui.
	 * @return O login do usuário cujo perfil foi removido.
	 */
	String removerPerfilDoUsuario(UsuarioPerfilDto dto);

}
