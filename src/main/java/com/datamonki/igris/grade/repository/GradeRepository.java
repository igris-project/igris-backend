package com.datamonki.igris.grade.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.datamonki.igris.grade.model.Grade;

import jakarta.transaction.Transactional;

import java.util.Optional;

@Repository
public interface GradeRepository extends JpaRepository<Grade, String> {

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


    @Query("""
                SELECT DISTINCT g
                FROM Grade g
                LEFT JOIN FETCH g.alocacoes
                WHERE g.semestre = :semestre
                  AND g.ano = :ano
                  AND g.coordenacao.idCoordenacao = :idCoordenacao
                  AND g.instituicao.idInstituicao = :idInstituicao
                  AND g.ativo = true
            """)
    Grade buscarGradeAtivaComAlocacoes(
            @Param("ano") Integer ano,
            @Param("semestre") Integer semestre,
            @Param("idInstituicao") Integer idInstituicao,
            @Param("idCoordenacao") Integer idCoordenacao
    );


    @Query("""
            SELECT COUNT(g) > 0
            FROM Grade g
            WHERE g.semestre = :semestre
              AND g.ano = :ano
              AND g.coordenacao.idCoordenacao = :idCoordenacao
              AND g.instituicao.idInstituicao = :idInstituicao
              AND g.ativo = true
            """)
    boolean existeGradeAtiva(
            @Param("ano") Integer ano,
            @Param("semestre") Integer semestre,
            @Param("idInstituicao") Integer idInstituicao,
            @Param("idCoordenacao") Integer idCoordenacao
    );


    @Query("""
                SELECT COUNT(g) > 0
                FROM Grade g
                JOIN g.alocacoes a
                JOIN a.disponibilidade d
                WHERE g.ano = :ano
                  AND g.semestre = :semestre
                  AND g.instituicao.idInstituicao = :idInstituicao
                  AND d.usuario.idUsuario = :idUsuario
                  AND g.ativo = true
            """)
    boolean existeGradeComDisponibilidadeUsuario(
            @Param("ano") Integer ano,
            @Param("semestre") Integer semestre,
            @Param("idInstituicao") Integer idInstituicao,
            @Param("idUsuario") Long idUsuario
    );
    
    
    @Query("""
    	    SELECT DISTINCT g
    	    FROM Grade g
    	    JOIN FETCH g.alocacoes a
    	    JOIN FETCH a.disponibilidade d
    	    JOIN FETCH d.usuario u
    	    WHERE g.ano = :ano
    	      AND g.semestre = :semestre
    	      AND g.instituicao.idInstituicao = :idInstituicao
    	      AND g.coordenacao.idCoordenacao = :idCoordenacao
    	      AND g.ativo = true
    	      AND u.idUsuario = :idUsuario
    	""")
    	Grade buscarGradeAtivaComAlocacoesDoUsuario(
    	    @Param("ano") Integer ano,
    	    @Param("semestre") Integer semestre,
    	    @Param("idInstituicao") Integer idInstituicao,
    	    @Param("idCoordenacao") Integer idCoordenacao,
    	    @Param("idUsuario") Long idUsuario
    	);
    

}
