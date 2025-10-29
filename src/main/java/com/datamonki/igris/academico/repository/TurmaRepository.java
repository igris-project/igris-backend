package com.datamonki.igris.academico.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.datamonki.igris.academico.model.Turma;

@Repository
public interface TurmaRepository extends JpaRepository<Turma, Integer> {

    // buscar pelo curso
    List<Turma> findByCursoIdCurso(Integer idCurso);

    // deletar turma pelo idCurso
    @Modifying
    @Transactional
    @Query(value = "DELETE FROM turma WHERE id_curso = :id_curso", nativeQuery = true)
    void deleteByCursoId(@Param("id_curso") Integer idCurso);

    @Query(value = """
                SELECT t.* FROM turma t
                JOIN coordenador_curso_instituicao cci ON t.id_curso = cci.id_curso
                WHERE cci.id_coordenacao IN :idsCoordenacao
                AND t.ano = :ano AND t.semestre = :semestre AND t.id_instituicao = :idInstituicao
            """, nativeQuery = true)
    List<Turma> findByCoordenacoesAnoSemestreInstituicao(@Param("idsCoordenacao") List<Integer> idsCoordenacao,
            @Param("ano") Integer ano, @Param("semestre") Integer semestre,
            @Param("idInstituicao") Integer idInstituicao);

    @Query("SELECT t FROM Turma t " + "JOIN FETCH t.curso c " + "JOIN FETCH t.turno tu " + "JOIN FETCH t.instituicao i")
    @Override
    @NonNull
    List<Turma> findAll();

    @Query(value = "SELECT t FROM Turma t " + "JOIN FETCH t.curso c " + "JOIN FETCH t.turno tu "
            + "JOIN FETCH t.instituicao i WHERE t.turno.idTurno = :idTurno")
    List<Turma> findByIdTurno(@Param("idTurno") Integer idTurno);

    @Query(value = """
                SELECT DISTINCT t.*
                FROM turma t
                LEFT JOIN matriz m
                    ON m.id_turma = t.id_turma
                INNER JOIN coordenador_curso_instituicao cci
                    ON cci.id_curso = t.id_curso
                   AND cci.id_instituicao = t.id_instituicao
                WHERE cci.id_coordenacao = :idCoordenacao
            """, nativeQuery = true)
    List<Turma> findTurmasByCoordenacao(@Param("idCoordenacao") Integer idCoordenacao);

    @Query(value = """
            SELECT t.*
            FROM turma t
            INNER JOIN coordenador_curso_instituicao cci
               ON cci.id_curso = t.id_curso
               AND cci.id_instituicao = t.id_instituicao
            WHERE t.id_turma = :idTurma
            AND cci.id_coordenacao = :idCoordenacao
            """, nativeQuery = true)
    Optional<Turma> findTurmaByIdAndCoordenacao(@Param("idTurma") Integer idTurma,
            @Param("idCoordenacao") Integer idCoordenacao);

}