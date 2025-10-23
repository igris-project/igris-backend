package com.datamonki.igris.instituicao.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.datamonki.igris.instituicao.model.Coordenacao;
import com.datamonki.igris.instituicao.model.CoordenadorCursoInstituicao;


@Repository
public interface CoordenadorCursoInstituicaoRepository extends JpaRepository<CoordenadorCursoInstituicao, Integer>{
	
	@Query("SELECT cci FROM CoordenadorCursoInstituicao cci WHERE cci.instituicao.id = :instituicaoId")
    List<CoordenadorCursoInstituicao> findByInstituicaoId(Integer instituicaoId);
	
	
	@Query(value = """
		    SELECT DISTINCT c.*
		      FROM coordenacao c
		      JOIN coordenador_curso_instituicao cci
		        ON cci.id_coordenacao = c.id_coordenacao
		     WHERE cci.id_usuario = :idUsuario
		       AND cci.id_instituicao = :idInstituicao
		       AND (cci.ativo = TRUE)
		""", nativeQuery = true)
		List<Coordenacao> findCoordenacoesDoUsuarioNaInstituicao(
		        @Param("idUsuario") Integer idUsuario,
		        @Param("idInstituicao") Integer idInstituicao);

}
