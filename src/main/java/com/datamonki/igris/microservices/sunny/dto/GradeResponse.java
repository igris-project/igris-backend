package com.datamonki.igris.microservices.sunny.dto;

import java.util.List;


public record GradeResponse (
		Integer geracaoMelhorGrade,
        List<AlocacaoGrade> grade,
        List<String> conflitos,
        Integer qtdErros,
        Integer pontuacao,
        Long tempoDeExecucaoMs,
        Integer totalGeracoesExecutadas,
        Integer geracaoSolucaoSemErros,
        Integer pontuacaoInicial){
}
