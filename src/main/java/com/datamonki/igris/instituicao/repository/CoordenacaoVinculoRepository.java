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
     * Isso é usado para identificar de quais coordenações um usuário específico é responsável.
     * * @param idUsuario O ID do usuário (coordenador)
     * @return Uma lista de entidades CoordenacaoVinculo associadas ao usuário.
     */
    @Query(value = "SELECT * FROM coordenacao_vinculo WHERE id_usuario = :idUsuario", nativeQuery = true)
    List<CoordenacaoVinculo> findByIdUsuario(@Param("idUsuario") Integer idUsuario);

}