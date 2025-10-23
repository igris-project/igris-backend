package com.datamonki.igris.academico.service;

import java.util.List;

import com.datamonki.igris.academico.dto.TurmaDto;
import com.datamonki.igris.academico.model.Turma;

public interface TurmaService {

	// Criar turma
	Turma save(TurmaDto turmaDto);

	Turma saveComIdInstituicao(TurmaDto turmaDto, Integer idInstituicao);

	// Listar todas as turmas
	List<Turma> getAll();

	// Listar turma por id
	Turma getById(Integer idTurma);

	// Atualizar turma
	Turma update(Integer idTurma, TurmaDto turmaDto);

	// Deletar turma por id
	Turma deleteById(Integer idTurma);

	// Listar turmas por curso
	List<Turma> deleteAll();

	// Listar turmas por curso
	List<Turma> getByIdCurso(Integer idCurso);

	// Verificar se a turma está em uso
	List<Turma> deleteByIdCurso(Integer idCurso);

	List<Turma> getByIdTurno(Integer idTurno);

	List<Turma> getByIdCoordenacao(Integer idCoordenacao);

}