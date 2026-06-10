package com.datamonki.igris.instituicao.service;

import java.util.List;

import com.datamonki.igris.instituicao.dto.CoordenadorCursoInstituicaoDto;
import com.datamonki.igris.instituicao.model.CoordenadorCursoInstituicao;

public interface CoordenadorCursoInstituicaoService {

    /**
     * Cria um novo vínculo Coordenador-Curso-Instituicao.
     * @param dto DTO com os IDs e status.
     * @return A entidade CoordenadorCursoInstituicao criada.
     */
    CoordenadorCursoInstituicao createVinculo(CoordenadorCursoInstituicaoDto dto);

    /**
     * Cria múltiplos vínculos Coordenador-Curso-Instituicao.
     * @param dtos Lista de DTOs.
     * @return Lista das entidades criadas.
     */
    List<CoordenadorCursoInstituicao> createAllVinculos(List<CoordenadorCursoInstituicaoDto> dtos);

    /**
     * Lista todos os vínculos existentes.
     * @return Lista de entidades CoordenadorCursoInstituicao.
     */
    List<CoordenadorCursoInstituicao> getAllVinculos();

    /**
     * Lista vínculos filtrando por ID da instituição.
     * @param idInstituicao ID da instituição.
     * @return Lista de entidades CoordenadorCursoInstituicao.
     */
    List<CoordenadorCursoInstituicao> getVinculosByInstituicaoId(Integer idInstituicao);

    /**
     * Lista vínculos de um usuário em uma instituição.
     * @param idUsuario ID do usuário.
     * @param idInstituicao ID da instituição.
     * @return Lista de entidades CoordenadorCursoInstituicao.
     */
    List<CoordenadorCursoInstituicao> getVinculosByUsuarioIdAndInstituicaoId(Long idUsuario, Integer idInstituicao);

    /**
     * Deleta um vínculo pelo seu ID.
     * @param id ID do vínculo.
     * @return A entidade CoordenadorCursoInstituicao que foi deletada.
     */
    CoordenadorCursoInstituicao deleteVinculoById(Integer id);
}
