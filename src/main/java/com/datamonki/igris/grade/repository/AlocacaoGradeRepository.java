package com.datamonki.igris.grade.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.datamonki.igris.grade.model.AlocacaoGrade;
import java.util.List;

@Repository
public interface AlocacaoGradeRepository extends JpaRepository<AlocacaoGrade, Long> { // Alterado para Long

    @Query("""
                SELECT DISTINCT a
                FROM AlocacaoGrade a
                JOIN FETCH a.matriz m
                JOIN FETCH m.turma t
                JOIN FETCH m.disciplina disc
                JOIN FETCH a.disponibilidade d
                JOIN FETCH d.diaSemana ds
                JOIN FETCH d.usuario u
                JOIN FETCH a.grade g
                JOIN FETCH d.instituicao i
                WHERE u.idUsuario = :idUsuario
                  AND d.ano = :ano
                  AND d.semestre = :semestre
                  AND i.idInstituicao = :idInstituicao
                  AND g.ativo = true
            """)
    List<AlocacaoGrade> findAlocacoesByUsuarioAnoSemestre(
            @Param("idUsuario") Long idUsuario,
            @Param("ano") Integer ano,
            @Param("semestre") Integer semestre,
            @Param("idInstituicao") Integer idInstituicao
    );

    @Query("""
                SELECT DISTINCT a
                FROM AlocacaoGrade a
                JOIN FETCH a.matriz m
                JOIN FETCH m.turma t
                JOIN FETCH m.disciplina disc
                JOIN FETCH a.disponibilidade d
                JOIN FETCH d.diaSemana ds
                JOIN FETCH d.usuario u
                JOIN FETCH a.grade g
                JOIN FETCH g.instituicao i
                WHERE u.idUsuario = :idUsuario
                  AND i.idInstituicao = :idInstituicao
                  AND g.ativo = true
            """)
    List<AlocacaoGrade> findAlocacoesAtivasByUsuarioEInstituicao(
            @Param("idUsuario") Long idUsuario,
            @Param("idInstituicao") Integer idInstituicao
    );
}