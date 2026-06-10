package com.datamonki.igris.instituicao.service;

import java.util.List;
import com.datamonki.igris.instituicao.model.CoordenacaoVinculo;
import com.datamonki.igris.instituicao.dto.CoordenacaoVinculoDto;

public interface CoordenacaoVinculoService {
    CoordenacaoVinculo createVinculo(CoordenacaoVinculoDto dto);
    CoordenacaoVinculo deleteVinculo(Integer idVinculo);
    List<CoordenacaoVinculo> getVinculosByUsuario(Long idUsuario);
    List<CoordenacaoVinculo> getVinculosByCoordenacao(Integer idCoordenacao);
    List<CoordenacaoVinculo> getVinculosByInstituicao(Integer idInstituicao);
}
