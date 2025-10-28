package com.datamonki.igris.usuario.dto;

// idUsuario (implícito via login) não precisa ser Long aqui, pois busca é feita por login.
public record UsuarioPerfilDto(String login, Integer idPerfil, Integer idInstituicao, String email) {

}
