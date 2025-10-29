package com.datamonki.igris.academico.service;

import java.util.List;

import com.datamonki.igris.academico.dto.CursoDto;
import com.datamonki.igris.academico.model.Curso;

public interface CursoService {

    /**
     * Cria um novo curso.
     * @param cursoDto DTO com os dados do curso.
     * @return A entidade Curso salva.
     */
    Curso createCurso(CursoDto cursoDto);

    /**
     * Lista todos os cursos cadastrados.
     * @return Lista de entidades Curso.
     */
    List<Curso> getAllCursos();

    /**
     * Busca um curso específico pelo ID.
     * @param idCurso O ID do curso.
     * @return A entidade Curso encontrada.
     * @throws IdNotFoundException Se o curso não for encontrado.
     */
    Curso getCursoById(Integer idCurso);

    /**
     * Atualiza um curso existente.
     * @param idCurso O ID do curso a ser atualizado.
     * @param cursoDto DTO com os novos dados.
     * @return A entidade Curso atualizada.
     */
    Curso updateCurso(Integer idCurso, CursoDto cursoDto);

    /**
     * Deleta um curso pelo ID.
     * @param idCurso O ID do curso a ser deletado.
     * @return A entidade Curso que foi deletada.
     */
    Curso deleteCursoById(Integer idCurso);

    /**
     * Deleta todos os cursos.
     * @return Lista dos cursos que foram deletados.
     */
    List<Curso> deleteAllCursos();

    /**
     * Lista cursos filtrando por ID da instituição.
     * @param idInstituicao ID da instituição.
     * @return Lista de Cursos da instituição.
     */
    List<Curso> getByIdInstituicao(Integer idInstituicao);

    /**
     * Lista cursos filtrando por ID da coordenação e ID da instituição.
     * @param idCoordenacao ID da coordenação.
     * @param idInstituicao ID da instituição.
     * @return Lista de Cursos da coordenação e instituição.
     */
    List<Curso> getByIdInstituicaoCoordenacao(Integer idCoordenacao, Integer idInstituicao);
}