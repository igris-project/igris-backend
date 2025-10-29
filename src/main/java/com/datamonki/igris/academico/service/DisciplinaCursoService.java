package com.datamonki.igris.academico.service;

import java.util.List;

import com.datamonki.igris.academico.dto.DisciplinaCursoDto;
import com.datamonki.igris.academico.model.DisciplinaCurso;

public interface DisciplinaCursoService {

    /**
     * Cria a associação entre uma disciplina e um curso.
     * @param disciplinaCursoDto DTO com os IDs de curso e disciplina.
     * @return A entidade DisciplinaCurso salva.
     */
    DisciplinaCurso createDisciplinaCurso(DisciplinaCursoDto disciplinaCursoDto);

    /**
     * Lista todas as associações disciplina-curso.
     * @return Lista de entidades DisciplinaCurso.
     */
    List<DisciplinaCurso> getAllDisciplinaCursos();

    /**
     * Busca uma associação específica pelo seu ID.
     * @param idDisciplinaCurso ID da associação.
     * @return A entidade DisciplinaCurso.
     */
    DisciplinaCurso getDisciplinaCursoById(Integer idDisciplinaCurso);

    /**
     * Lista associações filtrando pelo ID da disciplina.
     * @param idDisciplina ID da disciplina.
     * @return Lista de entidades DisciplinaCurso.
     */
    List<DisciplinaCurso> getDisciplinaCursosByIdDisciplina(Integer idDisciplina);

    /**
     * Lista associações filtrando pelo ID do curso.
     * @param idCurso ID do curso.
     * @return Lista de entidades DisciplinaCurso.
     */
    List<DisciplinaCurso> getDisciplinaCursosByIdCurso(Integer idCurso);

    /**
     * Atualiza uma associação disciplina-curso existente.
     * @param idDisciplinaCurso ID da associação a ser atualizada.
     * @param disciplinaCursoDto DTO com os novos IDs.
     * @return A entidade DisciplinaCurso atualizada.
     */
    DisciplinaCurso updateDisciplinaCurso(Integer idDisciplinaCurso, DisciplinaCursoDto disciplinaCursoDto);

    /**
     * Deleta todas as associações disciplina-curso.
     * @return Lista das associações que foram deletadas.
     */
    List<DisciplinaCurso> deleteAllDisciplinaCursos();

    /**
     * Deleta uma associação pelo seu ID.
     * @param idDisciplinaCurso ID da associação.
     * @return A entidade DisciplinaCurso que foi deletada.
     */
    DisciplinaCurso deleteDisciplinaCursoById(Integer idDisciplinaCurso);

    /**
     * Deleta todas as associações de um curso específico.
     * @param idCurso ID do curso.
     * @return Lista das associações que foram deletadas.
     */
    List<DisciplinaCurso> deleteDisciplinaCursosByCursoId(Integer idCurso);

    /**
     * Deleta todas as associações de uma disciplina específica.
     * @param idDisciplina ID da disciplina.
     * @return Lista das associações que foram deletadas.
     */
    List<DisciplinaCurso> deleteDisciplinaCursosByDisciplinaId(Integer idDisciplina);
}