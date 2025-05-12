package com.datamonki.GradeMaker.usuario.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@AllArgsConstructor
public class CurrentUserDto {

    private final String email;
    private final String nome;
    private final String perfilAtivo;
    private final String instituicaoAtiva;

    public CurrentUserDto(UsuarioSecurityDto usuario) {
        this.email = usuario.getLogin();
        this.nome = usuario.getNome();
        this.perfilAtivo = usuario.getPerfilAtivo();
        this.instituicaoAtiva = usuario.getInstituicaoAtiva();
    }
}
