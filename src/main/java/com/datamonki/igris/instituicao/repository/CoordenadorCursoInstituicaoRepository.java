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
	
	/**
	 * Busca todos os vínculos CoordenadorCursoInstituicao por ID da instituição.
	 */
	@Query("SELECT cci FROM CoordenadorCursoInstituicao cci WHERE cci.instituicao.idInstituicao = :idInstituicao")
    List<CoordenadorCursoInstituicao> findByInstituicaoId(@Param("idInstituicao") Integer idInstituicao);

	/**
	 * Busca todos os vínculos de um determinado usuário (coordenador) em uma instituição específica.
	 */
	@Query("SELECT cci FROM CoordenadorCursoInstituicao cci WHERE cci.usuario.idUsuario = :idUsuario AND cci.instituicao.idInstituicao = :idInstituicao")
	List<CoordenadorCursoInstituicao> findByUsuarioIdAndInstituicaoId(@Param("idUsuario") Long idUsuario, @Param("idInstituicao") Integer idInstituicao);
	
	/**
	 * Busca todas as coordenações distintas às quais um usuário está vinculado 
	 * em uma determinada instituição.
	 */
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
		        @Param("idUsuario") Long idUsuario,
		        @Param("idInstituicao") Integer idInstituicao);

}
