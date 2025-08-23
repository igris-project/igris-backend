// com/datamonki/igris/microservices/sunny/dto/SunnyTurma.java
package com.datamonki.igris.microservices.sunny.dto;

public record SunnyTurma(
        Long id,
        String nome,
        Integer semestre,
        Integer ano,
        SunnyCurso curso,
        SunnyTurno turno
) {}