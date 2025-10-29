package com.datamonki.igris.academico.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.datamonki.igris.academico.model.Disciplina;

@Repository
public interface DisciplinaRepository extends JpaRepository<Disciplina, Integer> {
	
	@Query("""
			    SELECT d
			    FROM Disciplina d
			    JOIN UsuarioDisciplina ud ON ud.disciplina.id = d.id
			    WHERE ud.usuario.id = :idUsuario
			""")
	List<Disciplina> findAllByUsuarioId(@Param("idUsuario") Integer idUsuario);


}
