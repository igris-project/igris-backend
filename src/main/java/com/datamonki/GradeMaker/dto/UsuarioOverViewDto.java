package com.datamonki.GradeMaker.dto;

import java.util.stream.Collectors;
import com.datamonki.GradeMaker.model.Perfil;
import com.datamonki.GradeMaker.model.Usuario;
import com.datamonki.GradeMaker.model.UsuarioPerfil;

import lombok.Getter;
import lombok.Setter;

import com.datamonki.GradeMaker.model.Instituicao;

import java.util.Set;


//Feito com o objetivo de exibir uma visão geral do usuário, mas sem expor informações sensíveis
public record UsuarioOverViewDto(Integer id, String email, String nome,  Set<PerfilInstituicaoDto> perfis) {

    // Construtor personalizado para converter o modelo Usuario em UsuarioDTO
    public UsuarioOverViewDto(Usuario usuario) {
        this(usuario.getId(),
             usuario.getEmail(),
             usuario.getNome(),
             usuario.getPerfis().stream()  // Acessa a lista de UsuarioPerfil
                    .map(usuarioPerfil -> new PerfilInstituicaoDto(
                        usuarioPerfil.getPerfil().getNome(),    // Nome do perfil
                        usuarioPerfil.getInstituicao().getIdInstituicao(), //Id da instituicao
                        usuarioPerfil.getInstituicao().getNome() // Nome da instituição
                    ))
                    .collect(Collectors.toSet()));  // Retorna um Set com os nomes dos perfis e instituições
    }
}


@Getter
@Setter
class PerfilInstituicaoDto {
    private final String perfilName;
    private final Integer idInstituicao;
    private final String instituicaoNome;

    public PerfilInstituicaoDto(String perfilName,Integer idInstituicao, String instituicaoNome) {
        this.perfilName = perfilName;
        this.idInstituicao = idInstituicao;
        this.instituicaoNome = instituicaoNome;
    }
}
