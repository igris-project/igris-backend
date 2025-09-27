package com.datamonki.igris.usuario.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.datamonki.igris.usuario.model.Usuario;
import com.datamonki.igris.usuario.model.UsuarioDisciplina;

@Repository
public interface UsuarioDisciplinaRepository extends JpaRepository<UsuarioDisciplina, Integer> {

    // Buscar todas as disciplinas associadas a um usuário (pela entidade Usuario)
    List<UsuarioDisciplina> findByUsuario(Usuario usuario);

    // Buscar todas as disciplinas associadas a um usuário pelo id do usuário
    List<UsuarioDisciplina> findByUsuarioIdUsuario(Integer idUsuario);

    // Buscar todas as relações pelo id da disciplina
    List<UsuarioDisciplina> findByDisciplinaIdDisciplina(Integer idDisciplina);

    @Query(value = """
                SELECT DISTINCT ud.* FROM usuario_disciplina ud
                JOIN coordenacao_vinculo cv ON ud.id_usuario = cv.id_usuario
                WHERE cv.id_coordenacao IN :idsCoordenacao
                AND cv.id_instituicao = :idInstituicao
            """, nativeQuery = true)
    List<UsuarioDisciplina> findByCoordenacoesAndInstituicao(@Param("idsCoordenacao") List<Integer> idsCoordenacao,
            @Param("idInstituicao") Integer idInstituicao);
}
