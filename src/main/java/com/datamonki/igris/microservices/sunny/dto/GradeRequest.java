// com/datamonki/igris/academico/dto/GradeRequestDto.java
package com.datamonki.igris.microservices.sunny.dto;

import java.util.List;

import com.datamonki.igris.academico.model.Disponibilidade;
import com.datamonki.igris.academico.model.Matriz;
import com.datamonki.igris.academico.model.Turma;
import com.datamonki.igris.usuario.model.UsuarioDisciplina;

public record GradeRequest(
                List<Disponibilidade> disponibilidades,
                List<Matriz> matrizes,
                List<Turma> turmas,
                List<UsuarioDisciplina> usuariosDisciplinas,
                String loginUsuarioAlvo) {
}