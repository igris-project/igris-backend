package com.datamonki.igris.usuario.dto;

import java.util.List;

import com.datamonki.igris.academico.model.Disciplina;
import com.datamonki.igris.academico.model.Disponibilidade;

/**
 * DTO que agrupa informações completas de um professor para exibição,
 * incluindo dados básicos, disponibilidades e disciplinas de preferência.
 */
public record UsuarioProfessorCompletoDto(Long idUsuario, String email, String nome, String apelido,
		List<Disponibilidade> disponibilidades, List<Disciplina> disciplinas) {

}

