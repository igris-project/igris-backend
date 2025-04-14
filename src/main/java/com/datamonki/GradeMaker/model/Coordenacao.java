package com.datamonki.GradeMaker.model;

import java.util.List;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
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
@Table(name = "coordenacao")
public class Coordenacao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_coordenacao")
    private Integer idCoordenacao;
    
    @Column(name ="nome")
    private String nome;
    
    @Column(name = "ativo")
    private Boolean ativo;

    @ManyToOne
    @JoinColumn(name = "id_instituicao", referencedColumnName = "id")
    private Instituicao instituicao;
    	
    
    /*
     * 
    @OneToMany(mappedBy = "coordenacao")
    private List<Usuario> usuariosCoordenadores;
     * */
    
    @OneToMany(mappedBy = "coordenacao")
    private List<Curso> cursos;
}
