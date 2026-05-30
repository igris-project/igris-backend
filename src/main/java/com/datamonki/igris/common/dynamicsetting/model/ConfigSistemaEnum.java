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

	// Iron
	IRON_TAMANHO_POPULACAO("iron.tamanho_populacao", Integer.class),
	IRON_NUMERO_GERACOES("iron.numero_geracoes", Integer.class),
	IRON_TAXA_CROSSOVER("iron.taxa_crossover", Double.class),
	IRON_TAXA_MUTACAO("iron.taxa_mutacao", Double.class),
	IRON_TAXA_ELITISMO("iron.taxa_elitismo", Double.class),
	IRON_TAMANHO_TORNEIO("iron.tamanho_torneio", Integer.class),
	IRON_PENALIDADE_CONFLITO("iron.penalidade_conflito", Integer.class),
	IRON_PONTUACAO_BASE("iron.pontuacao_base", Integer.class),
	IRON_BONUS_DIVERSIDADE("iron.bonus_diversidade", Integer.class),
	
	
	// Beaver
	BEAVER_TAMANHO_POPULACAO("beaver.tamanho_populacao", Integer.class),
	BEAVER_NUMERO_GERACOES("beaver.numero_geracoes", Integer.class),
	BEAVER_TAXA_CROSSOVER("beaver.taxa_crossover", Double.class),
	BEAVER_TAXA_MUTACAO("beaver.taxa_mutacao", Double.class),
	BEAVER_TAXA_ELITISMO("beaver.taxa_elitismo", Double.class),
	BEAVER_TAMANHO_TORNEIO("beaver.tamanho_torneio", Integer.class),
	BEAVER_PENALIDADE_CONFLITO("beaver.penalidade_conflito", Integer.class),
	BEAVER_PONTUACAO_BASE("beaver.pontuacao_base", Integer.class),
	BEAVER_BONUS_DIVERSIDADE("beaver.bonus_diversidade", Integer.class),
	
	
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