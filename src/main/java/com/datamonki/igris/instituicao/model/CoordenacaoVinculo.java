package com.datamonki.igris.instituicao.model;

import com.datamonki.igris.usuario.model.Usuario;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.ForeignKey;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@Entity
@Table(name = "coordenacao_vinculo") 
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true) 
public class CoordenacaoVinculo {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id_coordenacao_vinculo")
	@EqualsAndHashCode.Include 
	private Integer idCoordenacaoVinculo;

	@ManyToOne(fetch = FetchType.LAZY) // Removido optional=false
	@JoinColumn(name = "id_usuario", referencedColumnName = "id_usuario", 
	            foreignKey = @ForeignKey(name = "fk_uci_usuario"))
	private Usuario usuario;

	@ManyToOne(fetch = FetchType.LAZY) // Removido optional=false
	@JoinColumn(name = "id_coordenacao", referencedColumnName = "id_coordenacao", 
	            foreignKey = @ForeignKey(name = "fk_uci_coordenacao")) 
	private Coordenacao coordenacao; 

	@ManyToOne(fetch = FetchType.LAZY) // Removido optional=false
	@JoinColumn(name = "id_instituicao", referencedColumnName = "id_instituicao", 
	            foreignKey = @ForeignKey(name = "fk_uci_instituicao"))
	private Instituicao instituicao; 

	@Column(name = "prioridade")
	private Integer prioridade; 
}

