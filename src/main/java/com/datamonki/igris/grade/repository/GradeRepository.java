package com.datamonki.igris.grade.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.datamonki.igris.grade.model.Grade;

import jakarta.transaction.Transactional;

@Repository
public interface GradeRepository extends JpaRepository<Grade, String>{
	
	@Transactional
	@Modifying
	@Query("""
	    UPDATE Grade g
	    SET g.ativo = false
	    WHERE g.ano = :ano
	      AND g.semestre = :semestre
	      AND g.instituicao.idInstituicao = :idInstituicao
	      AND g.coordenacao.idCoordenacao = :idCoordenacao
	      AND g.ativo = true
	""")
	int desativarGradesAtivas(Integer ano, Integer semestre, Integer idInstituicao, Integer idCoordenacao);

	
}
