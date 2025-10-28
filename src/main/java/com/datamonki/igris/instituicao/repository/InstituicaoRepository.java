package com.datamonki.igris.instituicao.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.datamonki.igris.instituicao.model.Instituicao; 


@Repository
public interface InstituicaoRepository extends JpaRepository<Instituicao, Integer>{

}
