package com.datamonki.igris.usuario.service;

import java.util.List;

import com.datamonki.igris.common.link.InformacoesTokenDto;
import com.datamonki.igris.common.link.ValidacaoLinkDto;
import com.datamonki.igris.instituicao.model.Coordenacao;
import com.datamonki.igris.usuario.dto.SenhaDto;
import com.datamonki.igris.usuario.dto.UsuarioComEmailDto;
import com.datamonki.igris.usuario.dto.UsuarioDto;
import com.datamonki.igris.usuario.dto.UsuarioOverViewDto;
import com.datamonki.igris.usuario.dto.UsuarioProfessorCompletoDto;
import com.datamonki.igris.usuario.dto.UsuarioTrocaSenhaDto;
import com.datamonki.igris.usuario.model.PerfilEnum;
import com.datamonki.igris.usuario.model.Usuario;

public interface UsuarioService {

	// Criar usuário
	Usuario save(UsuarioDto usuarioDto);

	// Criar usuário com perfil
	Usuario saveComPerfil(UsuarioComEmailDto usuarioDto, PerfilEnum nomePerfl, Integer idInstituicao);

	// Listar todos os usuários
	List<Usuario> getAll();

	// Listar todos os usuários simples
	List<UsuarioOverViewDto> getAllUsuariosSimples();

	// Listar todos os usuários coordenador
	List<UsuarioOverViewDto> getAllUsuariosCoordenador(Integer idInstituicao);

	// Atualizar senha
	Void updateSenha(UsuarioTrocaSenhaDto dto);

	// Esquecer senha
	Void esqueciSenha(String email);

	// Validar token
	Void validarTokenTrocaSenha(String token, SenhaDto senhaDto);

	String gerarLinkCadastroProfessores();

	InformacoesTokenDto validarTokenCadastrarUserProfessor(String token, UsuarioComEmailDto usuarioProfessor);

	Boolean validarTokenDeCadastroProfessor(String token);

	Boolean validarTokenDeTrocarSenha(String token);

	List<UsuarioOverViewDto> getAllUsuariosProfessor(Integer idInstituicao);

	List<UsuarioOverViewDto> getAllUsuariosProfessorPelaInstituicaoCoordenacao(Integer idInstituicao,
			Integer idCoordenacao);

	UsuarioProfessorCompletoDto getUsuarioProfessorCompleto(Integer idUsuario, Integer idInstituicao);

	List<UsuarioOverViewDto> getAllUsuariosProfessorInativo(Integer idInstituicao);

	Void atualizarStatusProfessor(String login, Integer idInstituicao, Boolean status);
	
	

}
