package com.datamonki.igris.common.link;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface LinkRepository extends JpaRepository<Link, Integer> {
	
	// Busca um link pelo URL exato
    Optional<Link> findByUrl(String url);

    Optional<Link> findByToken(String token);
}
