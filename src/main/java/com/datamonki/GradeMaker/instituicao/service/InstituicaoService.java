package com.datamonki.GradeMaker.instituicao.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.datamonki.GradeMaker.common.exception.IdNotFoundException;
import com.datamonki.GradeMaker.common.exception.ValidationException;
import com.datamonki.GradeMaker.common.response.ApiResponse;
import com.datamonki.GradeMaker.instituicao.dto.InstituicaoDto;
import com.datamonki.GradeMaker.instituicao.model.Instituicao;
import com.datamonki.GradeMaker.instituicao.repository.InstituicaoRepository;

import jakarta.transaction.Transactional;

@Service
public class InstituicaoService {

    @Autowired
    private InstituicaoRepository instituicaoRepository;

    // Método de verificação para validar o InstituicaoDto
    private void verificar(InstituicaoDto instituicaoDto){
        List<String> messages = new ArrayList<>();
        if (instituicaoDto.nome().isBlank()) {
            messages.add("A coluna nome está vazia");
        } else if (instituicaoDto.nome().length() < 3 || instituicaoDto.nome().length() > 255) {
            messages.add("A coluna nome deve estar entre 3 a 255 caracteres");
        }
        if (!messages.isEmpty()) {
            throw new ValidationException(messages);
        }
    }

    // Método para verificar se o ID existe
    private void verificarId(Integer id) {
        if (!instituicaoRepository.existsById(id)) {
            throw new IdNotFoundException("Não foi possível encontrar a instituição com o Id '" + id + "', verifique e tente novamente");
        }
    }

    // Método para verificar se o nome da instituição já existe
    private void verificarNome(String nome) {
        if (instituicaoRepository.findByNomeContainingIgnoreCase(nome).isEmpty()) {
            throw new IdNotFoundException("Não foi possível encontrar a instituição com o nome de '" + nome + "', verifique e tente novamente");
        }
    }

    // Criar nova instituição
    @Transactional
    public ResponseEntity<ApiResponse> create(InstituicaoDto instituicaoDto) {
        verificar(instituicaoDto);

        Instituicao instituicao = new Instituicao();
        instituicao.setNome(instituicaoDto.nome());

        instituicaoRepository.save(instituicao);
        return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse("Instituição cadastrada com sucesso", instituicaoDto));
    }

    // Obter todas as instituições
    public ResponseEntity<ApiResponse> getAll() {
        List<Instituicao> instituicoes = instituicaoRepository.findAll();
        return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse("Lista de instituições cadastradas", instituicoes));
    }

    // Obter instituição por ID
    public ResponseEntity<ApiResponse> getById(Integer idInstituicao) {
        verificarId(idInstituicao);

        Instituicao instituicao = instituicaoRepository.findById(idInstituicao).get();
        return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse("Instituição com o id '" + idInstituicao + "' encontrada com sucesso", instituicao));
    }

    // Obter instituição por nome
    public ResponseEntity<ApiResponse> getByNome(String nome) {
        verificarNome(nome);

        List<Instituicao> instituicoes = instituicaoRepository.findByNomeContainingIgnoreCase(nome);
        return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse("Instituição com o nome '" + nome + "' encontrada com sucesso", instituicoes));
    }

    // Atualizar instituição
    @Transactional
    public ResponseEntity<ApiResponse> update(Integer idInstituicao, InstituicaoDto instituicaoDto) {
        verificar(instituicaoDto);
        verificarId(idInstituicao);

        Instituicao instituicao = new Instituicao();
        instituicao.setIdInstituicao(idInstituicao);
        instituicao.setNome(instituicaoDto.nome());
        instituicaoRepository.save(instituicao);
        return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse("Instituição com o id '" + idInstituicao + "' atualizada com sucesso", instituicaoDto));
    }

    // Deletar instituição por ID
    public ResponseEntity<ApiResponse> deleteById(Integer idInstituicao) {
        verificarId(idInstituicao);

        Instituicao instituicao = instituicaoRepository.findById(idInstituicao).get();
        InstituicaoDto instituicaoDto = new InstituicaoDto(instituicao.getNome());
        instituicaoRepository.deleteById(idInstituicao);
        return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse("Instituição com o id '" + idInstituicao + "' foi deletada com sucesso", instituicaoDto));
    }

    // Deletar todas as instituições
    public ResponseEntity<ApiResponse> deleteAll() {
        List<Instituicao> instituicoes = instituicaoRepository.findAll();
        instituicaoRepository.deleteAll();
        return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse("Todas as instituições foram deletadas com sucesso", instituicoes));
    }
}
