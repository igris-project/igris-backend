package com.datamonki.GradeMaker.academico.model;


import com.datamonki.GradeMaker.instituicao.model.Instituicao;



import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;


@Getter
@Setter
@Entity
@Table(name = "instituicao_config")
public class InstituicaoConfig {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;
	
	@ManyToOne
	private Config config;
	
	@ManyToOne
	private Instituicao instituicao;
	
	private String valor;
}
