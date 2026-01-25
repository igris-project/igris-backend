package com.datamonki.igris.grade.service;

import com.datamonki.igris.grade.dto.AlocacaoGradeDto;
import com.datamonki.igris.grade.dto.GradeDto;
import com.datamonki.igris.grade.model.AlocacaoGrade;
import com.datamonki.igris.grade.model.Grade;

public interface GradeService {
    Grade createGrade(GradeDto gradeDto, Integer idInstituicao, Integer idCoordenacao);

    Grade getGradeAtiva(Integer ano, Integer semestre, Integer idInstituicao, Integer idCoordenacao);

    Grade getGradeAtivaComAlocacoesDoUsuario(Integer ano, Integer semestre, Integer idInstituicao, Integer idCoordenacao, Long idUsuario);

}