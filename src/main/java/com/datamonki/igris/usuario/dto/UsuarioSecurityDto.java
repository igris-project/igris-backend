package com.datamonki.igris.usuario.dto;

import java.util.Collection;
import java.util.List;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class UsuarioSecurityDto implements UserDetails {

	private Long id;
    private String login;
    private String nome;
    private String apelido;
    private String senha;
    private String perfilAtivo;
    private String instituicaoAtiva;
    private Integer idInstituicao;
    private String email;
    private boolean precisaTrocarSenha;

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        if (this.perfilAtivo != null && !this.perfilAtivo.isBlank()) {
             return List.of(new SimpleGrantedAuthority(this.perfilAtivo));
        }
        return List.of();
    }

    @Override
    public String getUsername() {
        return this.login;
    }

    @Override
    public String getPassword() {
        return senha;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }

}

