package com.datamonki.igris.usuario.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.datamonki.igris.usuario.model.Usuario;
import com.datamonki.igris.usuario.model.UsuarioDisciplina;

/**
 * Repositório para operações CRUD na entidade de associação UsuarioDisciplina.
 */
@Repository
public interface UsuarioDisciplinaRepository extends JpaRepository<UsuarioDisciplina, Integer> {

    /**
     * Busca todas as associações UsuarioDisciplina pelo ID do usuário.
     * @param idUsuario ID do usuário (Long, consistente com BIGSERIAL).
     * @return Lista de UsuarioDisciplina.
     */
    List<UsuarioDisciplina> findByUsuarioIdUsuario(Long idUsuario);

    /**
     * Busca todas as associações UsuarioDisciplina pelo ID da disciplina.
     * @param idDisciplina ID da disciplina (Integer, consistente com SERIAL).
     * @return Lista de UsuarioDisciplina.
     */
    List<UsuarioDisciplina> findByDisciplinaIdDisciplina(Integer idDisciplina);

    /**
     * Busca uma associação específica entre um usuário e uma disciplina.
     * Usado para verificar duplicidade antes de criar e para deletar um vínculo específico.
     * @param idUsuario ID do usuário (Long).
     * @param idDisciplina ID da disciplina (Integer).
     * @return Optional contendo o vínculo se encontrado.
     */
    Optional<UsuarioDisciplina> findByUsuarioIdUsuarioAndDisciplinaIdDisciplina(Long idUsuario, Integer idDisciplina);

    /**
     * Busca todas as associações UsuarioDisciplina de professores vinculados
     * a uma coordenação específica dentro de uma instituição.
     * @param idCoordenacao ID da Coordenação.
     * @param idInstituicao ID da Instituição.
     * @return Lista de UsuarioDisciplina.
     */
    @Query(value = """
                SELECT DISTINCT ud.* FROM usuario_disciplina ud
                JOIN usuario u ON ud.id_usuario = u.id_usuario /* Junta com usuario para garantir que existe */
                JOIN coordenacao_vinculo cv ON u.id_usuario = cv.id_usuario /* Junta com vinculo */
                WHERE cv.id_coordenacao = :idCoordenacao
                  AND cv.id_instituicao = :idInstituicao
            """, nativeQuery = true)
    List<UsuarioDisciplina> findByCoordenacaoAndInstituicao(@Param("idCoordenacao") Integer idCoordenacao,
            @Param("idInstituicao") Integer idInstituicao);

        /**
         * Deleta a associação entre um usuário e uma disciplina específica.
         * Usado para remover um vínculo específico sem afetar outros vínculos do mesmo usuário.
         * @param idUsuario ID do usuário (Long).
         * @param idDisciplina ID da disciplina (Integer).
         */
        void deleteByUsuarioIdUsuarioAndDisciplinaIdDisciplina(Long idUsuario, Integer idDisciplina);

}

