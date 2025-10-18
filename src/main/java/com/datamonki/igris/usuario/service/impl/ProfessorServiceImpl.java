package com.datamonki.igris.usuario.service.impl;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.datamonki.igris.academico.model.DiaSemana;
import com.datamonki.igris.academico.model.Disciplina;
import com.datamonki.igris.academico.model.Disponibilidade;
import com.datamonki.igris.academico.model.Turno;
import com.datamonki.igris.common.exception.IdNotFoundException;
import com.datamonki.igris.instituicao.repository.InstituicaoRepository;
import com.datamonki.igris.security.AuthController;
import com.datamonki.igris.usuario.dto.UsuarioOverViewDto;
import com.datamonki.igris.usuario.dto.UsuarioProfessorCompletoDto;
import com.datamonki.igris.usuario.model.PerfilEnum;
import com.datamonki.igris.usuario.model.Usuario;
import com.datamonki.igris.usuario.repository.UsuarioPerfilRepository;
import com.datamonki.igris.usuario.repository.UsuarioRepository;
import com.datamonki.igris.usuario.service.ProfessorService;

import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;

@Service
public class ProfessorServiceImpl implements ProfessorService {
	@Autowired
	private UsuarioRepository usuarioRepository;

	@Autowired
	private UsuarioPerfilRepository usuarioPerfilRepository;

	@Autowired
	private InstituicaoRepository instituicaoRepository;

	@Override
	public List<UsuarioOverViewDto> getAllUsuariosProfessor(Integer idInstituicao) {
		// Usuario usuarioLogado = AuthController.getAuthenticatedUser();
		List<UsuarioOverViewDto> usuarios = usuarioRepository
				.findByPerfilNomeAndInstituicaoId(PerfilEnum.ACESSO_PROFESSOR.getNome(), idInstituicao).stream()
				.map(usuario -> new UsuarioOverViewDto(usuario)).collect(Collectors.toList());

		return usuarios;
	}

	@Override
	public List<UsuarioOverViewDto> getAllUsuariosProfessorInativo(Integer idInstituicao) {
		List<UsuarioOverViewDto> usuarios = usuarioPerfilRepository
				.findUsuariosInativosPorInstituicaoEPerfil(PerfilEnum.ACESSO_PROFESSOR.getNome(), idInstituicao)
				.stream().map(usuario -> new UsuarioOverViewDto(usuario)).collect(Collectors.toList());
		return usuarios;
	}

	@Override
	public UsuarioProfessorCompletoDto getUsuarioProfessorCompleto(Integer idUsuario, Integer idInstituicao) {

		List<Object[]> rows = usuarioRepository.findUsuarioProfessorCompleto(idUsuario, idInstituicao);

		if (rows.isEmpty()) {
			throw new EntityNotFoundException(
					"Usuário não encontrado ou não possui perfil de professor nessa instituição.");
		}

		Object[] first = rows.get(0);
		Integer id = ((Number) first[0]).intValue();
		String nome = (String) first[1];
		String email = (String) first[2];

		// Usa Map para evitar duplicatas
		Map<Integer, Disciplina> disciplinas = new LinkedHashMap<>();
		Map<Integer, Disponibilidade> disponibilidades = new LinkedHashMap<>();

		for (Object[] row : rows) {
			// Disponibilidade
			if (row[3] != null) {
				Integer idDisp = ((Number) row[3]).intValue();
				if (!disponibilidades.containsKey(idDisp)) {
					Disponibilidade disp = new Disponibilidade();
					disp.setIdDisponibilidade(idDisp);
					disp.setAno((Integer) row[4]);
					disp.setSemestre((Integer) row[5]);

					// DiaSemana
					if (row[6] != null) {
						DiaSemana dia = new DiaSemana();
						dia.setIdDiaSemana(((Number) row[6]).intValue());
						dia.setDescricao((String) row[7]);
						disp.setDiaSemana(dia);
					}

					// Turno
					if (row[8] != null) {
						Turno turno = new Turno();
						turno.setIdTurno(((Number) row[8]).intValue());
						turno.setDescricao((String) row[9]);
						disp.setTurno(turno);
					}

					disponibilidades.put(idDisp, disp);
				}
			}

			// Disciplina
			if (row[10] != null) {
				Integer idDisc = ((Number) row[10]).intValue();
				if (!disciplinas.containsKey(idDisc)) {
					Disciplina disc = new Disciplina();
					disc.setIdDisciplina(idDisc);
					disc.setNome((String) row[11]);
					disciplinas.put(idDisc, disc);
				}
			}
		}

		return new UsuarioProfessorCompletoDto(id, email, nome, new ArrayList<>(disponibilidades.values()),
				new ArrayList<>(disciplinas.values()));
	}

	@Transactional
	public Void atualizarStatusProfessor(String login, Integer idInstituicao, Boolean status) {
		if (!usuarioRepository.existsByLogin(login)) {
			throw new IdNotFoundException(
					"Não foi possível encontrar usuario  com o login '" + login + "', verifique e tente novamente");
		}
		if (!instituicaoRepository.existsById(idInstituicao)) {
			throw new IdNotFoundException("Não foi possível encontrar instituicao com o id '" + idInstituicao
					+ "', verifique e tente novamente");
		}

		int linhas = usuarioPerfilRepository.atualizarStatusPerfil(login, PerfilEnum.ACESSO_PROFESSOR.getNome(),
				idInstituicao, status);

		if (linhas == 0) {
			// Não havia vínculo (login, perfil, instituição)
			throw new IdNotFoundException("Vínculo (usuário/perfil/instituição) não encontrado para atualização.");
		}

		return null;
	}

}
