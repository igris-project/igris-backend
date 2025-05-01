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
import com.datamonki.GradeMaker.instituicao.dto.CoordenacaoDto;
import com.datamonki.GradeMaker.instituicao.model.Coordenacao;
import com.datamonki.GradeMaker.instituicao.model.Instituicao;
import com.datamonki.GradeMaker.instituicao.repository.CoordenacaoRepository;
import com.datamonki.GradeMaker.instituicao.repository.InstituicaoRepository;

import jakarta.transaction.Transactional;

@Service
public class CoordenacaoService {

    @Autowired
    private CoordenacaoRepository coordenacaoRepository;

    @Autowired
    private InstituicaoRepository instituicaoRepository;  // Supondo que você tenha um serviço para Instituicao.

    private void verificar(CoordenacaoDto coordenacaoDto) {
        List<String> messages = new ArrayList<>();
        if (coordenacaoDto.nome().isBlank()) {
            messages.add("A coluna nome está vazia");
        } else if (coordenacaoDto.nome().length() < 3 || coordenacaoDto.nome().length() > 255) {
            messages.add("A coluna nome deve estar entre 3 a 255 caracteres");
        }
        if (!messages.isEmpty()) {
            throw new ValidationException(messages);
        }
    }

    private void verificarId(Integer id) {
        if (!coordenacaoRepository.existsById(id)) {
            throw new IdNotFoundException("Não foi possível encontrar a coordenação com o Id '" + id + "', verifique e tente novamente");
        }
    }

    @Transactional
    public ResponseEntity<ApiResponse> create(CoordenacaoDto coordenacaoDto, Integer idInstituicao) {
        verificar(coordenacaoDto);

        // Recupera a instituição associada de forma segura
        Instituicao instituicao = instituicaoRepository.findById(idInstituicao)
            .orElseThrow(() -> new IdNotFoundException("Instituição com o ID " + idInstituicao + " não encontrada"));

        Coordenacao coordenacao = new Coordenacao();
        coordenacao.setNome(coordenacaoDto.nome());
        coordenacao.setAtivo(coordenacaoDto.ativo());
        coordenacao.setInstituicao(instituicao);

        coordenacaoRepository.save(coordenacao);
        return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse("Coordenação cadastrada com sucesso", coordenacaoDto));
    }

    public ResponseEntity<ApiResponse> getAll() {
        List<Coordenacao> coordenacoes = coordenacaoRepository.findAll();
        return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse("Lista de coordenações cadastradas", coordenacoes));
    }

    public ResponseEntity<ApiResponse> getById(Integer idCoordenacao) {
        verificarId(idCoordenacao);

        Coordenacao coordenacao = coordenacaoRepository.findById(idCoordenacao).get();
        return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse("Coordenação com o id '" + idCoordenacao + "' encontrada com sucesso", coordenacao));
    }

    @Transactional
    public ResponseEntity<ApiResponse> update(Integer idCoordenacao, CoordenacaoDto coordenacaoDto, Integer idInstituicao) {
        verificar(coordenacaoDto);
        verificarId(idCoordenacao);

        // Recupera a instituição associada
        Instituicao instituicao = instituicaoRepository.findById(idInstituicao)
            .orElseThrow(() -> new IdNotFoundException("Instituição com o ID " + idInstituicao + " não encontrada"));

        // Recupera a coordenacao e lança exceção caso não seja encontrada
        Coordenacao coordenacao = coordenacaoRepository.findById(idCoordenacao)
            .orElseThrow(() -> new IdNotFoundException("Coordenação com o ID " + idCoordenacao + " não encontrada"));

        coordenacao.setNome(coordenacaoDto.nome());
        coordenacao.setAtivo(coordenacaoDto.ativo());
        coordenacao.setInstituicao(instituicao);

        coordenacaoRepository.save(coordenacao);
        return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse("Coordenação com o id '" + idCoordenacao + "' atualizada com sucesso", coordenacaoDto));
    }

    @Transactional
    public ResponseEntity<ApiResponse> deleteById(Integer idCoordenacao) {
        verificarId(idCoordenacao);

        Coordenacao coordenacao = coordenacaoRepository.findById(idCoordenacao).get();
        coordenacaoRepository.deleteById(idCoordenacao);
        return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse("Coordenação com o id '" + idCoordenacao + "' foi deletada com sucesso", coordenacao));
    }

    public ResponseEntity<ApiResponse> deleteAll() {
        List<Coordenacao> coordenacoes = coordenacaoRepository.findAll();
        coordenacaoRepository.deleteAll();
        return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse("Todas as coordenações foram deletadas com sucesso", coordenacoes));
    }
    
    
}
