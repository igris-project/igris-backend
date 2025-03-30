package com.datamonki.GradeMaker.dto;

import java.util.List;

import com.datamonki.GradeMaker.model.GradeModelV1;

public record GradeGeradaJavaV1Dto(Integer versao, List<GradeModelV1> grade, List<String> conflitos, Integer qtdErros, Integer pontuacao) {

}
