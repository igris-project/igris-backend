package com.datamonki.igris.usuario.service;

import java.util.List;

import com.datamonki.igris.usuario.dto.UsuarioDisciplinaDto;
import com.datamonki.igris.usuario.model.UsuarioDisciplina;

public interface UsuarioDisciplinaService {

    /**
     * Cria um vínculo usuário-disciplina (Coordenador/Admin).
     * @param dto DTO com idUsuario (Long) e idDisciplina (Integer).
     * @return O vínculo criado.
     */
    UsuarioDisciplina createVinculo(UsuarioDisciplinaDto dto);

    /**
     * Cria um vínculo para o professor logado (Professor).
     * @param dto DTO com idUsuario (Long - será do logado) e idDisciplina (Integer).
     * @return O vínculo criado.
     */
    UsuarioDisciplina createVinculoByProfessorLogado(UsuarioDisciplinaDto dto);

    /**
     * Cria/Atualiza todos os vínculos para o professor logado (Professor).
     * Remove os vínculos antigos e salva os novos.
     * @param dtos Lista de DTOs com idUsuario (Long - será do logado) e idDisciplina (Integer).
     * @return A lista de vínculos criados.
     */
    List<UsuarioDisciplina> createAllVinculosByProfessorLogado(List<UsuarioDisciplinaDto> dtos);

    /**
     * Cria/Atualiza todos os vínculos para um usuário (Coordenador/Admin).
     * Remove os vínculos antigos do usuário e salva os novos.
     * Todos os DTOs na lista DEVEM ser do mesmo usuário.
     * @param dtos Lista de DTOs com idUsuario (Long) e idDisciplina (Integer).
     * @return A lista de vínculos criados.
     */
    List<UsuarioDisciplina> createAllVinculosByCoordenador(List<UsuarioDisciplinaDto> dtos);

    /**
     * Lista todos os vínculos usuário-disciplina.
     * @return Lista de vínculos.
     */
    List<UsuarioDisciplina> getAllVinculos();

    /**
     * Busca um vínculo pelo seu ID.
     * @param id ID do vínculo.
     * @return O vínculo encontrado.
     */
    UsuarioDisciplina getVinculoById(Integer id);

    /**
     * Busca todos os vínculos de um usuário específico.
     * @param idUsuario ID do usuário (Long).
     * @return Lista de vínculos.
     */
    List<UsuarioDisciplina> getVinculosByUsuarioId(Long idUsuario);

    /**
     * Deleta todos os vínculos (Admin).
     * @return Lista de vínculos deletados.
     */
    List<UsuarioDisciplina> deleteAllVinculos();

    /**
     * Deleta um vínculo pelo seu ID.
     * @param id ID do vínculo.
     * @return O vínculo deletado.
     */
    UsuarioDisciplina deleteVinculoById(Integer id);

    /**
     * Deleta todos os vínculos de um usuário específico.
     * @param idUsuario ID do usuário (Long).
     * @return Lista de vínculos deletados.
     */
    List<UsuarioDisciplina> deleteVinculosByUsuarioId(Long idUsuario);

    /**
     * Deleta todos os vínculos de uma disciplina específica.
     * @param idDisciplina ID da disciplina.
     * @return Lista de vínculos deletados.
     */
    List<UsuarioDisciplina> deleteVinculosByDisciplinaId(Integer idDisciplina);

    /**
     * Deleta um vínculo específico entre um usuário e uma disciplina.
     * @param idUsuario ID do usuário (Long).
     * @param idDisciplina ID da disciplina (Integer).
     */
    void deleteVinculoByUsuarioIdAndDisciplinaId(Long idUsuario, Integer idDisciplina);

}