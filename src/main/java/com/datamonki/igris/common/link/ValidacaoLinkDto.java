package com.datamonki.igris.common.link;


public record ValidacaoLinkDto(Integer idTipoLink, Boolean resultado) {
    public ValidacaoLinkDto(Boolean resultado) {
        this(null, resultado);
    }
}
