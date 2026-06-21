package com.datamonki.igris.usuario.dto;

public record UsuarioGeralDto(Long idUsuario, String login, String nome, String email, String telefone, boolean ativo) {
}
