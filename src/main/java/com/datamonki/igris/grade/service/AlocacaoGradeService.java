package com.datamonki.igris.grade.service;

import com.datamonki.igris.grade.dto.GradeDto;
import com.datamonki.igris.grade.model.AlocacaoGrade;
import com.datamonki.igris.grade.model.Grade;
import org.springframework.stereotype.Service;

import java.util.List;


public interface AlocacaoGradeService {

    List<AlocacaoGrade> getAlocacoesUsuarioByAnoSemestre(Integer ano, Integer semestre, Integer idInstituicao, Long idUsuario);
    List<AlocacaoGrade> getAlocacoesAtivasDoUsuario(Integer idInstituicao, Long idUsuario);

}