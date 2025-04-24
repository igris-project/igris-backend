package com.datamonki.GradeMaker.usuario.dto;

import com.datamonki.GradeMaker.instituicao.model.Instituicao;


public record UsuarioPerfilDto(String usuarioEmail, Integer perfilId, Integer instituicaoId) {

}
