package com.datamonki.igris.academico.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.datamonki.igris.academico.dto.DisciplinaCursoDto;
import com.datamonki.igris.academico.model.DisciplinaCurso;
import com.datamonki.igris.academico.repository.CursoRepository;
import com.datamonki.igris.academico.repository.DisciplinaCursoRepository;
import com.datamonki.igris.academico.repository.DisciplinaRepository;
import com.datamonki.igris.academico.service.DisciplinaCursoService;
import com.datamonki.igris.common.exception.IdNotFoundException;

import jakarta.transaction.Transactional;

@Service
public class DisciplinaCursoServiceImpl implements DisciplinaCursoService {

    @Autowired
    private DisciplinaCursoRepository disciplinaCursoRepository;

    @Autowired
    private DisciplinaRepository disciplinaRepository;

    @Autowired
    private CursoRepository cursoRepository;

    // Verifica se a associação disciplina-curso existe
    private void verificarIdDisciplinaCurso(Integer id) {
        if (!disciplinaCursoRepository.existsById(id)) {
            throw new IdNotFoundException(
                    "Não foi possivel encontrar disciplina-curso com o Id '" + id + "', verifique e tente novamente");
        }
    }

    // Verifica se a disciplina existe
    private void verificarIdDisciplina(Integer id) {
        if (!disciplinaRepository.existsById(id)) {
            throw new IdNotFoundException(
                    "Não foi possivel encontrar disciplina com o Id '" + id + "', verifique e tente novamente");
        }
    }

    // Verifica se o curso existe
    private void verificarIdCurso(Integer id) {
        if (!cursoRepository.existsById(id)) {
            throw new IdNotFoundException(
                    "Não foi possivel encontrar curso com o Id '" + id + "', verifique e tente novamente");
        }
    }

    @Override
    @Transactional
    public DisciplinaCurso createDisciplinaCurso(DisciplinaCursoDto disciplinaCursoDto) {
        verificarIdDisciplina(disciplinaCursoDto.idDisciplina());
        verificarIdCurso(disciplinaCursoDto.idCurso());

        DisciplinaCurso disciplinaCurso = new DisciplinaCurso();
        disciplinaCurso.setDisciplina(disciplinaRepository.findById(disciplinaCursoDto.idDisciplina()).get());
        disciplinaCurso.setCurso(cursoRepository.findById(disciplinaCursoDto.idCurso()).get());

        return disciplinaCursoRepository.save(disciplinaCurso);
    }

    @Override
    public List<DisciplinaCurso> getAllDisciplinaCursos() {
        return disciplinaCursoRepository.findAll();
    }

    @Override
    public DisciplinaCurso getDisciplinaCursoById(Integer idDisciplinaCurso) {
        verificarIdDisciplinaCurso(idDisciplinaCurso);
        return disciplinaCursoRepository.findById(idDisciplinaCurso).get();
    }

    @Override
    public List<DisciplinaCurso> getDisciplinaCursosByIdDisciplina(Integer idDisciplina) {
        verificarIdDisciplina(idDisciplina);
        return disciplinaCursoRepository.findByDisciplinaIdDisciplina(idDisciplina);
    }

    @Override
    public List<DisciplinaCurso> getDisciplinaCursosByIdCurso(Integer idCurso) {
        verificarIdCurso(idCurso);
        return disciplinaCursoRepository.findByCursoIdCurso(idCurso);
    }

    @Override
    @Transactional
    public DisciplinaCurso updateDisciplinaCurso(Integer idDisciplinaCurso, DisciplinaCursoDto disciplinaCursoDto) {
        verificarIdDisciplina(disciplinaCursoDto.idDisciplina());
        verificarIdCurso(disciplinaCursoDto.idCurso());

        // Busca a entidade de associação existente para atualização
        DisciplinaCurso disciplinaCurso = getDisciplinaCursoById(idDisciplinaCurso);

        disciplinaCurso.setDisciplina(disciplinaRepository.findById(disciplinaCursoDto.idDisciplina()).get());
        disciplinaCurso.setCurso(cursoRepository.findById(disciplinaCursoDto.idCurso()).get());

        return disciplinaCursoRepository.save(disciplinaCurso);
    }

    @Override
    @Transactional
    public List<DisciplinaCurso> deleteAllDisciplinaCursos() {
        List<DisciplinaCurso> disciplinaCursos = disciplinaCursoRepository.findAll();
        disciplinaCursoRepository.deleteAll();
        return disciplinaCursos;
    }

    @Override
    @Transactional
    public DisciplinaCurso deleteDisciplinaCursoById(Integer idDisciplinaCurso) {
        // Busca antes de deletar para poder retornar
        DisciplinaCurso disciplinaCurso = getDisciplinaCursoById(idDisciplinaCurso);
        disciplinaCursoRepository.deleteById(idDisciplinaCurso);
        return disciplinaCurso;
    }

    @Override
    @Transactional
    public List<DisciplinaCurso> deleteDisciplinaCursosByCursoId(Integer idCurso) {
        verificarIdCurso(idCurso);
        // Busca a lista antes de deletar para poder retorná-la
        List<DisciplinaCurso> disciplinaCursos = disciplinaCursoRepository.findByCursoIdCurso(idCurso);
        disciplinaCursoRepository.deleteByCursoIdCurso(idCurso);
        return disciplinaCursos;
    }

    @Override
    @Transactional
    public List<DisciplinaCurso> deleteDisciplinaCursosByDisciplinaId(Integer idDisciplina) {
        verificarIdDisciplina(idDisciplina);
        // Busca a lista antes de deletar para poder retorná-la
        List<DisciplinaCurso> disciplinaCursos = disciplinaCursoRepository.findByDisciplinaIdDisciplina(idDisciplina);
        disciplinaCursoRepository.deleteByDisciplinaIdDisciplina(idDisciplina);
        return disciplinaCursos;
    }
}