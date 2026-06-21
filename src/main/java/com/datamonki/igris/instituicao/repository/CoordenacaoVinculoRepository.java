package com.datamonki.igris.instituicao.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.datamonki.igris.instituicao.model.CoordenacaoVinculo;

@Repository
public interface CoordenacaoVinculoRepository extends JpaRepository<CoordenacaoVinculo, Integer> {

    /**
     * Busca todos os vínculos de coordenação para um determinado usuário.
     * @param idUsuario O ID do usuário (coordenador) - Tipo Long.
     * @return Uma lista de entidades CoordenacaoVinculo associadas ao usuário.
     */
    @Query("SELECT cv FROM CoordenacaoVinculo cv LEFT JOIN FETCH cv.usuario LEFT JOIN FETCH cv.coordenacao LEFT JOIN FETCH cv.instituicao WHERE cv.usuario.idUsuario = :idUsuario")
    List<CoordenacaoVinculo> findByIdUsuario(@Param("idUsuario") Long idUsuario);

    /**
     * Busca todos os vínculos de coordenação para uma determinada coordenação.
     * @param idCoordenacao O ID da coordenação.
     * @return Uma lista de entidades CoordenacaoVinculo associadas à coordenação.
     */
    @Query("SELECT cv FROM CoordenacaoVinculo cv LEFT JOIN FETCH cv.usuario LEFT JOIN FETCH cv.coordenacao LEFT JOIN FETCH cv.instituicao WHERE cv.coordenacao.idCoordenacao = :idCoordenacao")
    List<CoordenacaoVinculo> findByIdCoordenacao(@Param("idCoordenacao") Integer idCoordenacao);

    /**
     * Busca todos os vínculos de coordenação para uma determinada instituição.
     * @param idInstituicao O ID da instituição.
     * @return Uma lista de entidades CoordenacaoVinculo.
     */
    @Query("SELECT cv FROM CoordenacaoVinculo cv LEFT JOIN FETCH cv.usuario LEFT JOIN FETCH cv.coordenacao LEFT JOIN FETCH cv.instituicao WHERE cv.instituicao.idInstituicao = :idInstituicao")
    List<CoordenacaoVinculo> findByIdInstituicao(@Param("idInstituicao") Integer idInstituicao);

    /**
     * Verifica se já existe qualquer vínculo (inclusive genérico) entre uma
     * coordenação e uma instituição — usado para evitar duplicidade ao vincular.
     */
    @Query("SELECT COUNT(cv) > 0 FROM CoordenacaoVinculo cv WHERE cv.coordenacao.idCoordenacao = :idCoordenacao AND cv.instituicao.idInstituicao = :idInstituicao")
    boolean existsByCoordenacaoIdAndInstituicaoId(
            @Param("idCoordenacao") Integer idCoordenacao,
            @Param("idInstituicao") Integer idInstituicao);

}
