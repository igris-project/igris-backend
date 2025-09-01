package com.datamonki.igris.academico.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.datamonki.igris.academico.model.Disponibilidade;

import jakarta.transaction.Transactional;

@Repository
public interface DisponibilidadeRepository extends JpaRepository<Disponibilidade, Integer> {
	@Query (value = "SELECT COUNT(*) FROM  disponibilidade WHERE id_usuario=:idUsuario", nativeQuery = true)
    Integer getNumDisponibilidadeUsuario(@Param("idUsuario") Integer idUsuario);


    @Query (value = "SELECT  CASE WHEN COUNT(*) >0 THEN true ELSE false END " +
            "FROM  disponibilidade WHERE id_usuario=:idUsuario", nativeQuery = true)
    Boolean verifyDisponibilidadeUsuario(@Param("idUsuario") Integer idUsuario);

    
    @Query(value = "SELECT CASE WHEN COUNT(*) > 0 THEN true ELSE false END " +
            "FROM disponibilidade " +
            "WHERE id_usuario = :idUsuario AND id_dia_semana = :idDiaSemana AND id_turno = :idTurno " +
            "AND semestre = :semestre AND ano = :ano AND id_instituicao = :idInstituicao", nativeQuery = true)
    Boolean verifyRepeticao(@Param("idUsuario") Integer idUsuario,
                     @Param("idDiaSemana") Integer idDiaSemana,
                     @Param("idTurno") Integer idTurno,
                     @Param("semestre") Integer semestre,
                     @Param("ano") Integer ano,
                     @Param("idInstituicao") Integer idInstituicao);


    @Query (value = "SELECT * FROM  disponibilidade WHERE id_usuario=:idUsuario", nativeQuery = true)
    List<Disponibilidade> findByIdUsuario(@Param("idUsuario") Integer idUsuario);


    @Query (value = "SELECT * FROM  disponibilidade WHERE id_usuario=:idUsuario AND semestre=:semestre AND ano=:ano", nativeQuery = true)
    List<Disponibilidade> findByIdUsuarioAnoSemestre(
                     @Param("idUsuario") Integer idUsuario, 
                     @Param("ano") Integer ano, 
                     @Param("semestre") Integer semestre);

    
    @Modifying
    @Transactional
    @Query (value = "DELETE FROM  disponibilidade WHERE id_usuario=:idUsuario", nativeQuery = true)
    void deleteByIdUsuario(@Param("idUsuario") Integer idUsuario);

    
    
    @Modifying
    @Transactional
    @Query (value = "DELETE FROM  disponibilidade WHERE id_usuario=:idUsuario AND semestre=:semestre AND ano=:ano", nativeQuery = true)
    void deleteByIdUsuarioAnoSem(@Param("idUsuario") Integer idUsuario, @Param("ano") Integer ano, @Param("semestre") Integer semestre);

    
    
    @Query(value = "SELECT d.id_usuario, d.id_dia_semana, d.id_turno, d.semestre, d.ano " +
        "FROM disponibilidade d " +
        "WHERE d.id_usuario =:idUsuario", nativeQuery = true)
    List<Object[]> findDisponibilidadeByUsuarioId(@Param("idUsuario") Integer idUsuario);
    
    
    @Query(value = "SELECT d.id_usuario, d.id_dia_semana, d.id_turno, d.semestre, d.ano " +
            "FROM disponibilidade d " +
            "WHERE d.id_usuario =:idUsuario AND d.ano=:ano AND d.semestre=:semestre", nativeQuery = true)
    List<Disponibilidade> findDisponibilidadeByUsuarioIdAnoSemestre(@Param("idUsuario") Integer idUsuario,
    		@Param("ano") Integer ano, @Param("semestre") Integer semestre);

    
    @Query(value = "SELECT d.id_usuario, d.id_dia_semana, d.id_turno, d.semestre, d.ano " +
            "FROM disponibilidade d " +
            "WHERE d.id_usuario = :idUsuario " +
            "AND d.ano = :ano " +
            "AND d.semestre = :semestre " +
            "AND d.id_instituicao = :idInstituicao", nativeQuery = true)
    List<Disponibilidade> findDisponibilidadeByUsuarioIdAnoSemestreInstituicao(
            @Param("idUsuario") Integer idUsuario,
            @Param("ano") Integer ano,
            @Param("semestre") Integer semestre,
            @Param("idInstituicao") Integer idInstituicao);


//     @Query(value = "SELECT d.id_usuario, d.id_dia_semana, d.id_turno, d.semestre, d.ano " +
//             "FROM disponibilidade d " +
//             "WHERE d.ano = :ano " +
//             "AND d.semestre = :semestre " +
//             "AND d.id_instituicao = :idInstituicao", nativeQuery = true)
//     List<Disponibilidade> findDisponibilidadeByAnoSemestreInstituicao(
//             @Param("ano") Integer ano,
//             @Param("semestre") Integer semestre,
//             @Param("idInstituicao") Integer idInstituicao);


    @Query(value = "SELECT d.id_disponibilidade, d.id_usuario, d.id_dia_semana, d.id_turno, d.semestre, d.ano, d.id_instituicao " +
            "FROM disponibilidade d " +
            "WHERE d.ano = :ano " +
            "AND d.semestre = :semestre " +
            "AND d.id_instituicao = :idInstituicao", nativeQuery = true)
    List<Disponibilidade> findDisponibilidadeByAnoSemestreInstituicao(
            @Param("ano") Integer ano,
            @Param("semestre") Integer semestre,
            @Param("idInstituicao") Integer idInstituicao);
    
    
    @Query(value = """
    	    SELECT d.*
    	    FROM disponibilidade d
    	    JOIN coordenacao_vinculo cv
    	      ON cv.id_usuario = d.id_usuario
    	     AND cv.id_instituicao = d.id_instituicao
    	    WHERE d.ano = :ano
    	      AND d.semestre = :semestre
    	      AND d.id_instituicao = :idInstituicao
    	      AND cv.id_coordenacao = :idCoordenacao
    	    """, nativeQuery = true)
    	List<Disponibilidade> findDisponibilidadeByAnoSemestreInstituicaoCoordenacao(
    	        @Param("ano") Integer ano,
    	        @Param("semestre") Integer semestre,
    	        @Param("idInstituicao") Integer idInstituicao,
    	        @Param("idCoordenacao") Integer idCoordenacao);

    
    
    
}
