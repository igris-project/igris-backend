package com.datamonki.igris.common.dynamicsetting.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.datamonki.igris.common.dynamicsetting.model.ConfigSistema;


public interface ConfigSistemaRepository extends JpaRepository<ConfigSistema, Long>{
    
	Optional<ConfigSistema> findByCampo(String campo);
    
    List<ConfigSistema> findByCampoStartingWith(String prefixo);
    
    @Query("SELECT c FROM ConfigSistema c WHERE c.campo LIKE CONCAT(:prefixo, '.%') ESCAPE '\\'")
    List<ConfigSistema> findByPrefixoExato(@Param("prefixo") String prefixo);
    
}
