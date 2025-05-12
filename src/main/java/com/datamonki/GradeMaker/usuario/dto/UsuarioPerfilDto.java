package com.datamonki.GradeMaker.usuario.dto;

import com.datamonki.GradeMaker.instituicao.model.Instituicao;


public record UsuarioPerfilDto(String usuarioLogin, Integer perfilId, Integer instituicaoId, String emailUsuario) {

}
