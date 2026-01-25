package com.datamonki.igris.grade.model;

import java.time.LocalDateTime;
import java.util.List;

import com.datamonki.igris.instituicao.model.Coordenacao;
import com.datamonki.igris.instituicao.model.Instituicao;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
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

	@JsonManagedReference
	@OneToMany(mappedBy = "grade")
	private List<AlocacaoGrade> alocacoes;

}
