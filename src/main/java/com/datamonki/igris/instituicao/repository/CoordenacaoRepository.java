package com.datamonki.igris.instituicao.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.datamonki.igris.instituicao.model.Coordenacao;

public interface CoordenacaoRepository extends JpaRepository<Coordenacao, Integer> {
	@Query(value = """
		    SELECT c.*
		    FROM coordenacao c
		    INNER JOIN coordenador_curso_instituicao cci
		        ON cci.id_coordenacao = c.id_coordenacao
		    WHERE cci.id_usuario = :idCoordenador
		      AND cci.id_instituicao = :idInstituicao
		    LIMIT 1
		""", nativeQuery = true)
		Optional<Coordenacao> findCoordenacaoByCoordenadorAndInstituicao(
		        @Param("idCoordenador") Integer idCoordenador,
		        @Param("idInstituicao") Integer idInstituicao
		);


}
