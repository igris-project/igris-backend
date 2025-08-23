// com/datamonki/igris/microservices/sunny/dto/SunnyGradeRequest.java
package com.datamonki.igris.microservices.sunny.dto;

import java.util.List;

public record SunnyGradeRequest(
        List<SunnyDisponibilidade> disponibilidades,
        List<SunnyMatriz> matrizes,
        List<SunnyTurma> turmas,
        List<SunnyUsuarioDisciplina> usuariosDisciplinas
) {}