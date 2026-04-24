package com.datamonki.igris.grade.dto;

import java.util.Map;

import com.datamonki.igris.academico.model.Disciplina;
import com.datamonki.igris.academico.model.Disponibilidade;
import com.datamonki.igris.academico.model.Matriz;
import com.datamonki.igris.academico.model.Turma;
import com.datamonki.igris.usuario.model.Usuario;

public record AlocacaoGradeDto(Matriz matriz, Disponibilidade disponibilidade, 
		  int versao, String status) {
}