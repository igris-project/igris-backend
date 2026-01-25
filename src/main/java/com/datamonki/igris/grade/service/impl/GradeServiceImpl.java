package com.datamonki.igris.grade.service.impl;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.datamonki.igris.academico.model.DiaSemana;
import com.datamonki.igris.academico.repository.DiaSemanaRepository;
import com.datamonki.igris.grade.dto.AlocacaoGradeDto;
import com.datamonki.igris.grade.dto.GradeDto;
import com.datamonki.igris.grade.model.AlocacaoGrade;
import com.datamonki.igris.grade.model.Grade;
import com.datamonki.igris.grade.repository.AlocacaoGradeRepository;
import com.datamonki.igris.grade.repository.GradeRepository;
import com.datamonki.igris.grade.service.GradeService;
import com.datamonki.igris.instituicao.model.Coordenacao;
import com.datamonki.igris.instituicao.model.Instituicao;
import com.datamonki.igris.instituicao.repository.CoordenacaoRepository;
import com.datamonki.igris.instituicao.repository.InstituicaoRepository;

import jakarta.transaction.Transactional;

@Service
public class GradeServiceImpl implements GradeService {

    @Autowired
    private GradeRepository gradeRepository;

    @Autowired
    private AlocacaoGradeRepository alocacaoGradeRepository;

    @Autowired
    private InstituicaoRepository instituicaoRepository;

    @Autowired
    private CoordenacaoRepository coordenacaoRepository;

    @Autowired
    private DiaSemanaRepository diaSemanaRepository;

    @Override
    @Transactional
    public Grade createGrade(GradeDto gradeDto, Integer idInstituicao, Integer idCoordenacao) {

        Instituicao instituicao = instituicaoRepository.findById(idInstituicao)
                .orElseThrow(() -> new IllegalArgumentException("Instituição não localizada"));

        Coordenacao coordenacao = coordenacaoRepository.findById(idCoordenacao)
                .orElseThrow(() -> new IllegalArgumentException("Coordenação não localizada"));


        gradeRepository.desativarGradesAtivas(gradeDto.ano(), gradeDto.semestre(), idInstituicao, idCoordenacao);

        Grade grade = new Grade();
        grade.setIdGrade(UUID.randomUUID().toString());
        grade.setAno(gradeDto.ano());
        grade.setSemestre(gradeDto.semestre());
        grade.setAtivo(true);
        grade.setInstituicao(instituicao);
        grade.setCoordenacao(coordenacao);

        Grade savedGrade = gradeRepository.save(grade);

        List<AlocacaoGrade> alocacoes = gradeDto.grade().stream().map(dto -> mapToEntity(dto, savedGrade))
                .collect(Collectors.toList());

        alocacaoGradeRepository.saveAll(alocacoes);

        return savedGrade;
    }

    // Método auxiliar para converter DTO -> Entidade
    private AlocacaoGrade mapToEntity(AlocacaoGradeDto dto, Grade grade) {
        AlocacaoGrade alocacao = new AlocacaoGrade();
        alocacao.setTurma(dto.turma());
        alocacao.setMatriz(dto.matriz());
        alocacao.setDisponibilidade(dto.disponibilidade());
        alocacao.setDisciplina(dto.disciplina());
        alocacao.setGrade(grade);
        alocacao.setStatus(dto.status());

        if (dto.diasSemana() != null && !dto.diasSemana().isEmpty()) {
            for (Integer diaSemanaId : dto.diasSemana().values()) {
                DiaSemana dia = diaSemanaRepository.findById(diaSemanaId).orElseThrow(
                        () -> new IllegalArgumentException("Dia da Semana não localizado: " + diaSemanaId));
                alocacao.setDiaSemana(dia);
            }
        }

        return alocacao;
    }

    public Grade getGradeAtiva(Integer ano, Integer semestre, Integer idInstituicao, Integer idCoordenacao) {
        Grade grade = gradeRepository.buscarGradeAtivaComAlocacoes(ano, semestre, idInstituicao, idCoordenacao);
        return grade;
    }


    public Grade getGradeAtivaComAlocacoesDoUsuario(
            Integer ano, Integer semestre, Integer idInstituicao, Integer idCoordenacao, Long idUsuario) {

        Grade grade = gradeRepository.buscarGradeAtivaComAlocacoes(ano, semestre, idInstituicao, idCoordenacao);

        // filtra as alocações do usuário
        if (grade != null && grade.getAlocacoes() != null) {
            grade.setAlocacoes(
                    grade.getAlocacoes().stream()
                            .filter(a -> a.getDisponibilidade().getUsuario() != null
                                    && a.getDisponibilidade().getUsuario().getIdUsuario().equals(idUsuario))
                            .toList()
            );
        }

        return grade;
    }


}





