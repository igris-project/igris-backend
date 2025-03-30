package com.datamonki.GradeMaker.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.datamonki.GradeMaker.model.Turno;

@Repository
public interface TurnoRepository extends JpaRepository<Turno, Integer> {

}
