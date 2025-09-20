package com.datamonki.igris.usuario.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.datamonki.igris.usuario.dto.UsuarioCoordenadorDto;
import com.datamonki.igris.usuario.model.Usuario;

import jakarta.transaction.Transactional;

public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {

    Optional<Usuario> findByLogin(String login);

    @Query(value = "SELECT u.* FROM usuario u " +
            "JOIN usuario_perfil up ON u.id_usuario = up.id_usuario " +
            "JOIN perfil p ON up.id_perfil = p.id_perfil " +
            "JOIN instituicao i ON up.id_instituicao = i.id_instituicao " +
            "WHERE p.nome = :perfilNome AND i.id_instituicao = :idInstituicao", nativeQuery = true)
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
    boolean existsByLoginAndPerfilAndInstituicao(@Param("login") String login,
                                                 @Param("perfil") String perfil,
                                                 @Param("instituicao") String instituicao);
    
    
    @Query("""
    	    SELECT new com.datamonki.igris.usuario.dto.UsuarioCoordenadorDto(
    	        u.idUsuario,
    	        u.login,
    	        u.nome,
    	        cci.idCoordenacao,
    	        co.nome,
    	        i.idInstituicao,
    	        i.nome
    	    )
    	    FROM Usuario u
    	    JOIN CoordenadorCursoInstituicao cci ON u.idUsuario = cci.idUsuario
    	    JOIN Coordenacao co ON cci.idCoordenacao = co.idCoordenacao
    	    JOIN Instituicao i ON cci.idInstituicao = i.idInstituicao
    	    WHERE u.login = :login
    	      AND cci.idInstituicao = :idInstituicao
    	""")
    	UsuarioCoordenadorDto findCoordenadorByUsuarioAndInstituicao(@Param("login") String login,
    	                                                             @Param("idInstituicao") Integer idInstituicao);

    
    
}
