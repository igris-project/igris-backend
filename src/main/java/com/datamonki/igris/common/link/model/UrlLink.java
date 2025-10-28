package com.datamonki.igris.common.link.model;

/**
 * Enum para centralizar os tipos de links dinâmicos, 
 * seus IDs correspondentes na tabela 'tipo_link' e seus endpoints.
 * * Preencha este enum com os dados da sua tabela 'tipo_link'.
 */
public enum UrlLink {

    // (id_tipo_link no DB, "caminho/do/endpoint/")
    CADASTRO_PROFESSOR(1, "http://localhost:3000/cadastro/professor/"),
    RECUPERAR_SENHA(2, "http://localhost:3000/reset-password/");
    // Adicione outros tipos de link aqui (ex: VALIDAR_EMAIL(3, "/validar-email/"))

    private final int idTipoLink;
    private final String endPoint;

    UrlLink(int idTipoLink, String endPoint) {
        this.idTipoLink = idTipoLink;
        this.endPoint = endPoint;
    }

    public int getIdTipoLink() {
        return idTipoLink;
    }

    public String getEndPoint() {
        return endPoint;
    }
}