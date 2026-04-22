package com.datamonki.igris.grade.repository;


import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.jdbc.Sql;

import com.datamonki.igris.config.IntegrationTestConfig;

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
	
	
}
