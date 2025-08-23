// com/datamonki/igris/microservices/sunny/dto/SunnyUsuarioDisciplina.java
package com.datamonki.igris.microservices.sunny.dto;

public record SunnyUsuarioDisciplina(
        Integer id,
        SunnyUsuario usuario,
        SunnyDisciplina disciplina 
) {}