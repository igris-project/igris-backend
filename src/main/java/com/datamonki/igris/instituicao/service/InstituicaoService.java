package com.datamonki.igris.instituicao.service;

import java.util.List;

import com.datamonki.igris.instituicao.dto.InstituicaoDto;
import com.datamonki.igris.instituicao.model.Instituicao;

/**
 * Interface Service para operações relacionadas à entidade Instituicao.
 */
public interface InstituicaoService {

    /**
     * Cria uma nova instituição.
     * @param instituicaoDto DTO com os dados da instituição.
     * @return A entidade Instituicao salva.
     */
    Instituicao createInstituicao(InstituicaoDto instituicaoDto);

    /**
     * Obtém todas as instituições cadastradas.
     * @return Lista de entidades Instituicao.
     */
    List<Instituicao> getAllInstituicoes();

    /**
     * Obtém uma instituição específica pelo seu ID.
     * @param idInstituicao O ID da instituição.
     * @return A entidade Instituicao encontrada.
     * @throws IdNotFoundException Se a instituição não for encontrada.
     */
    Instituicao getInstituicaoById(Integer idInstituicao);

    // Método getInstituicaoByNome(String nome) REMOVIDO

    /**
     * Atualiza uma instituição existente.
     * @param idInstituicao O ID da instituição a ser atualizada.
     * @param instituicaoDto DTO com os novos dados (nome, ativo).
     * @return A entidade Instituicao atualizada.
     * @throws IdNotFoundException Se a instituição não for encontrada.
     */
    Instituicao updateInstituicao(Integer idInstituicao, InstituicaoDto instituicaoDto);

    /**
     * Deleta uma instituição pelo seu ID.
     * @param idInstituicao O ID da instituição a ser deletada.
     * @return A entidade Instituicao que foi deletada.
     * @throws IdNotFoundException Se a instituição não for encontrada.
     */
    Instituicao deleteInstituicaoById(Integer idInstituicao);

    /**
     * Deleta todas as instituições do sistema.
     * @return Lista das entidades Instituicao que foram deletadas.
     */
    List<Instituicao> deleteAllInstituicoes();
}

