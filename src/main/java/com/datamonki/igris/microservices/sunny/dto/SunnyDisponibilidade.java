// com/datamonki/igris/microservices/sunny/dto/SunnyDisponibilidade.java
package com.datamonki.igris.microservices.sunny.dto;

public record SunnyDisponibilidade(
        Integer id,
        Integer semestre,
        Integer ano,
        SunnyDiaSemana diaSemana,
        SunnyTurno turno,
        SunnyUsuario usuario,
        SunnyInstituicao instituicao
) {}