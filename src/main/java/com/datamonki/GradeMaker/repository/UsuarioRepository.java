package com.datamonki.GradeMaker.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.datamonki.GradeMaker.model.Usuario;

public interface UsuarioRepository extends JpaRepository<Usuario, Integer>{
	 Optional<Usuario> findByEmail(String email);
	 
	 
	 @Query("SELECT u FROM Usuario u JOIN u.perfis up JOIN up.perfil p JOIN up.instituicao i " +
	           "WHERE p.nome = :perfilNome AND i.idInstituicao = :instituicaoId")
	    List<Usuario> findByPerfilNomeAndInstituicaoId(@Param("perfilNome") String perfilNome, 
	                                                   @Param("instituicaoId") Integer instituicaoId);
	 
	 Boolean existsByEmail(String email);

}
