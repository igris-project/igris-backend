package com.datamonki.GradeMaker.instituicao.model;


import java.util.List;

import com.datamonki.GradeMaker.usuario.model.CoordenacaoUsuario;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Table(name = "instituicao")
public class Instituicao {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id")
	private Integer id;
	@Column(name = "nome")
	private String nome;
	@Column(name = "ativo")
	private Boolean ativo;
	
    // Relacionamento com as coordenações
    @OneToMany(mappedBy = "instituicao")
    private List<Coordenacao> coordenacoes;

    // Relacionamento com as coordenações dos usuários
    @OneToMany(mappedBy = "instituicao")
    private List<CoordenacaoUsuario>  usuariosCoordenadores;
	
}
