package com.datamonki.GradeMaker.academico.service;

import java.util.List;
import java.util.ArrayList;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.datamonki.GradeMaker.academico.dto.DiaSemanaDto;
import com.datamonki.GradeMaker.academico.model.DiaSemana;
import com.datamonki.GradeMaker.academico.repository.DiaSemanaRepository;
import com.datamonki.GradeMaker.common.exception.IdNotFoundException;
import com.datamonki.GradeMaker.common.exception.ValidationException;
import com.datamonki.GradeMaker.common.response.ApiResponse;

@Service
public class DiaSemanaService {

    @Autowired
    private DiaSemanaRepository diaSemanaRepository;
    

    private void verificarId(Integer id) {
        if (!diaSemanaRepository.existsById(id)) {
            throw new IdNotFoundException("Não foi possivel encontrar Dia da Semana com o Id '" + id + "', verifique e tente novamente"); 
        }
    }

    private void verificar(DiaSemanaDto diaSemanaDto) {
        List<String> messages = new ArrayList<>();
        if (!messages.isEmpty()) {
            throw new ValidationException(messages);
        }
    }

    public ResponseEntity<ApiResponse> getAll() {
        List<DiaSemana> diasSemana = diaSemanaRepository.findAll();
        return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse("Lista de Dias da Semana cadastrados", diasSemana));
    }

    public ResponseEntity<ApiResponse> getById(Integer id) {
        verificarId(id);
        
        DiaSemana diaSemana = diaSemanaRepository.findById(id).get();
        return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse("Dia da Semana com o id '"+ id +"' encontrado com sucesso", diaSemana));
    }

    @Transactional
    public ResponseEntity<ApiResponse> updateStatus(Integer id, DiaSemanaDto diaSemanaDto) {
        verificar(diaSemanaDto);
        verificarId(id);

        DiaSemana diaSemana = diaSemanaRepository.findById(id).get();
        diaSemana.setAtivo(diaSemanaDto.ativo());
        diaSemanaRepository.save(diaSemana);
        
        String status = diaSemanaDto.ativo() ? "ativado" : "desativado";
        return ResponseEntity.status(HttpStatus.OK)
            .body(new ApiResponse("Dia da Semana com o id '" + id + "' foi " + status + " com sucesso", diaSemana));
    }
}