package com.datamonki.GradeMaker.academico.repository;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.datamonki.GradeMaker.academico.model.InstituicaoConfig;




@Repository
public interface InstituicaoConfigRepository extends JpaRepository<InstituicaoConfig, Integer>{
	
}
