package com.datamonki.igris.common.infra;

public class Util {
	
	public static boolean validarString(String valor) {
		if (valor == null || valor.isBlank()) {
			return false;
		}
		
		// Permite letras, números, ponto e arroba
		return valor.matches("^[a-zA-Z0-9.@]+$");
	}
}
