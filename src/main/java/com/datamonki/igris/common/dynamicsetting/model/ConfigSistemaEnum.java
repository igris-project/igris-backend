package com.datamonki.igris.common.dynamicsetting.model;

import java.util.Arrays;
import lombok.Getter;

@Getter
public enum ConfigSistemaEnum {

	// Sunny
	SUNNY_TAMANHO_POPULACAO("sunny.tamanho_populacao", Integer.class),
	SUNNY_NUMERO_GERACOES("sunny.numero_geracoes", Integer.class),
	SUNNY_TAXA_CROSSOVER("sunny.taxa_crossover", Double.class),
	SUNNY_TAXA_MUTACAO("sunny.taxa_mutacao", Double.class),
	SUNNY_TAXA_ELITISMO("sunny.taxa_elitismo", Double.class),
	SUNNY_TAMANHO_TORNEIO("sunny.tamanho_torneio", Integer.class),
	SUNNY_PENALIDADE_CONFLITO("sunny.penalidade_conflito", Integer.class),
	SUNNY_PONTUACAO_BASE("sunny.pontuacao_base", Integer.class),
	SUNNY_BONUS_DIVERSIDADE("sunny.bonus_diversidade", Integer.class),
	
	
	//Sistema 
	SISTEMA_MODO_MANUTENCAO("sistema.modo_manutencao", Boolean.class),
	SISTEMA_LIMITE_CONEXAO("sistema.limite_conexao", Integer.class),
	SISTEMA_IDIOMA("sistema.idioma", String.class);
	private final String chave;
	private final Class<?> tipo;

	
	ConfigSistemaEnum(String chave, Class<?> tipo) {
		this.chave = chave;
		this.tipo = tipo;
	}
	
	 public static ConfigSistemaEnum encontrarEnumPorChave(String chave) {
	        return Arrays.stream(values())
	                .filter(c -> c.getChave().equals(chave))
	                .findFirst()
	                .orElseThrow(() -> new IllegalArgumentException("Config inválida: " + chave));
	    }
	
}
