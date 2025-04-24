package com.datamonki.GradeMaker.grade.dto;

import com.datamonki.GradeMaker.academico.model.DiaSemana;
import com.datamonki.GradeMaker.academico.model.Disciplina;
import com.datamonki.GradeMaker.academico.model.Turma;
import com.datamonki.GradeMaker.academico.model.Turno;
import com.datamonki.GradeMaker.usuario.dto.UsuarioOverViewDto;

public record AulaDto(Turma turma, UsuarioOverViewDto professor, DiaSemana diaSemana,Turno turno, Disciplina disciplina) {
	
}
