package com.datamonki.GradeMaker.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.datamonki.GradeMaker.model.Perfil;

@Repository
public interface PerfilRepository extends JpaRepository<Perfil, Integer>{
	Optional<Perfil> findByName(String name);
}
