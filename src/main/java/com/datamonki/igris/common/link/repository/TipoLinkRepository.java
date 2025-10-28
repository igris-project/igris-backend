package com.datamonki.igris.common.link.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.datamonki.igris.common.link.model.TipoLink;

@Repository
public interface TipoLinkRepository extends JpaRepository<TipoLink, Integer>{

}