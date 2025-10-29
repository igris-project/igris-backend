package com.datamonki.igris.academico.service.impl;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.datamonki.igris.academico.dto.CursoDto;
import com.datamonki.igris.academico.model.Curso;
import com.datamonki.igris.academico.repository.CursoRepository;
import com.datamonki.igris.academico.service.CursoService;
import com.datamonki.igris.common.exception.IdNotFoundException;
import com.datamonki.igris.common.exception.ValidationException;

import jakarta.transaction.Transactional;

@Service
public class CursoServiceImpl implements CursoService {

    @Autowired
    private CursoRepository cursoRepository;

    // Valida os dados de entrada do DTO
    private void verificar(CursoDto cursoDto) {
        List<String> messages = new ArrayList<>();

        if (cursoDto.nome().isBlank()) {
            messages.add("A coluna nome está vazia");
        } else if (cursoDto.nome().length() < 3 || cursoDto.nome().length() > 255) {
            messages.add("A coluna nome deve estar entre 3 a 255 caracteres");
        }
        if (!messages.isEmpty()) {
            throw new ValidationException(messages);
        }
    }

    // Verifica se o curso com o ID fornecido existe no banco
    private void verificarId(Integer id) {
        if (!cursoRepository.existsById(id)) {
            throw new IdNotFoundException(
                    "Não foi possivel encontrar curso com o Id '" + id + "', verifique e tente novamente");
        }
    }

    @Override
    @Transactional
    public Curso createCurso(CursoDto cursoDto) {
        verificar(cursoDto);

        Curso curso = new Curso();
        curso.setNome(cursoDto.nome());

        return cursoRepository.save(curso);
    }

    @Override
    public List<Curso> getAllCursos() {
        return cursoRepository.findAll();
    }

    @Override
    public Curso getCursoById(Integer idCurso) {
        verificarId(idCurso);
        // .get() é seguro pois verificarId() já tratou a exceção
        return cursoRepository.findById(idCurso).get();
    }

    @Override
    @Transactional
    public Curso updateCurso(Integer idCurso, CursoDto cursoDto) {
        verificar(cursoDto);
        
        // Busca a entidade existente antes de atualizar
        Curso curso = getCursoById(idCurso);

        curso.setNome(cursoDto.nome());
        
        return cursoRepository.save(curso);
    }

    @Override
    @Transactional
    public Curso deleteCursoById(Integer idCurso) {
        // Busca o curso antes de deletar para poder retorná-lo
        Curso curso = getCursoById(idCurso);
        cursoRepository.deleteById(idCurso);
        return curso;
    }

    @Override
    @Transactional
    public List<Curso> deleteAllCursos() {
        List<Curso> cursos = cursoRepository.findAll();
        cursoRepository.deleteAll();
        return cursos;
    }

    @Override
    public List<Curso> getByIdInstituicao(Integer idInstituicao) {
        return cursoRepository.findCursosByInstituicaoId(idInstituicao);
    }

    @Override
    public List<Curso> getByIdInstituicaoCoordenacao(Integer idCoordenacao, Integer idInstituicao) {
        return cursoRepository.findCursosPeloIdCoordenacaoEInstituicao(idCoordenacao, idInstituicao);
    }

}