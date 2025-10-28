package com.datamonki.igris.academico.service.impl;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.datamonki.igris.academico.dto.DisciplinaDto;
import com.datamonki.igris.academico.model.Disciplina;
import com.datamonki.igris.academico.repository.DisciplinaRepository;
import com.datamonki.igris.academico.service.DisciplinaService;
import com.datamonki.igris.common.exception.IdNotFoundException;
import com.datamonki.igris.common.exception.ValidationException;

import jakarta.transaction.Transactional;

@Service
public class DisciplinaServiceImpl implements DisciplinaService {

    @Autowired
    private DisciplinaRepository disciplinaRepository;

    // Valida os dados de entrada do DTO
    private void verificar(DisciplinaDto disciplinaDto) {
        List<String> messages = new ArrayList<>();
        if (disciplinaDto.nome().isBlank()) {
            messages.add("A coluna nome está vazia");
        } else if (disciplinaDto.nome().length() < 3 || disciplinaDto.nome().length() > 255) {
            messages.add("A coluna nome deve estar entre 3 a 255 caracteres");
        }
        if (!messages.isEmpty()) {
            throw new ValidationException(messages);
        }
    }

    // Verifica se a disciplina com o ID fornecido existe no banco
    private void verificarId(Integer id) {
        if (!disciplinaRepository.existsById(id)) {
            throw new IdNotFoundException(
                    "Não foi possivel encontrar disciplina com o Id '" + id + "', verifique e tente novamente");
        }
    }

    @Override
    @Transactional
    public Disciplina createDisciplina(DisciplinaDto disciplinaDto) {
        verificar(disciplinaDto);

        Disciplina disciplina = new Disciplina();
        disciplina.setNome(disciplinaDto.nome());

        return disciplinaRepository.save(disciplina);
    }

    @Override
    public List<Disciplina> getAllDisciplinas() {
        return disciplinaRepository.findAll();
    }

    @Override
    public Disciplina getDisciplinaById(Integer idDisciplina) {
        verificarId(idDisciplina);
        return disciplinaRepository.findById(idDisciplina).get();
    }

    @Override
    @Transactional
    public Disciplina updateDisciplina(Integer idDisciplina, DisciplinaDto disciplinaDto) {
        verificar(disciplinaDto);
        
        // Busca a entidade existente para garantir que estamos atualizando
        Disciplina disciplina = getDisciplinaById(idDisciplina); 

        disciplina.setNome(disciplinaDto.nome());
        
        return disciplinaRepository.save(disciplina);
    }

    @Override
    @Transactional
    public Disciplina deleteDisciplinaById(Integer idDisciplina) {
        // Busca a disciplina antes de deletar para poder retorná-la
        Disciplina disciplina = getDisciplinaById(idDisciplina); 
        disciplinaRepository.deleteById(idDisciplina);
        return disciplina;
    }

    @Override
    @Transactional
    public List<Disciplina> deleteAllDisciplinas() {
        List<Disciplina> disciplinas = disciplinaRepository.findAll();
        disciplinaRepository.deleteAll();
        return disciplinas;
    }
}