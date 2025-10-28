package com.datamonki.igris.common.link.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.datamonki.igris.common.link.model.Link;

@Repository
public interface LinkRepository extends JpaRepository<Link, Integer> {
	
	/**
	 * Busca um link pelo URL exato.
	 */
	Optional<Link> findByUrl(String url);

	/**
	 * Busca um link pelo seu token JWT.
	 */
	Optional<Link> findByToken(String token);
}