package com.datamonki.igris.instituicao.service;

import java.util.List;

import com.datamonki.igris.instituicao.dto.CoordenacaoDto;
import com.datamonki.igris.instituicao.model.Coordenacao;

public interface CoordenacaoService {

    /**
     * Cria uma nova coordenação associada a uma instituição.
     * @param coordenacaoDto DTO com nome e status ativo.
     * @param idInstituicao ID da instituição à qual pertence.
     * @return A entidade Coordenacao criada.
     */
    Coordenacao createCoordenacao(CoordenacaoDto coordenacaoDto, Integer idInstituicao);

    /**
     * Lista todas as coordenações cadastradas.
     * @return Lista de entidades Coordenacao.
     */
    List<Coordenacao> getAllCoordenacoes();

    /**
     * Busca uma coordenação pelo seu ID.
     * @param idCoordenacao ID da coordenação.
     * @return A entidade Coordenacao.
     */
    Coordenacao getCoordenacaoById(Integer idCoordenacao);

    /**
     * Atualiza uma coordenação existente.
     * @param idCoordenacao ID da coordenação a ser atualizada.
     * @param coordenacaoDto DTO com novos dados.
     * @param idInstituicao ID da instituição (para validação, se aplicável).
     * @return A entidade Coordenacao atualizada.
     */
    Coordenacao updateCoordenacao(Integer idCoordenacao, CoordenacaoDto coordenacaoDto, Integer idInstituicao);

    /**
     * Deleta uma coordenação pelo ID.
     * @param idCoordenacao ID da coordenação.
     * @return A entidade Coordenacao deletada.
     */
    Coordenacao deleteCoordenacaoById(Integer idCoordenacao);

    /**
     * Deleta todas as coordenações (Apenas ADMIN).
     * @return Lista de coordenações deletadas.
     */
    List<Coordenacao> deleteAllCoordenacoes();

    /**
     * Busca a coordenação principal de um usuário em uma instituição específica.
     * @param idUsuario ID do usuário (Coordenador) - Tipo Long.
     * @param idInstituicao ID da instituição.
     * @return A entidade Coordenacao encontrada.
     */
    Coordenacao getCoordenacaoByIdUsuarioAndInstituicao(Long idUsuario, Integer idInstituicao); // CORRIGIDO: idUsuario é Long

}
