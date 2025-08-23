package com.datamonki.igris.common.feedback;

import java.sql.Timestamp;
import java.util.List;

import com.datamonki.igris.usuario.model.Usuario;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "feedback")
@Entity
public class Feedback {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_feedback")
    private Integer idFeedback;
    
    @Column(name = "descricao")
    private String descricao;
    
    @Column(name = "data_criacao")
    private Timestamp dataCriacao;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_usuario", nullable = false)
    private Usuario usuario;
    
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "feedback_categoria",
        joinColumns = @JoinColumn(name = "id_feedback"),
        inverseJoinColumns = @JoinColumn(name = "id_categoria")
    )
    private List<CategoriaFeedback> categorias;
    
    @PrePersist
    protected void onCreate() {
        dataCriacao = new Timestamp(System.currentTimeMillis());
    }
}