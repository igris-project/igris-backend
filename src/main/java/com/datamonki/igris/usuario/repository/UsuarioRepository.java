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

<<<<<<< HEAD
    @Query(value = "SELECT u.* FROM usuario u " +
            "JOIN usuario_perfil up ON u.id_usuario = up.id_usuario " +
            "JOIN perfil p ON up.id_perfil = p.id_perfil " +
            "JOIN instituicao i ON up.id_instituicao = i.id_instituicao " +
            "WHERE p.nome = :perfilNome AND i.id_instituicao = :idInstituicao", nativeQuery = true)
    List<Usuario> findByPerfilNomeAndInstituicaoId(@Param("perfilNome") String perfilNome,
                                            @Param("idInstituicao") Integer idInstituicao);
=======
	@Query(value = "SELECT u.* FROM usuario u " + "JOIN usuario_perfil up ON u.id_usuario = up.id_usuario "
			+ "JOIN perfil p ON up.id_perfil = p.id_perfil "
			+ "JOIN instituicao i ON up.id_instituicao = i.id_instituicao "
			+ "WHERE p.nome = :perfilNome AND i.id_instituicao = :instituicaoId", nativeQuery = true)
	List<Usuario> findByPerfilNomeAndInstituicaoId(@Param("perfilNome") String perfilNome,
			@Param("instituicaoId") Integer instituicaoId);
>>>>>>> 393d4e6 (Alteracoes para incluir consulta por coordenacao no controller de  disponibilidade e no professor)

	@Query(value = """
			SELECT DISTINCT u.*
			FROM usuario u
			JOIN usuario_perfil up   ON up.id_usuario = u.id_usuario
			JOIN perfil p            ON p.id_perfil = up.id_perfil
			JOIN instituicao i       ON i.id_instituicao = up.id_instituicao
			JOIN coordenacao_vinculo cv
			                          ON cv.id_usuario = u.id_usuario
			                         AND cv.id_instituicao = i.id_instituicao
			WHERE p.nome = :perfilNome
			  AND i.id_instituicao = :instituicaoId
			  AND cv.id_coordenacao = :coordenacaoId
			""", nativeQuery = true)
	List<Usuario> findByPerfilInstituicaoAndCoordenacaoId(@Param("perfilNome") String perfilNome,
			@Param("instituicaoId") Integer instituicaoId, @Param("coordenacaoId") Integer coordenacaoId);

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
}
