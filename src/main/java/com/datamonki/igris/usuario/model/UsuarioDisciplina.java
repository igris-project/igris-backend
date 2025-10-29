package com.datamonki.igris.usuario.model; 

import com.datamonki.igris.academico.model.Disciplina;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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
@Table(name="usuario_disciplina")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class UsuarioDisciplina {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id_usuario_disciplina")
	private Integer idUsuarioDisciplina;
	
	@ManyToOne
	@JoinColumn(name="id_usuario", nullable = false)
	private Usuario usuario;

	@ManyToOne
	@JoinColumn(name="id_disciplina", nullable = false)	
	private Disciplina disciplina;

}
