package com.datamonki.igris.academico.service;

import java.util.List;

import com.datamonki.igris.academico.dto.DisponibilidadeDto;
import com.datamonki.igris.academico.dto.DisponibilidadeLimitadaDto;
import com.datamonki.igris.academico.model.Disponibilidade;

/**
 * Interface Service para operações relacionadas à Disponibilidade de professores.
 * Define o contrato para criação, consulta e exclusão de registros de disponibilidade.
 */
public interface DisponibilidadeService {

    /**
     * Cria um único registro de disponibilidade para o professor atualmente autenticado.
     * Utiliza o contexto de segurança para obter o ID do professor e da instituição.
     * @param disponibilidadeDto DTO contendo turno, dia da semana, semestre e ano.
     * @return A entidade Disponibilidade criada e salva.
     */
    Disponibilidade createDisponibilidadeProfessor(DisponibilidadeLimitadaDto disponibilidadeDto);

    /**
     * Cria ou atualiza todos os registros de disponibilidade para o professor autenticado
     * para um determinado ano e semestre. Registros anteriores do mesmo período são removidos.
     * @param disponibilidadesDto Lista de DTOs contendo turno, dia da semana, semestre e ano.
     * Todos os DTOs devem pertencer ao mesmo ano e semestre.
     * @return A lista de entidades Disponibilidade criadas/atualizadas.
     */
    List<Disponibilidade> createAllDisponibilidadesProfessor(List<DisponibilidadeLimitadaDto> disponibilidadesDto);

    /**
     * Cria um único registro de disponibilidade (geralmente por um Coordenador ou Admin).
     * O ID do professor e da instituição são obtidos do contexto de segurança ou passados explicitamente.
     * @param disponibilidadeDto DTO contendo idUsuario (Long), turno, dia da semana, semestre e ano.
     * @return A entidade Disponibilidade criada e salva.
     */
    Disponibilidade createDisponibilidadeCoordenador(DisponibilidadeDto disponibilidadeDto);

    /**
     * Cria ou atualiza todos os registros de disponibilidade para um professor específico
     * para um determinado ano e semestre.
     * Registros anteriores do mesmo professor/período são removidos.
     * @param disponibilidadesDto Lista de DTOs contendo idUsuario (Long), turno, dia da semana, semestre e ano.
     * Todos os DTOs devem pertencer ao mesmo usuário, ano e semestre.
     * @return A lista de entidades Disponibilidade criadas/atualizadas.
     */
    List<Disponibilidade> createAllDisponibilidadesCoordenador(List<DisponibilidadeDto> disponibilidadesDto);

    /**
     * Lista todas as disponibilidades de um usuário específico para um determinado ano, semestre e instituição.
     * @param idUsuario ID do usuário (Long).
     * @param semestre Semestre desejado (1 ou 2).
     * @param ano Ano desejado.
     * @param idInstituicao ID da instituição.
     * @return Lista de Disponibilidade encontradas.
     */
    List<Disponibilidade> getAllByUsuarioIdAnoSemestreInstituicao(Long idUsuario, Integer semestre, Integer ano,
            Integer idInstituicao);

    /**
     * Lista todas as disponibilidades registradas para um determinado ano, semestre e instituição.
     * @param semestre Semestre desejado (1 ou 2).
     * @param ano Ano desejado.
     * @param idInstituicao ID da instituição.
     * @return Lista de Disponibilidade encontradas.
     */
    List<Disponibilidade> getAllByAnoSemestreInstituicao(Integer semestre, Integer ano, Integer idInstituicao);

    /**
     * Lista todas as disponibilidades para um ano, semestre e instituição, filtrando pelos
     * professores vinculados a uma coordenação específica.
     * @param semestre Semestre desejado (1 ou 2).
     * @param ano Ano desejado.
     * @param idInstituicao ID da instituição.
     * @param idCoordenacao ID da coordenação.
     * @return Lista de Disponibilidade encontradas.
     */
    List<Disponibilidade> getAllByAnoSemestreInstituicaoCoordenacao(Integer semestre, Integer ano,
            Integer idInstituicao, Integer idCoordenacao);

    /**
     * Lista absolutamente todas as disponibilidades registradas no sistema (acesso geralmente restrito ao Admin).
     * @return Lista de todas as Disponibilidade.
     */
    List<Disponibilidade> getAllDisponibilidades();

    /**
     * Lista todas as disponibilidades registradas para um usuário específico, independente do período ou instituição.
     * @param idUsuario ID do usuário (Long).
     * @return Lista de Disponibilidade encontradas.
     */
    List<Disponibilidade> getDisponibilidadesByUsuarioId(Long idUsuario);

    /**
     * Deleta todas as disponibilidades registradas para um usuário específico, independente do período ou instituição.
     * @param idUsuario ID do usuário (Long).
     * @return Lista das Disponibilidade que foram deletadas (pode ser vazia).
     */
    List<Disponibilidade> deleteDisponibilidadesByUsuarioId(Long idUsuario);

    /**
     * Deleta todas as disponibilidades registradas para um usuário específico em um determinado ano e semestre.
     * @param idUsuario ID do usuário (Long).
     * @param semestre Semestre (1 ou 2).
     * @param ano Ano.
     * @return Lista das Disponibilidade que foram deletadas (pode ser vazia).
     */
    List<Disponibilidade> deleteDisponibilidadesByUsuarioIdAnoSemestre(Long idUsuario, Integer semestre, Integer ano);

    /**
     * Deleta absolutamente todas as disponibilidades do sistema (acesso geralmente restrito ao Admin).
     * @return Lista de todas as Disponibilidade que foram deletadas.
     */
    List<Disponibilidade> deleteAllDisponibilidades();
}
