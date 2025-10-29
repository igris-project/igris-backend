package com.datamonki.igris.common.link.service;

import com.datamonki.igris.common.link.dto.InformacoesTokenDto;
import com.datamonki.igris.common.link.model.TipoLink;
import com.datamonki.igris.common.link.model.UrlLink;

public interface GeradorDeLinkService {

	/**
	 * Gera um link dinâmico completo (com Coordenacao e Instituicao).
	 * @param idUsuario ID do usuário (tipo Long, consistente com BIGSERIAL)
	 * @param idInstituicao ID da instituição
	 * @param idCoordenacao ID da coordenação
	 * @param tipoLink O Enum UrlLink que define o endpoint e o id_tipo_link
	 * @return A URL completa gerada.
	 */
	String gerarLinkDinamico(Long idUsuario, Integer idInstituicao, Integer idCoordenacao, UrlLink tipoLink);

	/**
	 * Gera um link dinâmico simples (apenas com usuário).
	 * @param idUsuario ID do usuário (tipo Long, consistente com BIGSERIAL)
	 * @param tipoLink O Enum UrlLink que define o endpoint e o id_tipo_link
	 * @return A URL completa gerada.
	 */
	String gerarLinkDinamico(Long idUsuario, UrlLink tipoLink);

	/**
	 * Valida um token JWT (assinatura e expiração) e verifica se ele existe no banco.
	 * @param token O token JWT.
	 * @return true se o token for válido e existir no DB.
	 */
	boolean validarLink(String token);

	/**
	 * Extrai as informações (claims) de um token JWT.
	 * @param token O token JWT.
	 * @return Um DTO com as informações extraídas.
	 * @throws RuntimeException Se o token for inválido ou expirado.
	 */
	InformacoesTokenDto extrairInformacoesDoToken(String token);

	/**
	 * Busca a entidade TipoLink pelo seu ID.
	 * @param idTipoLink O ID do tipo de link.
	 * @return A entidade TipoLink.
	 */
	TipoLink retornarTipoLinkPeloId(Integer idTipoLink);

}