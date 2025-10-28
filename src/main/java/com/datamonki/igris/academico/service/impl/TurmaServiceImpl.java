package com.datamonki.igris.academico.service.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import com.datamonki.igris.academico.dto.TurmaDto;
import com.datamonki.igris.academico.model.Turma;
import com.datamonki.igris.academico.repository.CursoRepository;
import com.datamonki.igris.academico.repository.TurmaRepository;
import com.datamonki.igris.academico.repository.TurnoRepository;
import com.datamonki.igris.academico.service.TurmaService;
import com.datamonki.igris.common.exception.IdNotFoundException;
import com.datamonki.igris.common.exception.ValidationException;
import com.datamonki.igris.instituicao.repository.CoordenacaoRepository;
import com.datamonki.igris.instituicao.repository.InstituicaoRepository;

import jakarta.transaction.Transactional;

@Service
public class TurmaServiceImpl implements TurmaService {

    @Autowired
    private TurmaRepository turmaRepository;

    @Autowired
    private CursoRepository cursoRepository;

    @Autowired
    private TurnoRepository turnoRepository;

    @Autowired
    private CoordenacaoRepository coordenacaoRepository;

    @Autowired
    private InstituicaoRepository instituicaoRepository;

    private void verificar(TurmaDto turmaDto) {
        List<String> messages = new ArrayList<>();

        if (turmaDto.nome().isBlank()) {
            messages.add("A coluna nome está vazia");
        } else if (turmaDto.nome().length() < 1 || turmaDto.nome().length() > 255) {
            messages.add("A coluna nome deve estar entre 1 a 255 caracteres");
        }

        if (turmaDto.semestre() < 1 || turmaDto.semestre() > 2) {
            messages.add("O semestre deve ser 1 ou 2");
        }

        if (turmaDto.ano() < 2010 || turmaDto.ano() > 2050) {
            messages.add("O ano deve estar entre 2010 e 2050");
        }

        if (!messages.isEmpty()) {
            throw new ValidationException(messages);
        }
    }

    private void verificarIdTurma(Integer id) {
        if (!turmaRepository.existsById(id)) {
            throw new IdNotFoundException(
                    "Não foi possivel encontrar turma com o Id '" + id + "', verifique e tente novamente");
        }
    }

    private void verificarIdCurso(Integer id) {
        if (!cursoRepository.existsById(id)) {
            throw new IdNotFoundException(
                    "Não foi possivel encontrar curso com o Id '" + id + "', verifique e tente novamente");
        }
    }

    private void verificarIdTurno(Integer id) {
        if (!turnoRepository.existsById(id)) {
            throw new IdNotFoundException(
                    "Não foi possivel encontrar turno com o Id '" + id + "', verifique e tente novamente");
        }
    }

    private void verificarIdInstituicao(Integer id) {
        if (!instituicaoRepository.existsById(id)) {
            throw new IdNotFoundException(
                    "Não foi possivel encontrar instituicao com o Id '" + id + "', verifique e tente novamente");
        }
    }

    private void verificarCoordenacao(Integer id) {
        if (!coordenacaoRepository.existsById(id)) {
            throw new IdNotFoundException(
                    "Não foi possivel encontrar coordenacao com o Id '" + id + "', verifique e tente novamente");
        }
    }

    @Override
    @Transactional
    public Turma createTurma(TurmaDto turmaDto) {
        verificarIdCurso(turmaDto.idCurso());
        verificarIdTurno(turmaDto.idTurno());
        verificar(turmaDto);

        Turma turma = new Turma();
        turma.setNome(turmaDto.nome());
        turma.setSemestre(turmaDto.semestre());
        turma.setAno(turmaDto.ano());
        turma.setCurso(cursoRepository.findById(turmaDto.idCurso()).get());
        turma.setTurno(turnoRepository.findById(turmaDto.idTurno()).get());

        return turmaRepository.save(turma);
    }

