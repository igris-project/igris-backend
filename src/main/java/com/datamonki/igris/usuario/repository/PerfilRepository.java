package com.datamonki.igris.usuario.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.datamonki.igris.usuario.model.Perfil;

/**
 * Repositório para operações CRUD na entidade Perfil.
 */
@Repository
public interface PerfilRepository extends JpaRepository<Perfil, Integer>{

	/**
	 * Busca um perfil pelo seu nome único.
	 * @param name Nome do perfil (ex: "ACESSO_ADMIN").
	 * @return Optional contendo o Perfil, se encontrado.
	 */
	Optional<Perfil> findByNome(String name);
}
