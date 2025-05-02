package com.datamonki.GradeMaker.instituicao.model;

import com.datamonki.GradeMaker.academico.model.Curso;
import com.datamonki.GradeMaker.usuario.model.Usuario;

import jakarta.persistence.*;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Table(name = "coordenador_curso_instituicao")
public class CoordenadorCursoInstituicao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "id_coordenacao", referencedColumnName = "id_coordenacao")
    private Coordenacao coordenacao;

    @ManyToOne
    @JoinColumn(name = "id_curso", referencedColumnName = "id")
    private Curso curso;

    @ManyToOne
    @JoinColumn(name = "id_instituicao", referencedColumnName = "id")
    private Instituicao instituicao;

    @ManyToOne
    @JoinColumn(name = "id_usuario", referencedColumnName = "id", nullable = false)
    private Usuario usuarioCoordenador;
    
    
    @Column(name = "ativo")
    private Boolean ativo;
}
