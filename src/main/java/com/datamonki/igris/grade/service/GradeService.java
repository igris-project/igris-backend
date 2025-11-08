package com.datamonki.igris.grade.service;

import com.datamonki.igris.grade.dto.GradeDto;
import com.datamonki.igris.grade.model.Grade;

public interface GradeService {
	Grade createGrade(GradeDto gradeDto, Integer idInstituicao, Integer idCoordenacao);

	Grade getGradeAtivaPelaInstituicaoECoordenacao (Integer idInstituicao, Integer idCoordenacao);
	
}
