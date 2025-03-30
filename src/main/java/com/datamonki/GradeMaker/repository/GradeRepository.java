package com.datamonki.GradeMaker.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.datamonki.GradeMaker.model.Grade;

@Repository
public interface GradeRepository extends JpaRepository<Grade, Integer> {

}
