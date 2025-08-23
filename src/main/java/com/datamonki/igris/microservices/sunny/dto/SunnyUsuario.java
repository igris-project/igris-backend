// com/datamonki/igris/microservices/sunny/dto/SunnyUsuario.java
package com.datamonki.igris.microservices.sunny.dto;

public record SunnyUsuario(
        Integer id,
        String nome,
        String login
) {}