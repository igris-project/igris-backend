package com.datamonki.igris.usuario.service;

import java.util.List;

import com.datamonki.igris.common.link.dto.InformacoesTokenDto;
import com.datamonki.igris.usuario.dto.SenhaDto;
import com.datamonki.igris.usuario.dto.UsuarioComEmailDto;
import com.datamonki.igris.usuario.dto.UsuarioDto;
import com.datamonki.igris.usuario.dto.UsuarioOverViewDto;
import com.datamonki.igris.usuario.dto.UsuarioProfessorCompletoDto;
import com.datamonki.igris.usuario.dto.UsuarioTrocaSenhaDto;
import com.datamonki.igris.usuario.model.PerfilEnum;
import com.datamonki.igris.usuario.model.Usuario;
import com.datamonki.igris.usuario.dto.UsuarioGeralDto;
import java.util.Map;

public interface UsuarioService {

	/**
	 * Cria um usuário básico (sem perfil específico inicial, assume perfil COMUM via trigger).
	 * @param usuarioDto DTO com login, nome, apelido e senha.
	 * @return A entidade Usuario criada.
	 */
	Usuario createUsuario(UsuarioDto usuarioDto);

	/**
	 * Cria um usuário já associando-o a um perfil e instituição específicos.
	 * @param usuarioDto DTO com login, nome, apelido, senha e email.
	 * @param nomePerfil O enum do perfil a ser associado.
	 * @param idInstituicao O ID da instituição.
	 * @return A entidade Usuario criada.
	 */
	Usuario createUsuarioComPerfil(UsuarioComEmailDto usuarioDto, PerfilEnum nomePerfil, Integer idInstituicao);

	/**
	 * Lista todos os usuários cadastrados no sistema.
	 * @return Lista de entidades Usuario.
	 */
	List<Usuario> getAllUsuarios();

	/**
	 * Lista todos os usuários com uma visão simplificada (ID, login, nome).
	 * @return Lista de UsuarioOverViewDto.
	 */
	List<UsuarioOverViewDto> getAllUsuariosSimples();

	/**
	 * Lista usuários (visão simplificada) com perfil COORDENADOR em uma instituição específica.
	 * @param idInstituicao ID da instituição.
	 * @return Lista de UsuarioOverViewDto.
	 */
	List<UsuarioOverViewDto> getAllUsuariosCoordenador(Integer idInstituicao);

	/**
	 * Atualiza a senha do usuário autenticado.
	 * @param dto DTO com senha antiga, nova e confirmação.
	 */
	void updateMinhaSenha(UsuarioTrocaSenhaDto dto);

	/**
	 * Inicia o processo de recuperação de senha, enviando um link para o email fornecido.
	 * @param email Email do usuário.
	 */
	void solicitarRecuperacaoSenha(String email);

	/**
	 * Valida o token de recuperação de senha e define a nova senha.
	 * @param token Token recebido por email.
	 * @param senhaDto DTO com a nova senha e confirmação.
	 */
	void validarTokenEAtualizarSenha(String token, SenhaDto senhaDto);

	/**
	 * Gera um link de cadastro para um novo professor, associado ao coordenador/instituição que o gerou.
	 * @param idUsuarioCoordenador ID do coordenador (Long).
	 * @param idInstituicao ID da instituição.
	 * @return A URL do link de cadastro.
	 */
	String gerarLinkCadastroProfessor(Long idUsuarioCoordenador, Integer idInstituicao);

	/**
	 * Valida o token de cadastro de professor e cria o usuário professor.
	 * @param token Token recebido no link.
	 * @param usuarioProfessor DTO com os dados do novo professor (login, nome, apelido, senha, email).
	 * @return Informações extraídas do token.
	 */
	InformacoesTokenDto validarTokenECadastrarProfessor(String token, UsuarioComEmailDto usuarioProfessor);

	/**
	 * Apenas valida se um token é um token válido de cadastro de professor.
	 * @param token O token JWT.
	 * @return true se for um token válido e do tipo correto.
	 */
	boolean isTokenCadastroProfessorValido(String token);

	/**
	 * Apenas valida se um token é um token válido de troca de senha.
	 * @param token O token JWT.
	 * @return true se for um token válido e do tipo correto.
	 */
	boolean isTokenTrocaSenhaValido(String token);

	/**
	 * Lista usuários (visão simplificada) com perfil PROFESSOR em uma instituição específica.
	 * @param idInstituicao ID da instituição.
	 * @return Lista de UsuarioOverViewDto.
	 */
	List<UsuarioOverViewDto> getAllUsuariosProfessor(Integer idInstituicao);

	/**
	 * Lista usuários (visão simplificada) com perfil PROFESSOR vinculados a uma coordenação e instituição.
	 * @param idInstituicao ID da instituição.
	 * @param idCoordenacao ID da coordenação.
	 * @return Lista de UsuarioOverViewDto.
	 */
	List<UsuarioOverViewDto> getAllUsuariosProfessorByInstituicaoCoordenacao(Integer idInstituicao, Integer idCoordenacao);

	/**
	 * Retorna dados completos de um professor (dados básicos, disciplinas, disponibilidades) para uma instituição.
	 * @param idUsuario ID do professor (Long).
	 * @param idInstituicao ID da instituição.
	 * @return DTO com os dados completos.
	 */
	UsuarioProfessorCompletoDto getUsuarioProfessorCompleto(Long idUsuario, Integer idInstituicao);

	/**
	 * Lista usuários (visão simplificada) com perfil PROFESSOR inativo em uma instituição.
	 * @param idInstituicao ID da instituição.
	 * @return Lista de UsuarioOverViewDto.
	 */
	List<UsuarioOverViewDto> getAllUsuariosProfessorInativos(Integer idInstituicao);

	/**
	 * Ativa ou desativa o perfil de PROFESSOR de um usuário em uma instituição.
	 * @param login Login do usuário.
	 * @param idInstituicao ID da instituição.
	 * @param status true para ativar, false para desativar.
	 */
	void atualizarStatusPerfilProfessor(String login, Integer idInstituicao, Boolean status);

	/**
	 * Verifica se a senha do usuário é a senha padrão (mudar123).
	 * @param idUsuario ID do usuário.
	 * @return true se a senha for a padrão, false caso contrário.
	 */
	boolean verificarSenhaPadrao(Long idUsuario);

	/**
	 * Deleta um usuário por ID.
	 * @param idUsuario ID do usuário.
	 * @return O usuário deletado.
	 */
	Usuario deleteUsuarioById(Long idUsuario);

	/**
	 * Retorna todos os usuários de uma instituição, agrupados pelo nome do perfil.
	 */
	Map<String, List<UsuarioGeralDto>> getUsuariosAgrupadosPorInstituicao(Integer idInstituicao);

	/**
	 * Sincroniza os perfis de um usuário em uma instituição.
	 */
	void sincronizarPerfisUsuario(Long idUsuario, Integer idInstituicao, List<String> perfisDesejados);
}
