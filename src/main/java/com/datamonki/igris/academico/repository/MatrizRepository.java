package com.datamonki.igris.academico.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.datamonki.igris.academico.model.Matriz;

@Repository
public interface MatrizRepository extends JpaRepository<Matriz, Integer> {

    List<Matriz> findByTurmaIdTurma(Integer idTurma);

    List<Matriz> findByDisciplinaIdDisciplina(Integer idDisciplina);

    @Modifying
    @Transactional
    @Query(value = "DELETE FROM matriz WHERE id_turma = :id_turma", nativeQuery = true)
    void deleteByTurmaId(@Param("id_turma") Integer idTurma);

    @Modifying
    @Transactional
    @Query(value = "DELETE FROM matriz WHERE id_disciplina = :id_disciplina", nativeQuery = true)
    void deleteByDisciplinaId(@Param("id_disciplina") Integer idDisciplina);

    @Query(value = """
                  SELECT m.* FROM matriz m
                  JOIN turma t ON m.id_turma = t.id_turma
                  JOIN coordenador_curso_instituicao cci ON t.id_curso = cci.id_curso
                  WHERE cci.id_coordenacao IN :idsCoordenacao
                  AND t.ano = :ano AND t.semestre = :semestre AND t.id_instituicao = :idInstituicao
                """, nativeQuery = true)
    List<Matriz> findByCoordenacoesAnoSemestreInstituicao(@Param("idsCoordenacao") List<Integer> idsCoordenacao,
            @Param("ano") Integer ano, @Param("semestre") Integer semestre,
            @Param("idInstituicao") Integer idInstituicao);

    @Query("SELECT m FROM Matriz m " +
            "JOIN FETCH m.turma t " +
            "JOIN FETCH m.disciplina d")
    @Override
    @NonNull
    List<Matriz> findAll();
}