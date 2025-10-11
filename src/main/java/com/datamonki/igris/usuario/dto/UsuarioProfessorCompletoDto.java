package com.datamonki.igris.usuario.dto;

import java.util.List;

import com.datamonki.igris.academico.model.Disciplina;
import com.datamonki.igris.academico.model.Disponibilidade;

public record UsuarioProfessorCompletoDto(Integer idUsuario, String email, String nome,
		List<Disponibilidade> disponibilidades, List<Disciplina> disciplinas, usuarioCoordenadorDto coordenador) {

}
