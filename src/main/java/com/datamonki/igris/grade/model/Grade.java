package com.datamonki.igris.grade.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.datamonki.igris.instituicao.model.Coordenacao;
import com.datamonki.igris.instituicao.model.Instituicao;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "grade")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class Grade {

	@Id
	@Column
	private String idGrade;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "id_coordenacao", nullable = false)
	private Coordenacao coordenacao;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "id_instituicao", nullable = false)
	private Instituicao instituicao;

	@Column(name = "ano")
	private Integer ano;

	@Column(name = "semestre")
	private Integer semestre;
	
	//@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
	@JsonIgnore
	@Column(name = "data_salvamento", columnDefinition = "TIMESTAMP DEFAULT NOW()")
	private LocalDateTime dataSalvamento = LocalDateTime.now();

	@Column(name = "ativo")
	private Boolean ativo = true;

	
	@OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
	@JoinColumn(name = "id_grade") 
	private List<AlocacaoGrade> alocacoesGrade = new ArrayList<>();

	
}
