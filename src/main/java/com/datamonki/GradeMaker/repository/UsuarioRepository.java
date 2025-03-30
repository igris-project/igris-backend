package com.datamonki.GradeMaker.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.datamonki.GradeMaker.model.Usuario;

public interface UsuarioRepository extends JpaRepository<Usuario, Integer>{
	 Optional<Usuario> findByUsername(String username);
	
}
