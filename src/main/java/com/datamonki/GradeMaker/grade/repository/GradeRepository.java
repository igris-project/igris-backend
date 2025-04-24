package com.datamonki.GradeMaker.grade.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.datamonki.GradeMaker.grade.model.Grade;

@Repository
public interface GradeRepository extends JpaRepository<Grade, Integer> {

}
