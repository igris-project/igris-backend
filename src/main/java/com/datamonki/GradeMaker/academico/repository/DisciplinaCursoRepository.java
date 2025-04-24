package com.datamonki.GradeMaker.academico.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.datamonki.GradeMaker.academico.model.DisciplinaCurso;

@Repository
public interface DisciplinaCursoRepository extends JpaRepository<DisciplinaCurso, Integer> {

    // Buscar disciplinaCurso pela disciplina
    List<DisciplinaCurso> findByDisciplinaId(Integer idDisciplina);

    // Buscar disciplinaCurso pelo cursoadi
    List<DisciplinaCurso> findByCursoId(Integer idCurso);

    // Deletar disciplinaCurso pelo cursoId
    void deleteByCursoId(Integer idCurso);

    // Deletar disciplinaCurso pelo disciplinaId
    void deleteByDisciplinaId(Integer idDisciplina);
}
