package com.datamonki.igris.usuario.dto;

import com.datamonki.igris.usuario.model.Usuario;

/**
 * DTO para exibir uma visão geral do usuário (ID, login, nome).
 */
public record UsuarioOverViewDto(Long id, String login, String nome) {

    public UsuarioOverViewDto(Usuario usuario) {
        this(usuario.getIdUsuario(), usuario.getLogin(), usuario.getNome());
    }
}
