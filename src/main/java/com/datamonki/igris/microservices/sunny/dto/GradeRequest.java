package com.datamonki.igris.microservices.sunny.dto;

import java.util.List;
import com.datamonki.igris.academico.model.Disponibilidade;
import com.datamonki.igris.academico.model.Matriz;
import com.datamonki.igris.academico.model.Turma;
import com.datamonki.igris.microservices.sunny.ParametrosAlgoritmo;
import com.datamonki.igris.usuario.model.UsuarioDisciplina;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class GradeRequest {

    private List<Disponibilidade> disponibilidades;
    private List<Matriz> matrizes;
    private List<Turma> turmas;
    private List<UsuarioDisciplina> usuariosDisciplinas;
    private ParametrosAlgoritmo parametrosAlgoritmo;
}
