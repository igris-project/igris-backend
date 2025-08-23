// com/datamonki/igris/microservices/sunny/dto/SunnyGrade.java
package com.datamonki.igris.microservices.sunny.dto;

import java.util.Map;

public record SunnyGrade(
        SunnyTurma turma,
        SunnyMatriz matriz,
        SunnyDisponibilidade disponibilidade,
        SunnyUsuario usuario,
        SunnyDisciplina disciplina,
        Map<String, Integer> diasSemana,
        int versao,
        String status
) {}