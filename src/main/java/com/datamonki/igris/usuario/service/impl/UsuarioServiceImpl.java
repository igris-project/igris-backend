package com.datamonki.igris.usuario.service.impl;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.datamonki.igris.academico.model.DiaSemana;
import com.datamonki.igris.academico.model.Disciplina;
import com.datamonki.igris.academico.model.Disponibilidade;
import com.datamonki.igris.academico.model.Turno;
import com.datamonki.igris.common.exception.IdNotFoundException;
import com.datamonki.igris.common.exception.ValidationException;
import com.datamonki.igris.common.infra.Util;
import com.datamonki.igris.common.link.InformacoesTokenDto;
import com.datamonki.igris.common.link.TipoLink;
import com.datamonki.igris.common.notification.model.EmailRecuperacao;
import com.datamonki.igris.common.notification.service.EnviarEmailService;
import com.datamonki.igris.common.notification.service.GeradorDeLinkService;
import com.datamonki.igris.instituicao.model.Coordenacao;
import com.datamonki.igris.instituicao.model.CoordenacaoVinculo;
import com.datamonki.igris.instituicao.model.Instituicao;
import com.datamonki.igris.instituicao.repository.CoordenacaoRepository;
import com.datamonki.igris.instituicao.repository.CoordenacaoVinculoRepository;
import com.datamonki.igris.instituicao.repository.InstituicaoRepository;
import com.datamonki.igris.security.CustomUserDetailService;
import com.datamonki.igris.usuario.dto.SenhaDto;
import com.datamonki.igris.usuario.dto.UsuarioComEmailDto;
import com.datamonki.igris.usuario.dto.UsuarioDto;
import com.datamonki.igris.usuario.dto.UsuarioOverViewDto;
import com.datamonki.igris.usuario.dto.UsuarioProfessorCompletoDto;
import com.datamonki.igris.usuario.dto.UsuarioSecurityDto;
import com.datamonki.igris.usuario.dto.UsuarioTrocaSenhaDto;
import com.datamonki.igris.usuario.model.Perfil;
import com.datamonki.igris.usuario.model.PerfilEnum;
import com.datamonki.igris.usuario.model.Usuario;
import com.datamonki.igris.usuario.model.UsuarioPerfil;
import com.datamonki.igris.usuario.repository.PerfilRepository;
import com.datamonki.igris.usuario.repository.UsuarioPerfilRepository;
import com.datamonki.igris.usuario.repository.UsuarioRepository;
import com.datamonki.igris.usuario.service.UsuarioService;

import jakarta.mail.MessagingException;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;

@Service
public class UsuarioServiceImpl implements UsuarioService {
	@Autowired
	private UsuarioRepository usuarioRepository;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@Autowired
	private EnviarEmailService emailService;

	@Autowired
	private GeradorDeLinkService geradorDeLinkService;

	@Autowired
	private UsuarioPerfilRepository usuarioPerfilRepository;
	@Autowired
	private PerfilRepository perfilRepository;

	@Autowired
	private InstituicaoRepository instituicaoRepository;

	@Autowired
	private CoordenacaoRepository coordenacaoRepository;

	@Autowired
	private CoordenacaoVinculoRepository coordenacaoVinculoRepository;

	private void verificarUsuario(Object usuarioDto) {
		List<String> messages = new ArrayList<>();

		if (usuarioDto instanceof UsuarioDto dto) {

			// LOGIN
			if (dto.login() == null || dto.login().isBlank()) {
				messages.add("O campo login está vazio");
			} else {
				if (!Util.validarString(dto.login())) {
					messages.add("Login contendo caracteres especiais ou espaços vazios");
				}
				if (usuarioRepository.findByLogin(dto.login()).isPresent()) {
					messages.add("Login já cadastrado");
				}
			}

			// SENHA
			if (dto.senha() == null || dto.senha().isBlank()) {
				messages.add("O campo senha está vazio");
			} else if (dto.senha().length() < 5) {
				messages.add("A senha precisa ter mais de 5 caracteres");
			}

		} else if (usuarioDto instanceof UsuarioComEmailDto dto) {

			// EMAIL
			if (dto.login() == null || dto.login().isBlank()) {
				messages.add("O campo email está vazio");
			} else {
				if (!Util.validarString(dto.login())) {
					messages.add("Email contendo caracteres especiais ou espaços vazios");
				}
				if (usuarioRepository.findByLogin(dto.login()).isPresent()) {
					messages.add("Email já cadastrado");
				}
			}

			// SENHA
			if (dto.senha() == null || dto.senha().isBlank()) {
				messages.add("O campo senha está vazio");
			} else if (dto.senha().length() < 5) {
				messages.add("A senha precisa ter mais de 5 caracteres");
			}
		}

		if (!messages.isEmpty()) {
			throw new ValidationException(messages);
		}
	}

	@Override
	public Usuario save(UsuarioDto usuarioDto) {
		verificarUsuario(usuarioDto);
		String senhaCodificada = passwordEncoder.encode(usuarioDto.senha());
		Usuario usuario = new Usuario();
		usuario.setLogin(usuarioDto.login());
		usuario.setNome(usuarioDto.nome());
		usuario.setSenha(senhaCodificada);
		usuarioRepository.save(usuario);
		return usuario;

	}

