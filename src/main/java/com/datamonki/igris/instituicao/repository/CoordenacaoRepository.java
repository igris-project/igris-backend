package com.datamonki.igris.instituicao.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.datamonki.igris.instituicao.model.Coordenacao;

@Repository
public interface CoordenacaoRepository extends JpaRepository<Coordenacao, Integer> {
	
	/**
	 * Busca a coordenação principal de um usuário em uma instituição.
	 * Assume que um usuário tem apenas uma coordenação principal por instituição 
	 */
	@Query(value = """
		    SELECT c.*
		    FROM coordenacao c
		    LEFT JOIN coordenador_curso_instituicao cci
		        ON cci.id_coordenacao = c.id_coordenacao AND cci.id_usuario = :idUsuario AND cci.id_instituicao = :idInstituicao
		    LEFT JOIN coordenacao_vinculo cv
		        ON cv.id_coordenacao = c.id_coordenacao AND cv.id_usuario = :idUsuario AND cv.id_instituicao = :idInstituicao AND cv.prioridade = 2
		    WHERE cci.id_coordenador_curso_instituicao IS NOT NULL
		       OR cv.id_coordenacao_vinculo IS NOT NULL
		    LIMIT 1 
		""", nativeQuery = true)
		Optional<Coordenacao> findCoordenacaoByIdUsuarioAndInstituicao(
		        @Param("idUsuario") Long idUsuario,
		        @Param("idInstituicao") Integer idInstituicao
		);
		
	/**
	 * Busca todas as coordenações que têm alguma ligação com a instituição
	 * (através de coordenador_curso_instituicao ou coordenacao_vinculo).
	 */
	@Query("SELECT DISTINCT c FROM Coordenacao c " +
	       "LEFT JOIN CoordenadorCursoInstituicao cci ON cci.coordenacao = c " +
	       "LEFT JOIN CoordenacaoVinculo cv ON cv.coordenacao = c " +
	       "WHERE (cci.instituicao.idInstituicao = :idInstituicao) " +
	       "   OR (cv.instituicao.idInstituicao = :idInstituicao)")
	List<Coordenacao> findCoordenacoesByInstituicao(@Param("idInstituicao") Integer idInstituicao);
}
