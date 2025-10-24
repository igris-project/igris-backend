package com.datamonki.igris.usuario.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.datamonki.igris.usuario.model.Usuario;

import jakarta.transaction.Transactional;

public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {

	Optional<Usuario> findByLogin(String login);

	@Query(value = "SELECT u.* FROM usuario u " + "JOIN usuario_perfil up ON u.id_usuario = up.id_usuario "
			+ "JOIN perfil p ON up.id_perfil = p.id_perfil "
			+ "JOIN instituicao i ON up.id_instituicao = i.id_instituicao "
			+ "WHERE p.nome = :perfilNome AND i.id_instituicao = :idInstituicao", nativeQuery = true)
	List<Usuario> findByPerfilNomeAndInstituicaoId(@Param("perfilNome") String perfilNome,
			@Param("idInstituicao") Integer idInstituicao);

	Boolean existsByLogin(String login);

	@Modifying
	@Transactional
	@Query("UPDATE Usuario u SET u.senha = :senha WHERE u.login = :login")
	void updateSenha(@Param("login") String login, @Param("senha") String senha);

	@Query("""
			    SELECT CASE WHEN COUNT(up) > 0 THEN true ELSE false END
			    FROM UsuarioPerfil up
			    WHERE up.usuario.login = :login
			    AND up.perfil.nome = :perfil
			    AND up.instituicao.nome = :instituicao
			""")
	boolean existsByLoginAndPerfilAndInstituicao(@Param("login") String login, @Param("perfil") String perfil,
			@Param("instituicao") String instituicao);

	@Query(value = """
			    SELECT
			        u.id_usuario,
			        u.nome,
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
			          AND (d.ano, d.semestre) = (
			                SELECT dd.ano, dd.semestre
			                FROM disponibilidade dd
			                WHERE dd.id_usuario = u.id_usuario
			                  AND dd.id_instituicao = :idInstituicao
			                ORDER BY dd.ano DESC, dd.semestre DESC
			                LIMIT 1
			          )
			    LEFT JOIN dia_semana ds ON ds.id_dia_semana = d.id_dia_semana
			    LEFT JOIN turno t ON t.id_turno = d.id_turno
			    LEFT JOIN usuario_disciplina ud ON ud.id_usuario = u.id_usuario
			    LEFT JOIN disciplina dis ON dis.id_disciplina = ud.id_disciplina
			    WHERE u.id_usuario = :idUsuario
			      AND up.id_instituicao = :idInstituicao
			      AND p.nome = 'ACESSO_PROFESSOR'
			""", nativeQuery = true)
	List<Object[]> findUsuarioProfessorCompleto(@Param("idUsuario") Integer idUsuario,
			@Param("idInstituicao") Integer idInstituicao);

	@Query("""
			    SELECT DISTINCT u
			    FROM Usuario u
			    JOIN u.perfis up
			    WHERE LOWER(up.emailUsuario) = LOWER(:email)
			      AND (up.ativo = TRUE OR up.ativo IS NULL)
			""")
	Optional<Usuario> findByEmailInUsuarioPerfil(@Param("email") String email);

	@Query("""
			SELECT DISTINCT u
			FROM Usuario u
			JOIN u.perfis up
			JOIN up.perfil p
			JOIN CoordenacaoVinculo cv ON cv.usuario.idUsuario = u.idUsuario
			JOIN cv.coordenacao c
			JOIN cv.instituicao i
			WHERE p.nome = 'ACESSO_PROFESSOR'
			AND up.ativo = true
			AND c.idCoordenacao = :idCoordenacao
			AND i.idInstituicao = :idInstituicao
			""")
	List<Usuario> findProfessoresByCoordenacaoAndInstituicao(@Param("idInstituicao") Integer idInstituicao,
			@Param("idCoordenacao") Integer idCoordenacao);

	@Query("""
			SELECT DISTINCT u
			FROM Usuario u
			JOIN u.perfis up
			JOIN up.perfil p
			JOIN CoordenacaoVinculo cv ON cv.usuario.idUsuario = u.idUsuario
			JOIN cv.coordenacao c
			JOIN cv.instituicao i
			WHERE p.nome = 'ACESSO_PROFESSOR'
			AND up.ativo = true
			AND c.idCoordenacao IN :idsCoordenacao
			AND i.idInstituicao = :idInstituicao
			""")
	List<Usuario> findProfessoresByCoordenacoesAndInstituicao(@Param("idsCoordenacao") List<Integer> idsCoordenacao,
			@Param("idInstituicao") Integer idInstituicao);

}
