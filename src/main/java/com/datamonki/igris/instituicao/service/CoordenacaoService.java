package com.datamonki.igris.instituicao.service;

import java.util.List;

import com.datamonki.igris.instituicao.dto.CoordenacaoDto;
import com.datamonki.igris.instituicao.dto.CoordenacaoComResponsaveisDto;
import com.datamonki.igris.instituicao.model.Coordenacao;

public interface CoordenacaoService {

    /**
     * Cria uma nova coordenação no catálogo global (apenas Master).
     * @param coordenacaoDto DTO com nome e status ativo.
     * @return A entidade Coordenacao criada.
     */
    Coordenacao createCoordenacao(CoordenacaoDto coordenacaoDto);

    /**
     * Lista todas as coordenações cadastradas.
     * @return Lista de entidades Coordenacao.
     */
    List<Coordenacao> getAllCoordenacoes();

    /**
     * Lista todas as coordenações com seus respectivos responsáveis.
     * @param idInstituicao ID da instituição.
     * @return Lista de CoordenacaoComResponsaveisDto.
     */
    List<CoordenacaoComResponsaveisDto> getAllCoordenacoesComResponsaveis(Integer idInstituicao);

    /**
     * Busca uma coordenação pelo seu ID.
     * @param idCoordenacao ID da coordenação.
     * @return A entidade Coordenacao.
     */
    Coordenacao getCoordenacaoById(Integer idCoordenacao);

    /**
     * Atualiza uma coordenação existente no catálogo global (apenas Master).
     * @param idCoordenacao ID da coordenação a ser atualizada.
     * @param coordenacaoDto DTO com novos dados.
     * @return A entidade Coordenacao atualizada.
     */
    Coordenacao updateCoordenacao(Integer idCoordenacao, CoordenacaoDto coordenacaoDto);

    /**
     * Vincula uma coordenação existente a uma instituição.
     * Insere um registro genérico na tabela coordenacao_vinculo sem professor atribuído.
     */
    void vincularCoordenacaoAInstituicao(Integer idCoordenacao, Integer idInstituicao);

    /**
     * Deleta uma coordenação pelo ID.
     * @param idCoordenacao ID da coordenação.
     * @return A entidade Coordenacao deletada.
     */
    Coordenacao deleteCoordenacaoById(Integer idCoordenacao);

    /**
     * Busca a coordenação principal de um usuário em uma instituição específica.
     * @param idUsuario ID do usuário (Coordenador) - Tipo Long.
     * @param idInstituicao ID da instituição.
     * @return A entidade Coordenacao encontrada.
     */
    Coordenacao getCoordenacaoByIdUsuarioAndInstituicao(Long idUsuario, Integer idInstituicao); // CORRIGIDO: idUsuario é Long

}
