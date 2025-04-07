package com.datamonki.GradeMaker.dto;

import com.datamonki.GradeMaker.model.Instituicao;


public record UsuarioPerfilDto(String usuarioEmail, Integer perfilId, Integer instituicaoId) {

}
