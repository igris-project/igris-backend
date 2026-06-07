package com.datamonki.igris.usuario.dto;

import com.datamonki.igris.instituicao.model.Coordenacao;
import com.datamonki.igris.instituicao.model.Instituicao;

public record UsuarioCoordenadorDto(Integer idUsuario, String email, String nome, String apelido, Coordenacao coordenacao,
		Instituicao instituicao) {
		
}
