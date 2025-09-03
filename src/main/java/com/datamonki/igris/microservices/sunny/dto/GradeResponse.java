// com/datamonki/igris/microservices/sunny/dto/SunnyGradeResponse.java
package com.datamonki.igris.microservices.sunny.dto;

import java.util.List;

import com.datamonki.igris.microservices.sunny.Grade;

public record GradeResponse(
                int geracaoMelhorGrade,
                List<Grade> grade,
                List<String> conflitos,
                int qtdErros,
                int pontuacao,
                long tempoDeExecucaoMs,
                int totalGeracoesExecutadas,
                int geracaoSolucaoSemErros,
                int pontuacaoInicial) {
}