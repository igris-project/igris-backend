package com.datamonki.igris.grade.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.datamonki.igris.grade.model.Grade;

@Repository
public interface GradeRepository extends JpaRepository<Grade, String>{
	
}
