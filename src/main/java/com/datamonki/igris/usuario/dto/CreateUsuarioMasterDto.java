package com.datamonki.igris.usuario.dto;

public record CreateUsuarioMasterDto(
    String login,
    String nome,
    String apelido,
    String email,
    String perfil
) {}
