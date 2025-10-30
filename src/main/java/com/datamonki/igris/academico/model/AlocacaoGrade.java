package com.datamonki.igris.academico.model;

import java.math.BigInteger;
import java.util.Map;

import com.datamonki.igris.usuario.model.Usuario;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class AlocacaoGrade {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id_alocacao")
	private BigInteger idAlocacao;

	
	private Turma turma;
	private Matriz matriz;
	private Disponibilidade disponibilidade;
	private Usuario usuario;
	private Disciplina disciplina;
	private Map<String, Integer> diasSemana;
	private int versao;
	private String status;
	private Boolean ativo;
	private String uuidGrade;

}
