package com.datamonki.igris.common.link.dto;

public record ValidacaoLinkDto(Integer idTipoLink, Boolean resultado) {
    public ValidacaoLinkDto(Boolean resultado) {
        this(null, resultado);
    }
}