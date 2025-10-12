package com.datamonki.igris.common.link;


public record InformacoesTokenDto(
        String uuid,
        Integer idUsuario,
        Integer idInstituicao,
        Integer idCoordenacao,
        String dataGeracao
) {
	
	
	
    public InformacoesTokenDto(String uuid, Integer idUsuario, Integer idInstituicao, String dataGeracao) {
        this(uuid, idUsuario, idInstituicao, null, dataGeracao);
    }

    public InformacoesTokenDto(String uuid, Integer idUsuario, Integer idInstituicao, Integer idCoordenacao, String dataGeracao) {
        this.uuid = uuid;
        this.idUsuario = idUsuario;
        this.idInstituicao = idInstituicao;
        this.idCoordenacao = idCoordenacao;
        this.dataGeracao = dataGeracao;
    }
}
