package com.datamonki.GradeMaker.instituicao.repository;




import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.datamonki.GradeMaker.instituicao.model.Config;



@Repository
public interface ConfigRepository extends JpaRepository<Config, Integer> {

}
