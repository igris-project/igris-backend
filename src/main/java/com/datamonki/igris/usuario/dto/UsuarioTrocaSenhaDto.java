package com.datamonki.igris.usuario.dto;

public record UsuarioTrocaSenhaDto (String email, String senhaAntiga, String senhaNova, String senhaConfirmada) {

}
