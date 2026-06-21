package com.datamonki.igris.usuario.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository; // Adicionado @Repository

import com.datamonki.igris.usuario.model.Usuario;

import jakarta.transaction.Transactional;

/**
 * Repositório para operações CRUD na entidade Usuario.
 */
@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

	/**
	 * Busca um usuário pelo seu login único.
	 * @param login Login do usuário.
	 * @return Optional contendo o Usuario, se encontrado.
	 */
	Optional<Usuario> findByLogin(String login);

	/**
	 * Busca usuários que possuem um determinado perfil em uma instituição específica.
	 * @param perfilNome Nome do perfil.
	 * @param idInstituicao ID da Instituição.
	 * @return Lista de Usuario.
	 */
	@Query(value = "SELECT u.* FROM usuario u " + "JOIN usuario_perfil up ON u.id_usuario = up.id_usuario "
			+ "JOIN perfil p ON up.id_perfil = p.id_perfil "
			+ "JOIN instituicao i ON up.id_instituicao = i.id_instituicao "
			+ "WHERE p.nome = :perfilNome AND i.id_instituicao = :idInstituicao AND up.ativo = true", nativeQuery = true)
	List<Usuario> findByPerfilNomeAndInstituicaoId(@Param("perfilNome") String perfilNome,
			@Param("idInstituicao") Integer idInstituicao);

	/**
	 * Verifica se existe um usuário com o login especificado.
	 * @param login Login a ser verificado.
	 * @return true se o login já existe.
	 */
	boolean existsByLogin(String login);

	/**
	 * Atualiza a senha (hash) de um usuário identificado pelo login.
	 * @param login Login do usuário.
	 * @param senha Novo hash da senha.
	 */
	@Modifying
	@Transactional
	@Query("UPDATE Usuario u SET u.senha = :senha WHERE u.login = :login")
	void updateSenha(@Param("login") String login, @Param("senha") String senha);

	/**
	 * Verifica se um usuário possui um perfil ativo em uma instituição específica.
	 * @param login Login do usuário.
	 * @param perfil Nome do perfil.
	 * @param instituicao Nome da instituição.
	 * @return true se o usuário possui o perfil ativo na instituição.
	 */
	@Query("""
	    SELECT CASE WHEN COUNT(up) > 0 THEN true ELSE false END
	    FROM UsuarioPerfil up
	    WHERE up.usuario.login = :login
	    AND up.perfil.nome = :perfil
	    AND up.instituicao.nome = :instituicao
	    AND up.ativo = true
	""")
	boolean existsByLoginAndPerfilAndInstituicao(@Param("login") String login, @Param("perfil") String perfil,
			@Param("instituicao") String instituicao);

	/**
	 * Busca dados completos de um professor para uma instituição, incluindo
	 * suas disponibilidades mais recentes e disciplinas associadas.
	 * @param idUsuario ID do usuário (Professor) - Long.
	 * @param idInstituicao ID da Instituição.
	 * @return Lista de array de objetos com os dados brutos da query.
	 */
	@Query(value = """
	    SELECT
	        u.id_usuario,
	        u.nome,
	        u.apelido,
	        up.email_usuario,
	        d.id_disponibilidade,
	        d.ano,
	        d.semestre,
	        ds.id_dia_semana,
	        ds.descricao AS nome_dia,
	        t.id_turno,
	        t.descricao AS nome_turno,
	        dis.id_disciplina,
	        dis.nome AS nome_disciplina
	    FROM usuario u
	    JOIN usuario_perfil up ON up.id_usuario = u.id_usuario
	    JOIN perfil p ON p.id_perfil = up.id_perfil
	    LEFT JOIN disponibilidade d
	           ON d.id_usuario = u.id_usuario
	          AND d.id_instituicao = :idInstituicao
	          AND (d.ano, d.semestre) = ( /* Subquery para pegar apenas o período mais recente */
	                SELECT dd.ano, dd.semestre
	                FROM disponibilidade dd
	                WHERE dd.id_usuario = u.id_usuario
	                  AND dd.id_instituicao = :idInstituicao
	                ORDER BY dd.ano DESC, dd.semestre DESC
	                LIMIT 1
	          )
	    LEFT JOIN dia_semana ds ON ds.id_dia_semana = d.id_dia_semana
	    LEFT JOIN turno t ON t.id_turno = d.id_turno
	    LEFT JOIN usuario_disciplina ud ON ud.id_usuario = u.id_usuario /* Assume que usuario_disciplina guarda preferências */
	    LEFT JOIN disciplina dis ON dis.id_disciplina = ud.id_disciplina
	    WHERE u.id_usuario = :idUsuario
	      AND up.id_instituicao = :idInstituicao
	      AND p.nome = 'ACESSO_PROFESSOR'
	      AND up.ativo = true /* Busca apenas professor ativo na instituição */
	""", nativeQuery = true)
	List<Object[]> findUsuarioProfessorCompleto(@Param("idUsuario") Long idUsuario,
			@Param("idInstituicao") Integer idInstituicao);

	/**
	 * Busca um usuário ativo pelo email cadastrado em qualquer um dos seus perfis.
	 * @param email Email a ser buscado.
	 * @return Optional contendo o Usuario, se encontrado e ativo.
	 */
	@Query("""
	    SELECT DISTINCT u
	    FROM Usuario u
	    JOIN u.perfis up
	    WHERE LOWER(up.emailUsuario) = LOWER(:email)
	      AND up.ativo = TRUE
	""") // Busca apenas perfis ativos
	Optional<Usuario> findByEmailInUsuarioPerfil(@Param("email") String email);

	/**
	 * Busca professores ativos vinculados a uma coordenação específica em uma instituição.
	 * @param idInstituicao ID da Instituição.
	 * @param idCoordenacao ID da Coordenação.
	 * @return Lista de Usuario (Professores).
	 */
	@Query("""
			SELECT DISTINCT u
			FROM Usuario u
			JOIN u.perfis up
			JOIN up.perfil p
			JOIN CoordenacaoVinculo cv ON cv.usuario.idUsuario = u.idUsuario
			WHERE p.nome = 'ACESSO_PROFESSOR'
			AND up.ativo = true
			AND cv.prioridade = 1
			AND cv.coordenacao.idCoordenacao = :idCoordenacao
			AND cv.instituicao.idInstituicao = :idInstituicao
			""")
	List<Usuario> findProfessoresByCoordenacaoAndInstituicao(@Param("idInstituicao") Integer idInstituicao,
			@Param("idCoordenacao") Integer idCoordenacao);

	/**
	 * Busca professores ativos vinculados a uma lista de coordenações em uma instituição.
	 * @param idsCoordenacao Lista de IDs das Coordenações.
	 * @param idInstituicao ID da Instituição.
	 * @return Lista de Usuario (Professores).
	 */
	@Query("""
			SELECT DISTINCT u
			FROM Usuario u
			JOIN u.perfis up
			JOIN up.perfil p
			JOIN CoordenacaoVinculo cv ON cv.usuario.idUsuario = u.idUsuario
			WHERE p.nome = 'ACESSO_PROFESSOR'
			AND up.ativo = true
			AND cv.prioridade = 1
			AND cv.coordenacao.idCoordenacao IN :idsCoordenacao
			AND cv.instituicao.idInstituicao = :idInstituicao
			""")
	List<Usuario> findProfessoresByCoordenacoesAndInstituicao(@Param("idsCoordenacao") List<Integer> idsCoordenacao,
			@Param("idInstituicao") Integer idInstituicao);

}
