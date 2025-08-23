// com/datamonki/igris/microservices/sunny/dto/SunnyMatriz.java
package com.datamonki.igris.microservices.sunny.dto;

public record SunnyMatriz(
        Long id,
        SunnyTurma turma,
        SunnyDisciplina disciplina
) {}