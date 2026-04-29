package com.datamonki.igris.microservices.sunny.dto;

import com.datamonki.igris.academico.model.Disponibilidade;
import com.datamonki.igris.academico.model.Matriz;
import com.datamonki.igris.academico.model.Turma;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
public class AlocacaoGrade {
    private Matriz matriz;
    private Disponibilidade disponibilidade;
    private int versao;
    private String status;
}