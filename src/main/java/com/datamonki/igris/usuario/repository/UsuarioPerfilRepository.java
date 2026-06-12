package com.datamonki.igris.usuario.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.datamonki.igris.usuario.model.Usuario;
import com.datamonki.igris.usuario.model.UsuarioPerfil;

import jakarta.transaction.Transactional;

/**
 * Repositório para operações CRUD na entidade de associação UsuarioPerfil.
 */
@Repository
public interface UsuarioPerfilRepository extends JpaRepository<UsuarioPerfil, Integer> {

	/**
	 * Busca entidades Usuario associadas a um nome de perfil específico.
	 * @param perfilNome Nome do perfil (ex: "ACESSO_COORDENADOR").
	 * @return Lista de Usuario.
	 */
	@Query("SELECT up.usuario FROM UsuarioPerfil up WHERE up.perfil.nome = :perfilNome")
	List<Usuario> findUsuarioByPerfilNome(@Param("perfilNome") String perfilNome);

	/**
	 * Busca todas as associações UsuarioPerfil para um usuário específico pelo login.
	 * @param login Login do usuário.
	 * @return Lista de UsuarioPerfil.
	 */
	List<UsuarioPerfil> findByUsuarioLogin(String login);

	/**
	 * Busca as associações UsuarioPerfil ativas para um usuário (exceto o perfil COMUM, ID 4).
	 * @param login Login do usuário.
	 * @return Lista de UsuarioPerfil ativos (não-comuns).
	 */
	@Query("SELECT up FROM UsuarioPerfil up " + "WHERE up.usuario.login = :login " + "AND up.ativo = true "
			+ "AND up.perfil.idPerfil != 5")
	List<UsuarioPerfil> findPerfisAtivosByUsuarioLogin(@Param("login") String login);

	/**
	 * Busca entidades Usuario que possuem algum perfil inativo em uma instituição específica.
	 * @param idInstituicao ID da Instituição.
	 * @return Lista de Usuario com perfis inativos na instituição.
	 */
	@Query("SELECT DISTINCT up.usuario FROM UsuarioPerfil up "
	        + "WHERE up.instituicao.idInstituicao = :idInstituicao "
			+ "AND up.ativo = false")
	List<Usuario> findUsuariosInativosPorInstituicao(@Param("idInstituicao") Integer idInstituicao);

	/**
	 * Busca entidades Usuario que possuem um perfil específico inativo em uma instituição específica.
	 * @param nomePerfil Nome do perfil.
	 * @param idInstituicao ID da Instituição.
	 * @return Lista de Usuario com o perfil especificado inativo na instituição.
	 */
	@Query("SELECT up.usuario FROM UsuarioPerfil up " + "WHERE up.instituicao.idInstituicao = :idInstituicao "
			+ "AND up.perfil.nome = :nomePerfil " + "AND up.ativo = false")
	List<Usuario> findUsuariosInativosPorInstituicaoEPerfil(@Param("nomePerfil") String nomePerfil,
			@Param("idInstituicao") Integer idInstituicao);

	/**
	 * Busca uma associação UsuarioPerfil específica pela combinação única de login, nome do perfil e ID da instituição.
	 * @param login Login do usuário.
	 * @param perfilNome Nome do perfil.
	 * @param idInstituicao ID da Instituição.
	 * @return Optional contendo UsuarioPerfil, se encontrado.
	 */
	Optional<UsuarioPerfil> findByUsuarioLoginAndPerfilNomeAndInstituicaoIdInstituicao(String login, String perfilNome,
			Integer idInstituicao);

	/**
	 * Verifica se existe algum perfil associado a um determinado email.
	 * @param emailUsuario Email a ser verificado.
	 * @return true se o email existe em alguma associação UsuarioPerfil.
	 */
	boolean existsByEmailUsuario(String emailUsuario);

	/**
	 * Busca uma associação UsuarioPerfil ativa pela combinação única de login, nome do perfil e ID da instituição.
	 * @param login Login do usuário.
	 * @param perfil Nome do perfil.
	 * @param idInstituicao ID da Instituição.
	 * @return Optional contendo UsuarioPerfil ativo, se encontrado.
	 */
	Optional<UsuarioPerfil> findByUsuarioLoginAndPerfilNomeAndInstituicaoIdInstituicaoAndAtivoTrue(String login,
			String perfil, Integer idInstituicao);

	/**
	 * Verifica se existe uma associação UsuarioPerfil ativa pela combinação única de ID do usuário, nome do perfil e ID da instituição.
	 * @param idUsuario ID do usuário (Long).
	 * @param perfil Nome do perfil.
	 * @param idInstituicao ID da Instituição.
	 * @return true se a associação ativa existe.
	 */
	// CORRIGIDO: idUsuario de Integer para Long
	boolean existsByUsuarioIdUsuarioAndPerfilNomeAndInstituicaoIdInstituicaoAndAtivoTrue(Long idUsuario,
			String perfil, Integer idInstituicao);

	/**
	 * Atualiza o status (ativo/inativo) de uma associação UsuarioPerfil específica.
	 * @param idUsuario ID do usuário (Long).
	 * @param nomePerfil Nome do perfil.
	 * @param idInstituicao ID da Instituição.
	 * @param ativo Novo status (true para ativo, false para inativo).
	 * @return O número de linhas afetadas (deve ser 1 se a atualização foi bem-sucedida).
	 */
	@Transactional
	@Modifying
	@Query("""
	    UPDATE UsuarioPerfil up
	       SET up.ativo = :ativo
	     WHERE up.usuario.idUsuario = :idUsuario
	       AND up.perfil.nome = :nomePerfil
	       AND up.instituicao.idInstituicao = :idInstituicao
	""")
	Integer atualizarStatusPerfil(@Param("idUsuario") Long idUsuario,
	                              @Param("nomePerfil") String nomePerfil,
			                      @Param("idInstituicao") Integer idInstituicao,
			                      @Param("ativo") boolean ativo);

	@Query("SELECT up FROM UsuarioPerfil up JOIN FETCH up.usuario u JOIN FETCH up.perfil p WHERE up.instituicao.idInstituicao = :idInstituicao")
	List<UsuarioPerfil> findComUsuarioEPerfilByInstituicaoId(@Param("idInstituicao") Integer idInstituicao);

	List<UsuarioPerfil> findByUsuarioIdUsuarioAndInstituicaoIdInstituicao(Long idUsuario, Integer idInstituicao);
}
