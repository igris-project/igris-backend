package com.datamonki.igris.common.dynamicsetting.service;

import java.util.List;
import java.util.Map;

import org.springframework.cache.annotation.Cacheable;

import com.datamonki.igris.common.dynamicsetting.model.ConfigSistema;
import com.datamonki.igris.common.dynamicsetting.model.ConfigSistemaEnum;

public interface ConfigSistemaService {
	
	@Cacheable("config")
	<T> T get(ConfigSistemaEnum config);

	Map<String, String> getByPrefixo(String prefixo);

	void update(ConfigSistemaEnum config, String valor);

	List<ConfigSistema> getAll();

	Map<String, String> getAllAsMap();
	
	Map<String, Object> getAllTipado();
	
}
