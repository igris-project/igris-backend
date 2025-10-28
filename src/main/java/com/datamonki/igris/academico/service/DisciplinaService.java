package com.datamonki.igris.academico.service;

import java.util.List;

import com.datamonki.igris.academico.dto.DisciplinaDto;
import com.datamonki.igris.academico.model.Disciplina;

public interface DisciplinaService {

    /**
     * Cria uma nova disciplina.
     * @param disciplinaDto DTO com os dados da disciplina.
     * @return A entidade Disciplina salva.
     */
    Disciplina createDisciplina(DisciplinaDto disciplinaDto);

    /**
     * Lista todas as disciplinas cadastradas no sistema.
     * @return Lista de entidades Disciplina.
     */
    List<Disciplina> getAllDisciplinas();

    /**
     * Busca uma disciplina específica pelo seu ID.
     * @param idDisciplina O ID da disciplina.
     * @return A entidade Disciplina encontrada.
     * @throws IdNotFoundException Se a disciplina não for encontrada.
     */
    Disciplina getDisciplinaById(Integer idDisciplina);

    /**
     * Atualiza uma disciplina existente.
     * @param idDisciplina O ID da disciplina a ser atualizada.
     * @param disciplinaDto DTO com os novos dados.
     * @return A entidade Disciplina atualizada.
     */
    Disciplina updateDisciplina(Integer idDisciplina, DisciplinaDto disciplinaDto);

    /**
     * Deleta uma disciplina pelo seu ID.
     * @param idDisciplina O ID da disciplina a ser deletada.
     * @return A entidade Disciplina que foi deletada.
     */
    Disciplina deleteDisciplinaById(Integer idDisciplina);

    /**
     * Deleta todas as disciplinas do sistema.
     * @return Uma lista das entidades Disciplina que foram deletadas.
     */
    List<Disciplina> deleteAllDisciplinas();
}