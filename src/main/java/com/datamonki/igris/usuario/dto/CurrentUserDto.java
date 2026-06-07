package com.datamonki.igris.usuario.dto;

import lombok.Getter;

/**
 * DTO para retornar informações básicas do usuário logado.
 */
@Getter
public class CurrentUserDto {

    private final String login;
    private final String nome;
    private final String apelido;
    private final String perfilAtivo;
    private final Integer idInstituicaoAtiva;
    private final String instituicaoAtiva;
    private final String email;
    private Boolean precisaTrocarSenha;

    public CurrentUserDto(UsuarioSecurityDto usuario) {
        this.login = usuario.getUsername();
        this.nome = usuario.getNome();
        this.apelido = usuario.getApelido();
        this.perfilAtivo = usuario.getPerfilAtivo();
        this.idInstituicaoAtiva = usuario.getIdInstituicao();
        this.instituicaoAtiva = usuario.getInstituicaoAtiva();
        this.email = usuario.getEmail();
        this.precisaTrocarSenha = false;
    }

    public void setPrecisaTrocarSenha(Boolean precisaTrocarSenha) {
        this.precisaTrocarSenha = precisaTrocarSenha;
    }
}
