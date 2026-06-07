package com.datamonki.igris.usuario.dto;

import com.datamonki.igris.usuario.model.Usuario;

/**
 * DTO para exibir uma visão geral do usuário (ID, login, nome e apelido).
 */
public record UsuarioOverViewDto(Long id, String login, String nome, String apelido) {

    public UsuarioOverViewDto(Usuario usuario) {
        this(usuario.getIdUsuario(), usuario.getLogin(), usuario.getNome(), usuario.getApelido());
    }
}
