package com.datamonki.igris.common.feedback;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface FeedbackRepository extends JpaRepository<Feedback, Integer> {
    
    @Query(value = "SELECT * FROM feedback WHERE id_usuario = :idUsuario", nativeQuery = true)
    List<Feedback> findByUsuarioId(@Param("idUsuario") Long idUsuario);
}