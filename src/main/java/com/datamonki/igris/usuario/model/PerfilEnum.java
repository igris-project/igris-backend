package com.datamonki.igris.usuario.model;

import lombok.Getter;

@Getter
public enum PerfilEnum {
	ACESSO_INSTITUICAO ("ACESSO_INSTITUICAO"),
	ACESSO_COORDENADOR("ACESSO_COORDENADOR"),
	ACESSO_PROFESSOR("ACESSO_PROFESSOR"),
	ACESSO_MASTER("ACESSO_MASTER"),
	ACESSO_COMUM("ACESSO_COMUM");
	
	private final String nome;
	
    PerfilEnum(String nome) {
        this.nome = nome;
    }

    
}
