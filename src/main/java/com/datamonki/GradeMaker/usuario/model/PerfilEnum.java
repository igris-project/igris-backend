package com.datamonki.GradeMaker.usuario.model;

import lombok.Getter;

@Getter
public enum PerfilEnum {
	ACESSO_ADMIN ("ACESSO_ADMIN"),
	ACESSO_COORDENADOR("ACESSO_COORDENADOR"),
	ACESSO_PROFESSOR("ACESSO_PROFESSOR");
	
	private final String nome;
	
    // Construtor que define a descrição de cada valor
    PerfilEnum(String nome) {
        this.nome = nome;
    }

    
}
