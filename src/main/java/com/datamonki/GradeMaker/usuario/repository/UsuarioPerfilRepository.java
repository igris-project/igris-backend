package com.datamonki.GradeMaker.usuario.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.datamonki.GradeMaker.usuario.model.Usuario;
import com.datamonki.GradeMaker.usuario.model.UsuarioPerfil;

@Repository
public interface UsuarioPerfilRepository extends JpaRepository<UsuarioPerfil, Integer>{
	
	@Query("SELECT up.usuario FROM UsuarioPerfil up WHERE up.perfil.nome = :perfilNome")
	List<Usuario> findUsuarioByPerfilNome (String perfilNome);
	
	
	 List<UsuarioPerfil> findByUsuarioEmail(String email);
	 
	 Optional<UsuarioPerfil> findByUsuarioEmailAndPerfilNomeAndInstituicaoId(String email, String perfilNome, Integer instituicaoId);

}
