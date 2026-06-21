package com.datamonki.igris.common.dynamicsetting.service.impl;

import com.datamonki.igris.common.dynamicsetting.model.ConfigSistema;
import com.datamonki.igris.common.dynamicsetting.model.ConfigSistemaEnum;
import com.datamonki.igris.common.dynamicsetting.repository.ConfigSistemaRepository;
import com.datamonki.igris.common.dynamicsetting.service.ConfigSistemaService;

import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ConfigSistemaServiceImpl implements ConfigSistemaService {

	@Autowired
	private final ConfigSistemaRepository configSistemaRepository;

	private void validarTipo(ConfigSistemaEnum config, String valor) {

		try {
			Class<?> tipo = config.getTipo();

			if (tipo == Integer.class) {
				Integer.valueOf(valor);
			} else if (tipo == Double.class) {
				Double.valueOf(valor);
			} else if (tipo == Boolean.class) {
				if (!valor.equalsIgnoreCase("true") && !valor.equalsIgnoreCase("false")) {
					throw new IllegalArgumentException();
				}
			}
			// String sempre válido

		} catch (Exception e) {
			throw new IllegalArgumentException("Valor inválido para a configuração '" + config.getChave()
					+ "'. Tipo esperado: " + config.getTipo().getSimpleName());
		}
	}

	@Override
	public <T> T get(ConfigSistemaEnum config) {
		ConfigSistema entidade = configSistemaRepository.findByCampo(config.getChave())
				.orElseThrow(() -> new RuntimeException("Config não encontrada: " + config.getChave()));

		return converter(entidade.getValor(), config.getTipo());
	}

	@Override
	public Map<String, String> getByPrefixo(String prefixo) {
		List<ConfigSistema> lista = configSistemaRepository.findByCampoStartingWith(prefixo);

		Map<String, String> map = new LinkedHashMap<>();

		for (ConfigSistema c : lista) {
			map.put(c.getCampo(), c.getValor());
		}

		return map;
	}

	@Override
	public void update(ConfigSistemaEnum config, String valor) {

		ConfigSistemaEnum configEnum = ConfigSistemaEnum.encontrarEnumPorChave(config.getChave());

		validarTipo(configEnum, valor);

		ConfigSistema entidade = configSistemaRepository.findByCampo(configEnum.getChave())
				.orElseThrow(() -> new RuntimeException("Config não encontrada: " + configEnum.getChave()));

		entidade.setValor(valor);
		configSistemaRepository.save(entidade);
	}

	@SuppressWarnings("unchecked")
	private <T> T converter(String valor, Class<?> tipo) {

		if (tipo == Integer.class)
			return (T) Integer.valueOf(valor);
		if (tipo == Double.class)
			return (T) Double.valueOf(valor);
		if (tipo == Boolean.class)
			return (T) Boolean.valueOf(valor);

		return (T) valor;
	}

	@Override
	public List<ConfigSistema> getAll() {
		List<ConfigSistema> configs = configSistemaRepository.findAll();

		if (configs.isEmpty()) {
			throw new RuntimeException("Nenhuma configuração encontrada");
		}

		return configs;

	}

	@Override
	public Map<String, String> getAllAsMap() {
		return configSistemaRepository.findAll().stream()
				.collect(Collectors.toMap(ConfigSistema::getCampo, ConfigSistema::getValor,
						(v1, v2) -> v1, LinkedHashMap::new));
	}

	@Override
	public Map<String, Object> getAllTipado() {

		List<ConfigSistema> configs = configSistemaRepository.findAll();

		// Ordena a lista com base na ordem definida no ConfigSistemaEnum
		configs.sort((c1, c2) -> {
			ConfigSistemaEnum e1 = ConfigSistemaEnum.encontrarEnumPorChave(c1.getCampo());
			ConfigSistemaEnum e2 = ConfigSistemaEnum.encontrarEnumPorChave(c2.getCampo());
			return Integer.compare(e1.ordinal(), e2.ordinal());
		});

		Map<String, Object> resultado = new LinkedHashMap<>();

		for (ConfigSistema config : configs) {

			ConfigSistemaEnum configEnum = ConfigSistemaEnum.encontrarEnumPorChave(config.getCampo());

			Object valorConvertido = converter(config.getValor(), configEnum.getTipo());

			resultado.put(config.getCampo(), valorConvertido);
		}

		return resultado;
	}

}