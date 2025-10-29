package com.datamonki.igris.academico.service;

import java.util.List;

import com.datamonki.igris.academico.dto.TurmaDto;
import com.datamonki.igris.academico.model.Turma;

public interface TurmaService {

    /**
     * Cria uma nova turma (lógica genérica).
     * @param turmaDto DTO com dados da turma.
     * @return A entidade Turma salva.
     */
    Turma createTurma(TurmaDto turmaDto);

    /**
     * Cria uma nova turma associada a uma instituição específica.
     * @param turmaDto DTO com dados da turma.
     * @param idInstituicao ID da instituição do usuário (Coordenador).
     * @return A entidade Turma salva.
     */
    Turma createTurmaComIdInstituicao(TurmaDto turmaDto, Integer idInstituicao);

    /**
     * Lista todas as turmas.
     * @return Lista de entidades Turma.
     */
    List<Turma> getAllTurmas();

    /**
     * Busca uma turma pelo ID.
     * @param idTurma ID da turma.
     * @return A entidade Turma.
     */
    Turma getTurmaById(Integer idTurma);

    /**
     * Atualiza uma turma.
     * @param idTurma ID da turma a ser atualizada.
     * @param turmaDto DTO com novos dados.
     * @return A entidade Turma atualizada.
     */
    Turma updateTurma(Integer idTurma, TurmaDto turmaDto);

    /**
     * Deleta uma turma pelo ID (Lógica de ADMIN).
     * @param idTurma ID da turma.
     * @return A entidade Turma deletada.
     */
    Turma deleteTurmaById(Integer idTurma);

    /**
     * Deleta uma turma pelo ID, verificando se pertence à coordenação (Lógica de COORDENADOR).
     * @param idTurma ID da turma.
     * @param idCoordenacao ID da coordenação do usuário logado.
     * @return A entidade Turma deletada.
     */
    Turma deleteTurmaByIdMinhaCoordenacao(Integer idTurma, Integer idCoordenacao);
    
    /**
     * Deleta todas as turmas (Lógica de ADMIN).
     * @return Lista de turmas deletadas.
     */
    List<Turma> deleteAllTurmas();

    /**
     * Lista turmas filtrando pelo ID do curso.
     * @param idCurso ID do curso.
     * @return Lista de turmas.
     */
    List<Turma> getTurmasByIdCurso(Integer idCurso);

    /**
     * Deleta todas as turmas de um curso específico.
     * @param idCurso ID do curso.
     * @return Lista de turmas deletadas.
     */
    List<Turma> deleteTurmasByIdCurso(Integer idCurso);

    /**
     * Lista turmas filtrando pelo ID do turno.
     * @param idTurno ID do turno.
     * @return Lista de turmas.
     */
    List<Turma> getTurmasByIdTurno(Integer idTurno);

    /**
     * Lista turmas associadas a uma coordenação (via cursos).
     * @param idCoordenacao ID da coordenação.
     * @return Lista de turmas.
     */
    List<Turma> getTurmasByIdCoordenacao(Integer idCoordenacao);
}