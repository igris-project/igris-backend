package com.datamonki.igris.academico.service;

import java.util.List;
import java.util.Optional;

import com.datamonki.igris.academico.dto.MatrizDto;
import com.datamonki.igris.academico.model.Matriz;

public interface MatrizService {

    /**
     * Cria uma nova associação matriz (turma-disciplina).
     * @param matrizDto DTO com IDs de turma e disciplina.
     * @param idCoordenacao ID da coordenação (se o usuário for Coordenador), para validação de acesso.
     * @return A entidade Matriz salva.
     */
    Matriz createMatriz(MatrizDto matrizDto, Optional<Integer> idCoordenacao);

    /**
     * Lista todas as matrizes.
     * @return Lista de entidades Matriz.
     */
    List<Matriz> getAllMatrizes();

    /**
     * Busca uma matriz pelo ID.
     * @param idMatriz ID da matriz.
     * @return A entidade Matriz.
     */
    Matriz getMatrizById(Integer idMatriz);

    /**
     * Lista matrizes filtrando pelo ID da turma.
     * @param idTurma ID da turma.
     * @return Lista de matrizes.
     */
    List<Matriz> getMatrizesByIdTurma(Integer idTurma);

    /**
     * Lista matrizes filtrando pelo ID da disciplina.
     * @param idDisciplina ID da disciplina.
     * @return Lista de matrizes.
     */
    List<Matriz> getMatrizesByIdDisciplina(Integer idDisciplina);

    /**
     * Atualiza uma matriz.
     * @param idMatriz ID da matriz a ser atualizada.
     * @param matrizDto DTO com os novos IDs.
     * @param idCoordenacao ID da coordenação (se Coordenador), para validar acesso à turma antiga e nova.
     * @return A entidade Matriz atualizada.
     */
    Matriz updateMatriz(Integer idMatriz, MatrizDto matrizDto, Optional<Integer> idCoordenacao);

    /**
     * Deleta uma matriz pelo ID.
     * @param idMatriz ID da matriz.
     * @param idCoordenacao ID da coordenação (se Coordenador), para validar acesso.
     * @return A entidade Matriz deletada.
     */
    Matriz deleteMatrizById(Integer idMatriz, Optional<Integer> idCoordenacao);

    /**
     * Deleta matrizes por ID da turma.
     * @param idTurma ID da turma.
     * @param idCoordenacao ID da coordenação (se Coordenador), para validar acesso.
     * @return Lista de matrizes deletadas.
     */
    List<Matriz> deleteMatrizesByIdTurma(Integer idTurma, Optional<Integer> idCoordenacao);

    /**
     * Deleta matrizes por ID da disciplina (Somente ADMIN).
     * @param idDisciplina ID da disciplina.
     * @return Lista de matrizes deletadas.
     */
    List<Matriz> deleteMatrizesByIdDisciplina(Integer idDisciplina);

        /**
        * Cria múltiplas matrizes de uma vez.
        * @param dtos Lista de DTOs com os dados das matrizes a serem criadas.
        * @param idCoordenacao ID da coordenação (se Coordenador), para validar acesso às turmas.
        * @return Lista de matrizes criadas.
        */
    List<Matriz> createAllMatrizes(List<MatrizDto> dtos, Optional<Integer> idCoordenacao);
}