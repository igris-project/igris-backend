package com.datamonki.GradeMaker.dto;

import java.util.stream.Collectors;

import com.datamonki.GradeMaker.model.Role;
import com.datamonki.GradeMaker.model.Usuario;

import java.util.Set;

public record CurrentUserDto(Long id, String username, Set<String> roles) {

    // Construtor personalizado para converter o modelo Usuario em UsuarioDTO
    public CurrentUserDto(Usuario usuario) {
        this(usuario.getId(),
             usuario.getUsername(),
             usuario.getRole().stream()
                    .map(Role::getName)
                    .collect(Collectors.toSet())); // Retorna apenas os nomes dos papéis
    }
}