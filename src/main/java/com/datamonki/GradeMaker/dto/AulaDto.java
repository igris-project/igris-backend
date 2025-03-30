package com.datamonki.GradeMaker.dto;

import com.datamonki.GradeMaker.model.DiaSemana;
import com.datamonki.GradeMaker.model.Disciplina;
import com.datamonki.GradeMaker.model.Professor;
import com.datamonki.GradeMaker.model.Turma;
import com.datamonki.GradeMaker.model.Turno;

public record AulaDto(Turma turma, Professor professor, DiaSemana diaSemana,Turno turno, Disciplina disciplina) {
	
}
