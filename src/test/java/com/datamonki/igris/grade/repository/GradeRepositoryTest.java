package com.datamonki.igris.grade.repository;


import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertFalse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.jdbc.Sql;

import com.datamonki.igris.config.IntegrationTestConfig;
import com.datamonki.igris.grade.model.AlocacaoGrade;
import com.datamonki.igris.grade.model.Grade;

@Sql(scripts = "/test-data.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
class GradeRepositoryTest extends IntegrationTestConfig{
	
	@Autowired
	private GradeRepository gradeRepository;
	
	@Test
	void verificarSeGradeExiste() {
		boolean existe = gradeRepository.existeGradeAtiva(2026, 1, 1, 1);
		
		assertTrue(existe);
	}
	
	@Test
	void verificarSeGradeNaoExiste() {
		boolean existe = gradeRepository.existeGradeAtiva(2020, 1, 1, 1);
		assertFalse(existe);
	}
	
	@Test
	void verificarSeExisteGradeCmDisponibilidadeProfessor () {
		boolean existe =  gradeRepository.existeGradeComDisponibilidadeProfessor(2026, 1, 1, 1L);
		assertTrue(existe);
	}
	
	@Test
	void verificarSeNaoExisteGradeCmDisponibilidadeProfessor () {
		boolean existe =  gradeRepository.existeGradeComDisponibilidadeProfessor(2020, 1, 1, 1L);
		assertFalse(existe);
	}
	
	@Test
	void deveBuscarGradeAtivaComSucessoEPopularAlocacoes() {
		Grade grade = gradeRepository.buscarGradeAtivaComAlocacoes(2026, 1, 1, 1);
		
		assertThat(grade)
		.as("A grade deveria ter sido encontrada no banco")
		.isNotNull();
		
		assertThat(grade.getIdGrade()).isEqualTo("g1");
		assertThat(grade.getAtivo()).isTrue();
		
		assertThat(grade.getAlocacoes())
		.as("A grade deveria ter sido encontrada com os parâmetros (2026, 1, inst:1, coord:1)")
		.isNotNull()
		.isNotEmpty()
		.hasSize(1);
		
		AlocacaoGrade primeiraAlocacao = grade.getAlocacoes().get(0);
		assertThat(primeiraAlocacao.getStatus()).isEqualTo("OK");
	    assertThat(primeiraAlocacao.getGrade().getIdGrade()).isEqualTo("g1"); // Valida o @JsonBackReference/@ManyToOne
	
		
	}
	
	@Test
	void deveDesativarGradesAtivas() {
		int linhasAfetadas = gradeRepository.desativarGradesAtivas(2026, 1, 1, 1);

		assertThat(linhasAfetadas).isEqualTo(1);
		
		Grade gradeAposUpdate = gradeRepository.findById("g1")
	            .orElseThrow(() -> new RuntimeException("Grade não encontrada"));
		
		assertThat(gradeAposUpdate.getAtivo()).as("A grade deveria ter tido seu status para ativo false").isFalse();
	}
	
	
	 
	//buscarGradeAtivaComAlocacoes / desativarGradesAtivas
	
	
}
