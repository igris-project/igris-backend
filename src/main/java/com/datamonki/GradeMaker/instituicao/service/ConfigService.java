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
import com.datamonki.GradeMaker.instituicao.model.Config;
import com.datamonki.GradeMaker.instituicao.repository.ConfigRepository;
import com.datamonki.GradeMaker.usuario.dto.ConfigDto;

import jakarta.transaction.Transactional;

@Service
public class ConfigService {

    @Autowired
    private ConfigRepository configRepository;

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
        if (!configRepository.existsById(id)) {
            throw new IdNotFoundException("Configuração com id '" + id + "' não encontrada.");
        }
    }

    @Transactional
    public ResponseEntity<ApiResponse> create(ConfigDto configDto){
        verificar(configDto);

        Config config = new Config();
        config.setCampo(configDto.campo());
        config.setDescricao(configDto.descricao());

        configRepository.save(config);
        return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse("Configuração criada com sucesso", configDto));
    }

    public ResponseEntity<ApiResponse> getAll(){
        List<Config> configs = configRepository.findAll();
        return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse("Lista de configurações", configs));
    }

    public ResponseEntity<ApiResponse> getById(Integer id_config){
        verificarId(id_config);

        Config config = configRepository.findById(id_config).get();
        return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse("Configuração encontrada", config));
    }

    @Transactional
    public ResponseEntity<ApiResponse> update(Integer id_config, ConfigDto configDto){
        verificarId(id_config);
        verificar(configDto);

        Config config = new Config();
        config.setId(id_config);
        config.setCampo(configDto.campo());
        config.setDescricao(configDto.descricao());

        configRepository.save(config);
        return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse("Configuração atualizada com sucesso", configDto));
    }

    @Transactional
    public ResponseEntity<ApiResponse> deleteById(Integer id_config){
        verificarId(id_config);

        Config config = configRepository.findById(id_config).get();
        ConfigDto configDto = new ConfigDto(config.getCampo(), config.getDescricao());
        configRepository.deleteById(id_config);

        return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse("Configuração deletada com sucesso", configDto));
    }

    @Transactional
    public ResponseEntity<ApiResponse> deleteAll(){
        List<Config> configs = configRepository.findAll();
        configRepository.deleteAll();

        return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse("Todas as configurações foram deletadas", configs));
    }
}
