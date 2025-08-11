package com.datamonki.igris.common.feedback;

import java.sql.Timestamp;

import com.datamonki.igris.usuario.model.Usuario;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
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
    
    @Column(name = "id_instituicao")
    private Integer idInstituicao;
    
    @Column(name = "mensagem")
    private String mensagem;
    
    @Column(name = "tipo")
    private String tipo;
    
    @Column(name = "data_criacao")
    private Timestamp dataCriacao; 

    @Column(name = "id_usuario")
    private Usuario usuario;

}
