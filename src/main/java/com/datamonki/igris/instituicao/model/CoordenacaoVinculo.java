package com.datamonki.igris.instituicao.model;

import com.datamonki.igris.usuario.model.Usuario;
import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Entity
@Table(name = "coordenacao_vinculo", uniqueConstraints = { @UniqueConstraint(name = "uq_uci", columnNames = {
		"id_usuario", "id_coordenacao", "id_instituicao" }) }, indexes = {
				@Index(name = "idx_cv_usuario", columnList = "id_usuario"),
				@Index(name = "idx_cv_coordenacao", columnList = "id_coordenacao"),
				@Index(name = "idx_cv_instituicao", columnList = "id_instituicao") })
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

	@NotNull
	@ManyToOne(optional = false, fetch = FetchType.LAZY)
	@JoinColumn(name = "id_usuario", referencedColumnName = "id_usuario", nullable = false, foreignKey = @ForeignKey(name = "fk_uci_usuario"))
	private Usuario usuario;

	@NotNull
	@ManyToOne(optional = false, fetch = FetchType.LAZY)
	@JoinColumn(name = "id_coordenacao", referencedColumnName = "id_coordenacao", nullable = false, foreignKey = @ForeignKey(name = "fk_uci_coordenacao"))
	private Coordenacao coordenacao;

	@NotNull
	@ManyToOne(optional = false, fetch = FetchType.LAZY)
	@JoinColumn(name = "id_instituicao", referencedColumnName = "id_instituicao", nullable = false, foreignKey = @ForeignKey(name = "fk_uci_instituicao"))
	private Instituicao instituicao;

	@NotNull
	@Min(1)
	@Column(name = "prioridade", nullable = false)
	private Integer prioridade = 1;
}
