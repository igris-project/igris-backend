package com.datamonki.igris.common.dynamicsettings.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.jdbc.Sql;

import com.datamonki.igris.common.dynamicsetting.model.ConfigSistema;
import com.datamonki.igris.common.dynamicsetting.repository.ConfigSistemaRepository;
import com.datamonki.igris.config.IntegrationTestConfig;

@Sql(scripts = "/test-data-config.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
public class ConfigSistemaRepositoryTest extends IntegrationTestConfig {

    @Autowired
    private ConfigSistemaRepository configSistemaRepository;

    @Test
    @DisplayName("Deve buscar uma configuração específica pelo nome exato do campo")
    void deveBuscarPeloCampoExato() {
        // Supondo que 'sunny.tamanho_populacao' exista no seu test-data-config.sql
        Optional<ConfigSistema> result = configSistemaRepository.findByCampo("sunny.tamanho_populacao");

        assertThat(result).isPresent();
        assertThat(result.get().getCampo()).isEqualTo("sunny.tamanho_populacao");
    }

    @Test
    @DisplayName("Deve retornar todas as configurações que começam com o prefixo (busca ampla)")
    void deveRetornarTodasConfigsPeloPrefixoAmplo() {
        // findByCampoStartingWith buscaria 'sunny.abc' e também 'sunny_deprecated.abc'
        List<ConfigSistema> configs = configSistemaRepository.findByCampoStartingWith("sunny");

        assertThat(configs).isNotEmpty();
        assertThat(configs).allMatch(c -> c.getCampo().startsWith("sunny"));
    }

    @Test
    @DisplayName("Deve retornar apenas configurações seguidas de ponto (busca exata por módulo)")
    void deveRetornarConfigsPeloPrefixoComPonto() {
        // findByPrefixoExato garante que busca 'sunny.'
        // Se houver algo como 'sunny_old.config', esta busca deve ignorar
        List<ConfigSistema> configs = configSistemaRepository.findByPrefixoExato("sunny");

        assertThat(configs).isNotEmpty();
        assertThat(configs).allMatch(c -> c.getCampo().startsWith("sunny."));
    }

    @Test
    @DisplayName("Deve retornar lista vazia quando o prefixo não existir")
    void deveRetornarVazioParaPrefixoInexistente() {
        List<ConfigSistema> configs = configSistemaRepository.findByPrefixoExato("prefixo_que_nao_existe");

        assertThat(configs).isEmpty();
    }

    @Test
    @DisplayName("Deve lidar corretamente com caracteres especiais no prefixo usando escape")
    void deveLidarComCaracteresEspeciaisNoPrefixo() {
        // Se no seu SQL tiver algo como 'sistema_v1.modo_manutencao'
        // O underscore '_' não deve ser tratado como coringa do LIKE
        List<ConfigSistema> configs = configSistemaRepository.findByPrefixoExato("sistema_v1");
        
        assertThat(configs).allMatch(c -> c.getCampo().startsWith("sistema_v1."));
    }
}