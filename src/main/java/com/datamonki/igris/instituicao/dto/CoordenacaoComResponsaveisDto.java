package com.datamonki.igris.instituicao.dto;

import java.util.List;
import com.datamonki.igris.usuario.dto.UsuarioOverViewDto;
import com.datamonki.igris.instituicao.model.Coordenacao;

public record CoordenacaoComResponsaveisDto(
    Integer idCoordenacao,
    String nome,
    Boolean ativo,
    List<UsuarioOverViewDto> responsaveis
) {
    public CoordenacaoComResponsaveisDto(Coordenacao coordenacao, List<UsuarioOverViewDto> responsaveis) {
        this(coordenacao.getIdCoordenacao(), coordenacao.getNome(), coordenacao.getAtivo(), responsaveis);
    }
}
