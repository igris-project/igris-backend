package com.datamonki.igris.academico.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.datamonki.igris.academico.model.Turma;

@Repository
public interface TurmaRepository extends JpaRepository<Turma, Integer> {

	// buscar pelo curso
	List<Turma> findByCursoIdCurso(Integer idCurso);

	// deletar turma pelo idCurso
	@Modifying
	@Transactional
	@Query(value = "DELETE FROM turma WHERE id_curso = :id_curso", nativeQuery = true)
	void deleteByCursoId(Integer idCurso);

	@Query(value = """
			    SELECT t.* FROM turma t
			    JOIN coordenador_curso_instituicao cci ON t.id_curso = cci.id_curso
			    WHERE cci.id_coordenacao IN :idsCoordenacao
			    AND t.ano = :ano AND t.semestre = :semestre AND t.id_instituicao = :idInstituicao
			""", nativeQuery = true)
	List<Turma> findByCoordenacoesAnoSemestreInstituicao(@Param("idsCoordenacao") List<Integer> idsCoordenacao,
			@Param("ano") Integer ano, @Param("semestre") Integer semestre,
			@Param("idInstituicao") Integer idInstituicao);

	@Query("SELECT t FROM Turma t " + "JOIN FETCH t.curso c " + "JOIN FETCH t.turno tu " + "JOIN FETCH t.instituicao i")
	@Override
	@NonNull
	List<Turma> findAll();
}
