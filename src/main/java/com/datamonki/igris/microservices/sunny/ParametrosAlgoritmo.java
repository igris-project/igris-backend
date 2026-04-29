package com.datamonki.igris.microservices.sunny;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ParametrosAlgoritmo {

    private Integer tamanhoPopulacao;
    private Integer numeroGeracoes;
    private Double taxaCrossover;
    private Double taxaMutacao;
    private Double taxaElitismo;
    private Integer tamanhoTorneio;
    private Integer penalidadeConflito;
    private Integer pontuacaoBase;
    private Integer bonusDiversidade;
}
