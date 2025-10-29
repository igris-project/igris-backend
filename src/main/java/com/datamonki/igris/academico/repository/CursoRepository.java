package com.datamonki.igris.academico.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.datamonki.igris.academico.model.Curso;

@Repository
public interface CursoRepository extends JpaRepository<Curso, Integer> {

    @Query("SELECT c FROM Curso c " + "JOIN CoordenadorCursoInstituicao cci ON cci.curso = c "
            + "WHERE cci.instituicao.id = :instituicaoId")
    List<Curso> findCursosByInstituicaoId(Integer instituicaoId);

    
    @Query("""
              SELECT c 
              FROM Curso c
              JOIN CoordenadorCursoInstituicao cci ON cci.curso.idCurso = c.idCurso
              WHERE cci.coordenacao.idCoordenacao = :idCoordenacao
              AND cci.instituicao.idInstituicao = :idInstituicao
            """)
        List<Curso> findCursosPeloIdCoordenacaoEInstituicao(Integer idCoordenacao, Integer idInstituicao);
}