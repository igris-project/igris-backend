package com.datamonki.igris.common.dynamicsettings.service;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.jdbc.Sql;

import com.datamonki.igris.common.dynamicsetting.model.ConfigSistema;
import com.datamonki.igris.common.dynamicsetting.model.ConfigSistemaEnum;
import com.datamonki.igris.common.dynamicsetting.repository.ConfigSistemaRepository;
import com.datamonki.igris.common.dynamicsetting.service.impl.ConfigSistemaServiceImpl;

@SpringBootTest(classes = ConfigSistemaServiceImpl.class)
public class ConfigSistemaServiceTest {

    @Autowired
    private ConfigSistemaServiceImpl service;

    @MockBean
    private ConfigSistemaRepository repository;

    @Test
    @DisplayName("Deve retornar valor convertido corretamente (Integer)")
    void deveRetornarValorConvertidoInteger() {
        ConfigSistema config = new ConfigSistema();
        config.setCampo(ConfigSistemaEnum.SUNNY_TAMANHO_POPULACAO.getChave());
        config.setValor("100");

        when(repository.findByCampo(config.getCampo())).thenReturn(Optional.of(config));

        Integer resultado = service.get(ConfigSistemaEnum.SUNNY_TAMANHO_POPULACAO);

        assertEquals(100, resultado);
    }

    @Test
    @DisplayName("Deve retornar valor convertido corretamente (Boolean)")
    void deveRetornarValorConvertidoBoolean() {
        ConfigSistema config = new ConfigSistema();
        config.setCampo(ConfigSistemaEnum.SISTEMA_MODO_MANUTENCAO.getChave());
        config.setValor("true");

        when(repository.findByCampo(config.getCampo())).thenReturn(Optional.of(config));

        Boolean resultado = service.get(ConfigSistemaEnum.SISTEMA_MODO_MANUTENCAO);

        assertTrue(resultado);
    }

    @Test
    @DisplayName("Deve lançar exceção ao atualizar com tipo inválido")
    void deveLancarExcecaoTipoInvalidoNoUpdate() {
        assertThrows(IllegalArgumentException.class, () -> {
            service.update(ConfigSistemaEnum.SUNNY_TAXA_MUTACAO, "not-a-double");
        });
    }

    @Test
    @DisplayName("Deve atualizar valor com sucesso quando tipo for válido")
    void deveAtualizarValorComSucesso() {
        ConfigSistema config = new ConfigSistema();
        config.setCampo(ConfigSistemaEnum.SISTEMA_IDIOMA.getChave());
        config.setValor("pt-BR");

        when(repository.findByCampo(config.getCampo())).thenReturn(Optional.of(config));

        service.update(ConfigSistemaEnum.SISTEMA_IDIOMA, "en-US");

        assertEquals("en-US", config.getValor());
        verify(repository, times(1)).save(config);
    }

    @Test
    @DisplayName("Deve retornar mapa tipado com todos os valores")
    void deveRetornarMapaTipado() {
        ConfigSistema c1 = new ConfigSistema();
        c1.setCampo(ConfigSistemaEnum.SUNNY_TAMANHO_POPULACAO.getChave());
        c1.setValor("50");

        ConfigSistema c2 = new ConfigSistema();
        c2.setCampo(ConfigSistemaEnum.SISTEMA_MODO_MANUTENCAO.getChave());
        c2.setValor("false");

        when(repository.findAll()).thenReturn(Arrays.asList(c1, c2));

        Map<String, Object> resultado = service.getAllTipado();

        assertEquals(50, resultado.get(ConfigSistemaEnum.SUNNY_TAMANHO_POPULACAO.getChave()));
        assertEquals(false, resultado.get(ConfigSistemaEnum.SISTEMA_MODO_MANUTENCAO.getChave()));
    }

    @Test
    @DisplayName("Deve lançar exceção se getAll não encontrar registros")
    void deveLancarExcecaoSeNaoHouverConfigs() {
        when(repository.findAll()).thenReturn(List.of());

        assertThrows(RuntimeException.class, () -> service.getAll());
    }

    @Test
    @DisplayName("Deve filtrar configurações por prefixo")
    void deveFiltrarPorPrefixo() {
        ConfigSistema c1 = new ConfigSistema();
        c1.setCampo("sistema.idioma");
        c1.setValor("pt");

        when(repository.findByCampoStartingWith("sistema")).thenReturn(List.of(c1));

        Map<String, String> map = service.getByPrefixo("sistema");

        assertTrue(map.containsKey("sistema.idioma"));
        assertEquals("pt", map.get("sistema.idioma"));
    }
}