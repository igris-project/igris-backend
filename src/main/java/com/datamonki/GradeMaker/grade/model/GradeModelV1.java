package com.datamonki.GradeMaker.grade.model;


import java.util.Map;

import com.datamonki.GradeMaker.academico.model.Disciplina;
import com.datamonki.GradeMaker.academico.model.Disponibilidade;
import com.datamonki.GradeMaker.academico.model.Matriz;
import com.datamonki.GradeMaker.academico.model.Turma;
import com.datamonki.GradeMaker.usuario.dto.UsuarioProfessorDto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter

public class GradeModelV1 {

    private Turma turma;
    private Matriz matriz;
    private Disponibilidade disponibilidade;
    private UsuarioProfessorDto professor;
    private Disciplina disciplina;
    private Map<String, Integer> diasSemana;
    private int versao;
    private String status;
}