	@Override
	public Usuario saveComPerfil(UsuarioComEmailDto usuarioDto, PerfilEnum nomePerfl, Integer idInstituicao) {
		verificarUsuario(usuarioDto);
		String senhaCodificada = passwordEncoder.encode(usuarioDto.senha());
		Usuario usuario = new Usuario();
		usuario.setLogin(usuarioDto.login());
		usuario.setNome(usuarioDto.nome());
		usuario.setSenha(senhaCodificada);
		usuarioRepository.save(usuario);

		Perfil perfil = perfilRepository.findByNome(nomePerfl.name())// IMPORTANTE definirá o que serpá
				.orElseThrow(() -> new RuntimeException("Perfil não encontrado"));

		Instituicao instituicao = instituicaoRepository.findById(idInstituicao)
				.orElseThrow(() -> new RuntimeException("Instituicao não encontrada"));

		UsuarioPerfil usuarioPerfil = new UsuarioPerfil();
		usuarioPerfil.setUsuario(usuario);
		usuarioPerfil.setPerfil(perfil);
		usuarioPerfil.setInstituicao(instituicao);
		usuarioPerfil.setEmailUsuario(usuarioDto.email());
		usuarioPerfilRepository.save(usuarioPerfil);

		return usuario;

	}

	@Override
	public List<Usuario> getAll() {

		List<Usuario> usuarios = usuarioRepository.findAll();
		return usuarios;
	}

	// Usuários simples que tem apenas informações padrão exibidas para controle
	@Override
	public List<UsuarioOverViewDto> getAllUsuariosSimples() {
		List<UsuarioOverViewDto> usuarios = usuarioRepository.findAll().stream()
				.map(usuario -> new UsuarioOverViewDto(usuario)).collect(Collectors.toList());

		return usuarios;
	}

	@Override
	public List<UsuarioOverViewDto> getAllUsuariosCoordenador(Integer idInstituicao) {
		// Usuario usuarioLogado = AuthController.getAuthenticatedUser();
		List<UsuarioOverViewDto> usuarios = usuarioRepository
				.findByPerfilNomeAndInstituicaoId(PerfilEnum.ACESSO_COORDENADOR.getNome(), idInstituicao).stream()
				.map(usuario -> new UsuarioOverViewDto(usuario)).collect(Collectors.toList());

		return usuarios;
	}

	// Será exibido usado com o usuário autenticado que deseje mudar sua senha
	@Override
	public Void updateSenha(UsuarioTrocaSenhaDto dto) {

		UsuarioSecurityDto usuarioLogado = CustomUserDetailService.getAuthenticatedUser();

		if (!dto.senhaNova().equals(dto.senhaConfirmada())) {
			throw new Error("As senhas estão diferentes");
		}

		String senhaArmazenadaNoBanco = usuarioLogado.getSenha();

		if (!passwordEncoder.matches(dto.senhaAntiga(), senhaArmazenadaNoBanco)) {
			throw new Error("A senha antiga está incorreta");
		}

		String senhaCodificada = passwordEncoder.encode(dto.senhaNova());

		usuarioRepository.updateSenha(usuarioLogado.getLogin(), senhaCodificada);

		return null;
	}

	@Override
	public Void esqueciSenha(String email) {
		if (!usuarioPerfilRepository.existsByEmailUsuario(email)) {
			throw new Error("Email não cadastrado na base");
		}

		Usuario usuario = usuarioRepository.findByEmailInUsuarioPerfil(email).get();

		Integer idTipoLink = 2;
		TipoLink tipoLink = geradorDeLinkService.retornarTipoLinkPeloId(idTipoLink);
		String endPoint = tipoLink.getEndpoint();
		String linkCadastro = geradorDeLinkService.gerarLinkDinamico(usuario.getIdUsuario(), endPoint, idTipoLink);

		EmailRecuperacao emailRecuperacao = new EmailRecuperacao(email, usuario.getNome(), linkCadastro);

		try {
			emailService.enviarEmailRecuperacao(emailRecuperacao);
		} catch (MessagingException ex) {
			throw new Error(ex.getMessage());
		}

		return null;
	}

	@Override
	public Void validarTokenTrocaSenha(String token, SenhaDto senhaDto) {

		if (token != null && geradorDeLinkService.validarLink(token)) {
			if (!senhaDto.senhaNova().equals(senhaDto.senhaConfirmada())) {
				throw new Error("As senhas diferem");
			}
			InformacoesTokenDto informacoesTokenDto = geradorDeLinkService.extrairInformacoesDoToken(token);

			Usuario usuario = usuarioRepository.findById(informacoesTokenDto.idUsuario())
					.orElseThrow(() -> new RuntimeException("Coordenacao não encontrada"));

			String senhaCodificada = passwordEncoder.encode(senhaDto.senhaConfirmada());
			usuarioRepository.updateSenha(usuario.getLogin(), senhaCodificada);

			return null;
		} else {
			throw new Error("token inválido ou expirado.");
		}

	}

