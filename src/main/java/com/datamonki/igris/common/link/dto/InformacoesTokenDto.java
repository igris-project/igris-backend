package com.datamonki.igris.common.link.dto;

public record InformacoesTokenDto(String uuid, Long idUsuario, Integer idInstituicao, Integer idCoordenacao,
		String dataGeracao, Integer idTipoLink) {

	public InformacoesTokenDto(String uuid, Long idUsuario, String dataGeracao, Integer idTipoLink) {
		this(uuid, idUsuario, null, null, dataGeracao, idTipoLink);
	}

	public InformacoesTokenDto(String uuid, Long idUsuario, Integer idInstituicao, Integer idCoordenacao,
			String dataGeracao, Integer idTipoLink) {
		this.uuid = uuid;
		this.idUsuario = idUsuario;
		this.idInstituicao = idInstituicao;
		this.idCoordenacao = idCoordenacao;
		this.dataGeracao = dataGeracao;
		this.idTipoLink = idTipoLink;
	}
}