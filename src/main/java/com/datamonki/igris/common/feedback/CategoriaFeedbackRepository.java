package com.datamonki.igris.common.feedback;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CategoriaFeedbackRepository extends JpaRepository<CategoriaFeedback, Integer> {
}