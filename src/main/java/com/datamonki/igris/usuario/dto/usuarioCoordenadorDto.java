package com.datamonki.igris.usuario.dto;

import com.datamonki.igris.instituicao.model.Coordenacao;
import com.datamonki.igris.instituicao.model.Instituicao;

public record usuarioCoordenadorDto(Integer idUsuario, String email, String nome, Coordenacao coordenacao,
		Instituicao instituicao) {
		
}
