package com.datamonki.igris.common.link.model;

/**
 * Enum para centralizar os tipos de links dinâmicos,
 * seus IDs correspondentes na tabela 'tipo_link' e seus endpoints.
 * * Preencha este enum com os dados da sua tabela 'tipo_link'.
 */
public enum UrlLink {

    // (id_tipo_link no DB, "caminho/do/endpoint/")
    CADASTRO_PROFESSOR(1, "teacher-register/"),
    RECUPERAR_SENHA(2, "reset-password/");
    // Adicione outros tipos de link aqui (ex: VALIDAR_EMAIL(3, "/validar-email/"))

    private final int idTipoLink;
    private final String endPoint;

    UrlLink(int idTipoLink, String endPoint) {
        this.idTipoLink = idTipoLink;

        String FRONTEND_URL = System.getenv("FRONTEND_URL"); // Pega a variável de ambiente exemplo: http://localhost:3000
        if (FRONTEND_URL != null && !FRONTEND_URL.isEmpty()) {
            if (!FRONTEND_URL.endsWith("/")) {
                FRONTEND_URL += "/";
            }
            this.endPoint = FRONTEND_URL + endPoint;
        } else {
            this.endPoint = "http://127.0.0.1:3000/" + endPoint;
        }

    }

    public int getIdTipoLink() {
        return idTipoLink;
    }

    public String getEndPoint() {
        return endPoint;
    }
}