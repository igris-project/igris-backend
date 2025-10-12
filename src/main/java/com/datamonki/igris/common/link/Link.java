package com.datamonki.igris.common.link;

import java.sql.Timestamp;

import org.hibernate.annotations.ManyToAny;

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
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "link")
public class Link {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id_link")
	private Integer idLink;

	@Column(name = "descricao", columnDefinition = "TEXT")
	private String descricao;

	@Column(name = "url", columnDefinition = "TEXT")
	private String url;

	@Column(name = "data_criacao")
	private Timestamp dataCriacao;

	@Column(name = "token", columnDefinition = "TEXT")
	private String token;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "id_usuario", referencedColumnName = "id_usuario")
	private Usuario usuario;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "id_tipo_link", referencedColumnName = "id_tipo_link")
	private TipoLink tipoLink;

}
