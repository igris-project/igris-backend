package com.datamonki.igris.grade.service.impl;

import com.datamonki.igris.grade.model.AlocacaoGrade;
import com.datamonki.igris.grade.repository.AlocacaoGradeRepository;
import com.datamonki.igris.grade.service.AlocacaoGradeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AlocacaoGradeServiceImpl implements AlocacaoGradeService {

    @Autowired
    private AlocacaoGradeRepository alocacaoRepository;

    public List<AlocacaoGrade> getAlocacoesUsuarioByAnoSemestre(Integer ano, Integer semestre, Integer idInstituicao, Long idUsuario) {
        List<AlocacaoGrade> alocacoes = alocacaoRepository.findAlocacoesByUsuarioAnoSemestre(idUsuario, ano, semestre, idInstituicao);
        return alocacoes;
    }

    public List<AlocacaoGrade> getAlocacoesAtivasDoUsuario(Integer idInstituicao, Long idUsuario) {
        return alocacaoRepository.findAlocacoesAtivasByUsuarioEInstituicao(idUsuario, idInstituicao);
    }
}
