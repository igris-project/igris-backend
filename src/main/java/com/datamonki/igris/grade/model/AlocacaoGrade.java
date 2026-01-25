package com.datamonki.igris.grade.model;

import java.math.BigInteger;
import java.util.Map;

import com.datamonki.igris.academico.model.DiaSemana;
import com.datamonki.igris.academico.model.Disciplina;
import com.datamonki.igris.academico.model.Disponibilidade;
import com.datamonki.igris.academico.model.Matriz;
import com.datamonki.igris.academico.model.Turma;
import com.datamonki.igris.usuario.model.Usuario;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "alocacao_grade", uniqueConstraints = { @UniqueConstraint(name = "uq_aloc_unica", columnNames = {
		"id_turma", "id_disciplina", "id_dia_semana", "id_disponibilidade", "id_grade" }) })
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class AlocacaoGrade {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id_alocacao")
	private Long idAlocacao;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "id_turma", nullable = false)
	private Turma turma;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "id_matriz", nullable = false)
	private Matriz matriz;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "id_disponibilidade", nullable = false)
	private Disponibilidade disponibilidade;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "id_disciplina", nullable = false)
	private Disciplina disciplina;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "id_dia_semana", nullable = false)
	private DiaSemana diaSemana;

	@JsonBackReference
	@ManyToOne
	@JoinColumn(name = "id_grade")
	private Grade grade;

	@Column(length = 100)
	private String status;
}