    @Override
    @Transactional
    public Turma createTurmaComIdInstituicao(TurmaDto turmaDto, Integer idInstituicao) {
        verificarIdCurso(turmaDto.idCurso());
        verificarIdTurno(turmaDto.idTurno());
        verificarIdInstituicao(idInstituicao);
        verificar(turmaDto);

        Turma turma = new Turma();
        turma.setNome(turmaDto.nome());
        turma.setSemestre(turmaDto.semestre());
        turma.setAno(turmaDto.ano());
        turma.setCurso(cursoRepository.findById(turmaDto.idCurso()).get());
        turma.setTurno(turnoRepository.findById(turmaDto.idTurno()).get());
        turma.setInstituicao(instituicaoRepository.findById(idInstituicao).get());

        return turmaRepository.save(turma);
    };

    @Override
    public List<Turma> getAllTurmas() {
        return turmaRepository.findAll();
    }

    @Override
    public Turma getTurmaById(Integer idTurma) {
        verificarIdTurma(idTurma);
        return turmaRepository.findById(idTurma).get();
    }

    @Override
    @Transactional
    public Turma updateTurma(Integer idTurma, TurmaDto turmaDto) {
        verificarIdCurso(turmaDto.idCurso());
        verificarIdTurno(turmaDto.idTurno());
        verificar(turmaDto);

        // Busca a turma existente para atualizar
        Turma turma = getTurmaById(idTurma);
        turma.setNome(turmaDto.nome());
        turma.setSemestre(turmaDto.semestre());
        turma.setAno(turmaDto.ano());
        turma.setCurso(cursoRepository.findById(turmaDto.idCurso()).get());
        turma.setTurno(turnoRepository.findById(turmaDto.idTurno()).get());

        return turmaRepository.save(turma);
    }

    @Override
    @Transactional
    public Turma deleteTurmaById(Integer idTurma) {
        Turma turma = getTurmaById(idTurma);
        turmaRepository.deleteById(idTurma);
        return turma;
    }
    
    @Override
    @Transactional
    public Turma deleteTurmaByIdMinhaCoordenacao(Integer idTurma, Integer idCoordenacao) {
        // Verifica se a turma existe
        verificarIdTurma(idTurma);
        
        // Verifica se a turma pertence à coordenação do usuário
        Optional<Turma> turmaOpt = turmaRepository.findTurmaByIdAndCoordenacao(idTurma, idCoordenacao);
        
        if (turmaOpt.isEmpty()) {
            throw new AccessDeniedException("Acesso negado. A turma " + idTurma + " não pertence à sua coordenação.");
        }

        Turma turma = turmaOpt.get();
        turmaRepository.deleteById(idTurma);
        return turma;
    }

    @Override
    @Transactional
    public List<Turma> deleteAllTurmas() {
        List<Turma> turmas = turmaRepository.findAll();
        turmaRepository.deleteAll();
        return turmas;
    }

    @Override
    public List<Turma> getTurmasByIdCurso(Integer idCurso) {
        verificarIdCurso(idCurso);
        return turmaRepository.findByCursoIdCurso(idCurso);
    }

    @Override
    public List<Turma> getTurmasByIdTurno(Integer idTurno) {
        verificarIdTurno(idTurno);
        return turmaRepository.findByIdTurno(idTurno);
    }

    @Override
    public List<Turma> getTurmasByIdCoordenacao(Integer idCoordenacao) {
        verificarCoordenacao(idCoordenacao);
        return turmaRepository.findTurmasByCoordenacao(idCoordenacao);
    }

    @Override
    @Transactional
    public List<Turma> deleteTurmasByIdCurso(Integer idCurso) {
        verificarIdCurso(idCurso);
        List<Turma> turmas = turmaRepository.findByCursoIdCurso(idCurso);
        turmaRepository.deleteByCursoId(idCurso);
        return turmas;
    }
}