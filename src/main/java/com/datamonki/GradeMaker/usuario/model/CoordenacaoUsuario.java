package com.datamonki.GradeMaker.usuario.model;

import com.datamonki.GradeMaker.instituicao.model.Coordenacao;
import com.datamonki.GradeMaker.instituicao.model.Instituicao;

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
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "coordenacao_usuario")
public class CoordenacaoUsuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Relacionamento com o usuário
    @ManyToOne
    @JoinColumn(name = "usuario_email", referencedColumnName = "email")
    private Usuario usuario;

    // Relacionamento com a coordenação
    @ManyToOne
    @JoinColumn(name = "id_coordenacao")
    private Coordenacao coordenacao;

    // Relacionamento com a instituição
    @ManyToOne
    @JoinColumn(name = "id_instituicao")
    private Instituicao instituicao;
}
