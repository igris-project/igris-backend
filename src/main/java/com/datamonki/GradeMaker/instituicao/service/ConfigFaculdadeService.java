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
import com.datamonki.GradeMaker.instituicao.model.ConfigFaculdade;
import com.datamonki.GradeMaker.instituicao.repository.ConfigFaculdadeRepository;
import com.datamonki.GradeMaker.usuario.dto.ConfigDto;

import jakarta.transaction.Transactional;

@Service
public class ConfigFaculdadeService {

    @Autowired
    private ConfigFaculdadeRepository configFaculdadeRepository;

    private void verificar(ConfigDto configDto){
        List<String> mensagens = new ArrayList<>();

        if (configDto.campo().isBlank()) {
            mensagens.add("O campo 'campo' está vazio");
        } else if (configDto.campo().length() < 3 || configDto.campo().length() > 255) {
            mensagens.add("O campo 'campo' deve conter entre 3 e 255 caracteres");
        }

        if (configDto.descricao().isBlank()) {
            mensagens.add("O campo 'descricao' está vazio");
        }

        if (!mensagens.isEmpty()) {
            throw new ValidationException(mensagens);
        }
    }

    private void verificarId(Integer id) {
        if (!configFaculdadeRepository.existsById(id)) {
            throw new IdNotFoundException("Configuração com id '" + id + "' não encontrada.");
        }
    }

    @Transactional
    public ResponseEntity<ApiResponse> create(ConfigDto configDto){
        verificar(configDto);

        ConfigFaculdade configFaculdade = new ConfigFaculdade();
        configFaculdade.setCampo(configDto.campo());
        configFaculdade.setDescricao(configDto.descricao());

        configFaculdadeRepository.save(configFaculdade);
        return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse("Configuração criada com sucesso", configDto));
    }

    public ResponseEntity<ApiResponse> getAll(){
        List<ConfigFaculdade> configFaculdades = configFaculdadeRepository.findAll();
        return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse("Lista de configurações", configFaculdades));
    }

    public ResponseEntity<ApiResponse> getById(Integer id_config){
        verificarId(id_config);

        ConfigFaculdade configFaculdade = configFaculdadeRepository.findById(id_config).get();
        return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse("Configuração encontrada", configFaculdade));
    }

    @Transactional
    public ResponseEntity<ApiResponse> update(Integer id_config, ConfigDto configDto){
        verificarId(id_config);
        verificar(configDto);

        ConfigFaculdade configFaculdade = new ConfigFaculdade();
        configFaculdade.setIdConfigFaculdade(id_config);
        configFaculdade.setCampo(configDto.campo());
        configFaculdade.setDescricao(configDto.descricao());

        configFaculdadeRepository.save(configFaculdade);
        return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse("Configuração atualizada com sucesso", configDto));
    }

    @Transactional
    public ResponseEntity<ApiResponse> deleteById(Integer id_config){
        verificarId(id_config);

        ConfigFaculdade configFaculdade = configFaculdadeRepository.findById(id_config).get();
        ConfigDto configDto = new ConfigDto(configFaculdade.getCampo(), configFaculdade.getDescricao());
        configFaculdadeRepository.deleteById(id_config);

        return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse("Configuração deletada com sucesso", configDto));
    }

    @Transactional
    public ResponseEntity<ApiResponse> deleteAll(){
        List<ConfigFaculdade> configFaculdades = configFaculdadeRepository.findAll();
        configFaculdadeRepository.deleteAll();

        return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse("Todas as configurações foram deletadas", configFaculdades));
    }
}
