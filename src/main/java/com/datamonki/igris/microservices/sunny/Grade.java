package com.datamonki.igris.microservices.sunny;

import java.util.Map;

import com.datamonki.igris.academico.model.Disciplina;
import com.datamonki.igris.academico.model.Disponibilidade;
import com.datamonki.igris.academico.model.Matriz;
import com.datamonki.igris.academico.model.Turma;
import com.datamonki.igris.usuario.model.Usuario;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
public class Grade {
    private Turma turma;
    private Matriz matriz;
    private Disponibilidade disponibilidade; 
    private Usuario usuario; // Mudança: antes era Professor, agora é Usuario
    private Disciplina disciplina;
    private Map<String, Integer> diasSemana;
    private int versao;
    private String status;
}