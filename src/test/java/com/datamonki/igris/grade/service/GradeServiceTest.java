package com.datamonki.igris.grade.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.jdbc.Sql;

import com.datamonki.igris.academico.model.Disponibilidade;
import com.datamonki.igris.academico.model.Matriz;
import com.datamonki.igris.academico.repository.DiaSemanaRepository;
import com.datamonki.igris.academico.repository.DisponibilidadeRepository;
import com.datamonki.igris.academico.repository.MatrizRepository;
import com.datamonki.igris.config.IntegrationTestConfig;
import com.datamonki.igris.grade.dto.AlocacaoGradeDto;
import com.datamonki.igris.grade.dto.GradeDto;
import com.datamonki.igris.grade.model.Grade;
import com.datamonki.igris.grade.repository.AlocacaoGradeRepository;
import com.datamonki.igris.grade.repository.GradeRepository;
import com.datamonki.igris.grade.service.impl.GradeServiceImpl;
import com.datamonki.igris.instituicao.repository.CoordenacaoRepository;
import com.datamonki.igris.instituicao.repository.InstituicaoRepository;

@Sql(scripts = "/test-data.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
//@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
public class GradeServiceTest extends IntegrationTestConfig{
	
	@Autowired
    private GradeServiceImpl gradeService;

    @Autowired
    private GradeRepository gradeRepository;

    @Autowired
    private MatrizRepository matrizRepository;

    @Autowired
    private DisponibilidadeRepository disponibilidadeRepository;
    
    @Test
    @DisplayName("Deve criar uma nova grade e desativar a anterior")
    void deveCriarGrade() {
    	
    	Matriz matriz = matrizRepository.findById(1).orElseThrow();
    	Disponibilidade disp = disponibilidadeRepository.findById(1).orElseThrow();
    	AlocacaoGradeDto alocacaoDto = new AlocacaoGradeDto(matriz, disp,"OK");
    	
    	// Criamos o DTO da Grade (Ano 2026, Semestre 1)
    	GradeDto gradeDto = new GradeDto(
    		    0,                  // geracaoMelhorGrade
    		    List.of(alocacaoDto), // grade (A lista de alocações)
    		    List.of(),          // conflitos (Lista vazia)
    		    0,                  // qtdErros
    		    0,                  // pontuacao
    		    0L,                 // tempoDeExecucaoMs
    		    0,                  // totalGeracoesExecutadas
    		    0,                  // geracaoSolucaoSemErros
    		    0,                  // pontuacaoInicial
    		    2026,               // ano
    		    1                   // semestre
    		);
 
    	//Local do registro da grade no BD
    	Grade novaGrade = gradeService.createGrade(gradeDto, 1, 1);
    	

    	assertThat(novaGrade).isNotNull();
        assertThat(novaGrade.getIdGrade()).isNotEqualTo("g1"); // Deve ser um novo UUID
        assertThat(novaGrade.getAtivo()).isTrue();
        assertThat(novaGrade.getAlocacoes()).hasSize(1);
        
        // Validar se a navegação está correta (o ponto alto da sua refatoração)
        assertThat(novaGrade.getAlocacoes().get(0).getMatriz().getTurma().getNome())
            .isEqualTo("Turma A");

        // Validar se a grade antiga ('g1') foi desativada pelo Service
        Grade gradeAntiga = gradeRepository.findById("g1").orElseThrow();
        assertThat(gradeAntiga.getAtivo()).isFalse();
        
    	
    }
    
    
    @Test
    void deveRetornarGradeAtiva() {
    	Grade grade = gradeService.getGradeAtiva(2026, 1, 1, 1);
    	
    	assertThat(grade).isNotNull();
    	assertThat(grade.getAlocacoes().get(0).getMatriz().getTurma().getNome()).isEqualTo("Turma A");
    	assertThat(grade.getAtivo()).isTrue();   	
    }
    
    
    @Test
    void naoDeveRetornarGradeComAnoErrado() {
    	  assertThatThrownBy(() -> 
          gradeService.getGradeAtiva(2020, 1, 1, 1)
      ).isInstanceOf(RuntimeException.class)
       .hasMessageContaining("Grade ativa não encontrada para os parâmetros informados");	
    }
    
    
    @Test
    void naoDeveRetornarGradeComIdInstituicaoErrado() {
    	 assertThatThrownBy(() -> 
         gradeService.getGradeAtiva(2020, 1, 100, 1)
     ).isInstanceOf(RuntimeException.class)
      .hasMessageContaining("Grade ativa não encontrada para os parâmetros informados");	
    }
    
    
    @Test
    void naoDeveRetornarGradeComSemestreErrado() {
    	 assertThatThrownBy(() -> 
         gradeService.getGradeAtiva(2020, 100, 1, 1)
     ).isInstanceOf(RuntimeException.class)
      .hasMessageContaining("Grade ativa não encontrada para os parâmetros informados");	
    }
	
    
    @Test
    void naoDeveRetornarGradeComIdCoordenacaoErrado() {
    	 assertThatThrownBy(() -> 
         gradeService.getGradeAtiva(2020, 1, 1, 100)
     ).isInstanceOf(RuntimeException.class)
      .hasMessageContaining("Grade ativa não encontrada para os parâmetros informados");	
    }
	
    
    @Test
    void deveRetornarGradeComAlocacoesDoUsuario() {
        Grade grade = gradeService.getGradeAtivaComAlocacoesDoUsuario(2026, 1, 1, 1, 1L);

        assertThat(grade).isNotNull();
        assertThat(grade.getAtivo()).isTrue();

        assertThat(grade.getAlocacoes())
                .isNotNull()
                .isNotEmpty();

        grade.getAlocacoes().forEach(alocacao -> {
            assertThat(alocacao.getDisponibilidade()).isNotNull();
            assertThat(alocacao.getDisponibilidade().getUsuario()).isNotNull();
            assertThat(alocacao.getDisponibilidade().getUsuario().getIdUsuario()).isEqualTo(1L);
        });
    }
    
    
    @Test
    void deveLancarExcecaoQuandoUsuarioNaoPossuiAlocacoes() {
        assertThatThrownBy(() ->
                gradeService.getGradeAtivaComAlocacoesDoUsuario(2026, 1, 1, 1, 999L)
        )
        .isInstanceOf(RuntimeException.class)
        .hasMessageContaining("Grade ativa com alocações do usuário não encontrada");
    }
    
    
    @Test
    void deveLancarExcecaoQuandoAnoForInvalido() {
        assertThatThrownBy(() ->
                gradeService.getGradeAtivaComAlocacoesDoUsuario(2020, 1, 1, 1, 1L)
        ).isInstanceOf(RuntimeException.class);
    }
    
    
    @Test
    void deveLancarExcecaoQuandoSemestreForInvalido() {
        assertThatThrownBy(() ->
                gradeService.getGradeAtivaComAlocacoesDoUsuario(2026, 99, 1, 1, 1L)
        ).isInstanceOf(RuntimeException.class);
    }
    
    
    @Test
    void deveLancarExcecaoQuandoCoordenacaoForInvalida() {
        assertThatThrownBy(() ->
                gradeService.getGradeAtivaComAlocacoesDoUsuario(2026, 1, 1, 999, 1L)
        ).isInstanceOf(RuntimeException.class);
    }
    
    
    @Test
    void naoDeveRetornarAlocacoesDeOutroUsuario() {
        Grade grade = gradeService.getGradeAtivaComAlocacoesDoUsuario(2026, 1, 1, 1, 1L);

        boolean existeOutroUsuario = grade.getAlocacoes().stream()
                .anyMatch(a -> !a.getDisponibilidade().getUsuario().getIdUsuario().equals(1L));

        assertThat(existeOutroUsuario).isFalse();
    }
    
}
