// com/datamonki/igris/academico/dto/GradeRequestDto.java
package com.datamonki.igris.microservices.sunny.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record GradeRequestDto(
        @NotNull(message = "Semestre é obrigatório")
        @Min(value = 1, message = "Semestre deve ser 1 ou 2")
        @Max(value = 2, message = "Semestre deve ser 1 ou 2")
        Integer semestre,
        
        @NotNull(message = "Ano é obrigatório")
        @Min(value = 2020, message = "Ano deve ser maior que 2020")
        Integer ano,
        
        @NotNull(message = "ID da instituição é obrigatório")
        Integer idInstituicao
) {}