	@Override
	public String gerarLinkCadastroProfessores() {

		UsuarioSecurityDto usuarioLogado = CustomUserDetailService.getAuthenticatedUser();
		Integer idTipoLink = 1;
		TipoLink tipoLink = geradorDeLinkService.retornarTipoLinkPeloId(idTipoLink);
		String endPoint = tipoLink.getEndpoint();

		Optional<Coordenacao> coordenacaoOpt = coordenacaoRepository
				.findCoordenacaoByIdUsuarioAndInstituicao(usuarioLogado.getId(), usuarioLogado.getIdInstituicao());

		Coordenacao coordenacao = coordenacaoOpt.orElseThrow(
				() -> new RuntimeException("Nenhuma coordenação encontrada para o usuário na instituição"));

		String linkCadastro = geradorDeLinkService.gerarLinkDinamico(usuarioLogado.getId(),
				usuarioLogado.getIdInstituicao(), coordenacao.getIdCoordenacao(), endPoint, idTipoLink);

		return linkCadastro;
	}

	public InformacoesTokenDto validarTokenCadastrarUserProfessor(String token, UsuarioComEmailDto usuarioProfessor) {

		if (!geradorDeLinkService.validarLink(token)) {
			throw new Error("token invalido");
		}

		InformacoesTokenDto informacoesTokenDto = geradorDeLinkService.extrairInformacoesDoToken(token);

		verificarUsuario(usuarioProfessor);
		String senhaCodificada = passwordEncoder.encode(usuarioProfessor.senha());
		Usuario usuario = new Usuario();
		usuario.setLogin(usuarioProfessor.login());
		usuario.setNome(usuarioProfessor.nome());
		usuario.setSenha(senhaCodificada);
		usuarioRepository.save(usuario);

		Perfil perfil = perfilRepository.findByNome(PerfilEnum.ACESSO_PROFESSOR.name())// IMPORTANTE definirá o que
																						// serpá
				.orElseThrow(() -> new RuntimeException("Perfil não encontrado"));

		Instituicao instituicao = instituicaoRepository.findById(informacoesTokenDto.idInstituicao())
				.orElseThrow(() -> new RuntimeException("Instituicao não encontrada"));

		UsuarioPerfil usuarioPerfil = new UsuarioPerfil();
		usuarioPerfil.setUsuario(usuario);
		usuarioPerfil.setPerfil(perfil);
		usuarioPerfil.setAtivo(false);
		usuarioPerfil.setInstituicao(instituicao);
		usuarioPerfil.setEmailUsuario(usuarioProfessor.email());
		usuarioPerfilRepository.save(usuarioPerfil);

		Coordenacao coordenacao = coordenacaoRepository.findById(informacoesTokenDto.idCoordenacao())
				.orElseThrow(() -> new RuntimeException("Coordenacao não encontrada"));

		CoordenacaoVinculo coordenacaoVinculo = new CoordenacaoVinculo();

		coordenacaoVinculo.setCoordenacao(coordenacao);
		coordenacaoVinculo.setInstituicao(instituicao);
		coordenacaoVinculo.setUsuario(usuario);
		coordenacaoVinculo.setPrioridade(1);

		coordenacaoVinculoRepository.save(coordenacaoVinculo);

		return informacoesTokenDto;
	};

	public Boolean validarTokenDeCadastroProfessor(String token) {
		if (geradorDeLinkService.validarLink(token)) {
			InformacoesTokenDto informacoesTokenDto = geradorDeLinkService.extrairInformacoesDoToken(token);
			Integer idTipoLink = informacoesTokenDto.idTipoLink();
			if (idTipoLink == 1) {
				return true;
			} else {
				return false;
			}
		} else {
			return false;
		}
	}

	public Boolean validarTokenDeTrocarSenha(String token) {
		if (geradorDeLinkService.validarLink(token)) {
			InformacoesTokenDto informacoesTokenDto = geradorDeLinkService.extrairInformacoesDoToken(token);
			Integer idTipoLink = informacoesTokenDto.idTipoLink();
			if (idTipoLink == 2) {
				return true;
			} else {
				return false;
			}
		} else {
			return false;
		}
	}

	@Override
	public List<UsuarioOverViewDto> getAllUsuariosProfessor(Integer idInstituicao) {
		// Usuario usuarioLogado = AuthController.getAuthenticatedUser();
		List<UsuarioOverViewDto> usuarios = usuarioRepository
				.findByPerfilNomeAndInstituicaoId(PerfilEnum.ACESSO_PROFESSOR.getNome(), idInstituicao).stream()
				.map(usuario -> new UsuarioOverViewDto(usuario)).collect(Collectors.toList());

		return usuarios;
	}

	@Override
	public List<UsuarioOverViewDto> getAllUsuariosProfessorPelaInstituicaoCoordenacao(Integer idInstituicao,
			Integer idCoordenacao) {
		// Usuario usuarioLogado = AuthController.getAuthenticatedUser();
		List<UsuarioOverViewDto> usuarios = usuarioRepository
				.findProfessoresByCoordenacaoAndInstituicao(idInstituicao, idCoordenacao).stream()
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
