package com.datamonki.igris.academico.service.impl;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import com.datamonki.igris.academico.dto.MatrizDto;
import com.datamonki.igris.academico.model.Matriz;
import com.datamonki.igris.academico.model.Turma;
import com.datamonki.igris.academico.repository.DisciplinaRepository;
import com.datamonki.igris.academico.repository.MatrizRepository;
import com.datamonki.igris.academico.repository.TurmaRepository;
import com.datamonki.igris.academico.service.MatrizService;
import com.datamonki.igris.common.exception.IdNotFoundException;

import jakarta.transaction.Transactional;

@Service
public class MatrizServiceImpl implements MatrizService {

    @Autowired
    private MatrizRepository matrizRepository;

    @Autowired
    private DisciplinaRepository disciplinaRepository;

    @Autowired
    private TurmaRepository turmaRepository;

    private void verificarIdMatriz(Integer id) {
        if (!matrizRepository.existsById(id)) {
            throw new IdNotFoundException(
                    "Não foi possivel encontrar matriz com o Id '" + id + "', verifique e tente novamente");
        }
    }

    private void verificarIdDisciplina(Integer id) {
        if (!disciplinaRepository.existsById(id)) {
            throw new IdNotFoundException(
                    "Não foi possivel encontrar disciplina com o Id '" + id + "', verifique e tente novamente");
        }
    }

    private void verificarIdTurma(Integer id) {
        if (!turmaRepository.existsById(id)) {
            throw new IdNotFoundException(
                    "Não foi possivel encontrar turma com o Id '" + id + "', verifique e tente novamente");
        }
    }

    private void verificarAcessoCoordenador(Integer idTurma, Integer idCoordenacao) {
    	Optional<Turma> turmaOpt = turmaRepository.findTurmaByIdAndCoordenacao(idTurma, idCoordenacao);
        if (turmaOpt.isEmpty()) {
            throw new AccessDeniedException(
                    "Acesso negado. A turma " + idTurma + " não pertence à sua coordenação.");
        }
    }

    @Override
    @Transactional
    public Matriz createMatriz(MatrizDto matrizDto, Optional<Integer> idCoordenacao) {
        verificarIdDisciplina(matrizDto.idDisciplina());
        verificarIdTurma(matrizDto.idTurma());

        // Valida se o coordenador pode criar matriz para esta turma
        idCoordenacao.ifPresent(coordId -> verificarAcessoCoordenador(matrizDto.idTurma(), coordId));

        Matriz matriz = new Matriz();
        matriz.setDisciplina(disciplinaRepository.findById(matrizDto.idDisciplina()).get());
        matriz.setTurma(turmaRepository.findById(matrizDto.idTurma()).get());
        
        return matrizRepository.save(matriz);
    }

    @Override
    public List<Matriz> getAllMatrizes() {
        return matrizRepository.findAll();
    }

    @Override
    public Matriz getMatrizById(Integer idMatriz) {
        verificarIdMatriz(idMatriz);
        return matrizRepository.findById(idMatriz).get();
    }

    @Override
    public List<Matriz> getMatrizesByIdTurma(Integer idTurma) {
        verificarIdTurma(idTurma);
        return matrizRepository.findByTurmaIdTurma(idTurma);
    }

    @Override
    public List<Matriz> getMatrizesByIdDisciplina(Integer idDisciplina) {
        verificarIdDisciplina(idDisciplina);
        return matrizRepository.findByDisciplinaIdDisciplina(idDisciplina);
    }

    @Override
    @Transactional
    public Matriz updateMatriz(Integer idMatriz, MatrizDto matrizDto, Optional<Integer> idCoordenacao) {
        verificarIdDisciplina(matrizDto.idDisciplina());
        verificarIdTurma(matrizDto.idTurma());

        // Busca a entidade existente
        Matriz matriz = getMatrizById(idMatriz);

        if (idCoordenacao.isPresent()) {
            // Valida se o coordenador tem acesso à turma ANTIGA
            verificarAcessoCoordenador(matriz.getTurma().getIdTurma(), idCoordenacao.get());
            // Valida se o coordenador tem acesso à turma NOVA
            verificarAcessoCoordenador(matrizDto.idTurma(), idCoordenacao.get());
        }

        // Atualiza a entidade
        matriz.setDisciplina(disciplinaRepository.findById(matrizDto.idDisciplina()).get());
        matriz.setTurma(turmaRepository.findById(matrizDto.idTurma()).get());
        
        return matrizRepository.save(matriz);
    }

    @Override
    @Transactional
    public List<Matriz> deleteAllMatrizes() {
        List<Matriz> matrizes = matrizRepository.findAll();
        matrizRepository.deleteAll();
        return matrizes;
    }

    @Override
    @Transactional
    public Matriz deleteMatrizById(Integer idMatriz, Optional<Integer> idCoordenacao) {
        Matriz matriz = getMatrizById(idMatriz);

        // Valida se o coordenador pode deletar a matriz desta turma
        idCoordenacao.ifPresent(coordId -> verificarAcessoCoordenador(matriz.getTurma().getIdTurma(), coordId));

        matrizRepository.deleteById(idMatriz);
        return matriz;
    }

    @Override
    @Transactional
    public List<Matriz> deleteMatrizesByIdTurma(Integer idTurma, Optional<Integer> idCoordenacao) {
        verificarIdTurma(idTurma);

        // Valida se o coordenador pode deletar matrizes desta turma
        idCoordenacao.ifPresent(coordId -> verificarAcessoCoordenador(idTurma, coordId));

        List<Matriz> matrizes = matrizRepository.findByTurmaIdTurma(idTurma);
        matrizRepository.deleteByTurmaId(idTurma);
        return matrizes;
    }

    @Override
    @Transactional
    public List<Matriz> deleteMatrizesByIdDisciplina(Integer idDisciplina) {
        verificarIdDisciplina(idDisciplina);
        List<Matriz> matrizes = matrizRepository.findByDisciplinaIdDisciplina(idDisciplina);
        matrizRepository.deleteByDisciplinaId(idDisciplina);
        return matrizes;
    }
}