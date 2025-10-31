package com.datamonki.igris.grade.dto;

import java.util.List;

public record GradeDto(Integer geracaoMelhorGrade, List<AlocacaoGradeDto> grade, List<String> conflitos,
		Integer qtdErros, Integer pontuacao, Long tempoDeExecucaoMs, Integer totalGeracoesExecutadas,
		Integer geracaoSolucaoSemErros, Integer pontuacaoInicial, Integer ano, Integer semestre) {

}
