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
import org.springframework.security.access.AccessDeniedException;

import com.datamonki.igris.academico.model.DiaSemana;
import com.datamonki.igris.academico.model.Disciplina;
import com.datamonki.igris.academico.model.Disponibilidade;
import com.datamonki.igris.academico.model.Turno;
import com.datamonki.igris.common.exception.IdNotFoundException;
import com.datamonki.igris.common.exception.ValidationException;
import com.datamonki.igris.common.infra.Util;
import com.datamonki.igris.common.link.dto.InformacoesTokenDto;
import com.datamonki.igris.common.link.model.UrlLink;
import com.datamonki.igris.common.link.service.GeradorDeLinkService;
import com.datamonki.igris.common.notification.model.EmailRecuperacao;
import com.datamonki.igris.common.notification.service.EnviarEmailService;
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
import com.datamonki.igris.usuario.dto.UsuarioGeralDto;
import com.datamonki.igris.usuario.repository.PerfilRepository;
import com.datamonki.igris.usuario.repository.UsuarioPerfilRepository;
import com.datamonki.igris.usuario.repository.UsuarioRepository;
import com.datamonki.igris.usuario.service.UsuarioService;

import jakarta.mail.MessagingException;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;

@Service
public class UsuarioServiceImpl implements UsuarioService {

	private final UsuarioRepository usuarioRepository;
	private final PasswordEncoder passwordEncoder;
	private final EnviarEmailService emailService;
	private final GeradorDeLinkService geradorDeLinkService;
	private final UsuarioPerfilRepository usuarioPerfilRepository;
	private final PerfilRepository perfilRepository;
	private final InstituicaoRepository instituicaoRepository;
	private final CoordenacaoRepository coordenacaoRepository;
	private final CoordenacaoVinculoRepository coordenacaoVinculoRepository;

	@Autowired
	public UsuarioServiceImpl(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder,
			EnviarEmailService emailService, GeradorDeLinkService geradorDeLinkService,
			UsuarioPerfilRepository usuarioPerfilRepository, PerfilRepository perfilRepository,
			InstituicaoRepository instituicaoRepository, CoordenacaoRepository coordenacaoRepository,
			CoordenacaoVinculoRepository coordenacaoVinculoRepository) {
		this.usuarioRepository = usuarioRepository;
		this.passwordEncoder = passwordEncoder;
		this.emailService = emailService;
		this.geradorDeLinkService = geradorDeLinkService;
		this.usuarioPerfilRepository = usuarioPerfilRepository;
		this.perfilRepository = perfilRepository;
		this.instituicaoRepository = instituicaoRepository;
		this.coordenacaoRepository = coordenacaoRepository;
		this.coordenacaoVinculoRepository = coordenacaoVinculoRepository;
	}

	/**
	 * Valida os dados básicos de um novo usuário (login, nome, apelido, senha).
	 * Usado tanto para UsuarioDto quanto para UsuarioComEmailDto.
	 * @param login O login (ou email) do usuário.
	 * @param nome O nome do usuário.
	 * @param apelido O apelido do usuário.
	 * @param senha A senha em texto plano.
	 * @throws ValidationException Se algum campo for inválido ou o login já existir.
	 */
	private void verificarNovoUsuario(String login, String nome, String apelido, String senha) {
		List<String> messages = new ArrayList<>();

		if (login == null || login.isBlank()) {
			messages.add("O campo login/email está vazio");
		} else {
			if (!Util.validarString(login)) {
				messages.add("Login/Email contém caracteres inválidos ou espaços.");
			}
			if (usuarioRepository.findByLogin(login).isPresent()) {
				messages.add("Login/Email já cadastrado: " + login);
			}
		}

		if (nome == null || nome.isBlank()) {
			messages.add("O campo nome está vazio.");
		} else if (nome.length() < 3 || nome.length() > 255) {
		    messages.add("O nome deve ter entre 3 e 255 caracteres.");
		}

		if (apelido == null || apelido.isBlank()) {
			messages.add("O campo apelido está vazio.");
		} else if (apelido.length() > 20) {
			messages.add("O apelido deve ter no máximo 20 caracteres.");
		}

		if (senha == null || senha.isBlank()) {
			messages.add("O campo senha está vazio");
		} else if (senha.length() < 5) {
			messages.add("A senha precisa ter no mínimo 5 caracteres");
		}

		if (!messages.isEmpty()) {
			throw new ValidationException(messages);
		}
	}

	/**
	 * Valida a existência de um usuário pelo ID (Long).
	 * @param idUsuario O ID do usuário.
	 * @throws IdNotFoundException Se o usuário não for encontrado.
	 */
	private void verificarIdUsuario(Long idUsuario) {
	    if (idUsuario == null || !usuarioRepository.existsById(idUsuario)) {
	        throw new IdNotFoundException("Usuário com ID " + idUsuario + " não encontrado.");
	    }
	}

	@Override
	@Transactional
	public Usuario createUsuario(UsuarioDto usuarioDto) {
		verificarNovoUsuario(usuarioDto.login(), usuarioDto.nome(), usuarioDto.apelido(), usuarioDto.senha());
		String senhaCodificada = passwordEncoder.encode(usuarioDto.senha());
		Usuario usuario = new Usuario();
		usuario.setLogin(usuarioDto.login());
		usuario.setNome(usuarioDto.nome());
		usuario.setApelido(usuarioDto.apelido());
		usuario.setSenha(senhaCodificada);
		return usuarioRepository.save(usuario);
	}

	@Override
	@Transactional
	public Usuario createUsuarioComPerfil(UsuarioComEmailDto usuarioDto, PerfilEnum nomePerfil, Integer idInstituicao) {
		verificarNovoUsuario(usuarioDto.login(), usuarioDto.nome(), usuarioDto.apelido(), usuarioDto.senha());
		Instituicao instituicao = instituicaoRepository.findById(idInstituicao)
				.orElseThrow(() -> new IdNotFoundException("Instituicao não encontrada: " + idInstituicao));

		String senhaCodificada = passwordEncoder.encode(usuarioDto.senha());
		Usuario usuario = new Usuario();
		usuario.setLogin(usuarioDto.login());
		usuario.setNome(usuarioDto.nome());
		usuario.setApelido(usuarioDto.apelido());
		usuario.setSenha(senhaCodificada);
		usuarioRepository.save(usuario);

		Perfil perfil = perfilRepository.findByNome(nomePerfil.getNome())
				.orElseThrow(() -> new RuntimeException("Perfil não encontrado no banco: " + nomePerfil.getNome()));

		 Optional<UsuarioPerfil> existente = usuarioPerfilRepository.findByUsuarioLoginAndPerfilNomeAndInstituicaoIdInstituicao(
		            usuario.getLogin(), perfil.getNome(), instituicao.getIdInstituicao());
        if (existente.isPresent()) {
            throw new ValidationException("O usuário '" + usuario.getLogin() + "' já possui o perfil '" + perfil.getNome() + "' nesta instituição.");
        }


		UsuarioPerfil usuarioPerfil = new UsuarioPerfil();
		usuarioPerfil.setUsuario(usuario);
		usuarioPerfil.setPerfil(perfil);
		usuarioPerfil.setInstituicao(instituicao);
		usuarioPerfil.setEmailUsuario(usuarioDto.email() != null ? usuarioDto.email() : usuarioDto.login());
		usuarioPerfil.setAtivo(true);
		usuarioPerfilRepository.save(usuarioPerfil);

		return usuario;
	}

	@Override
	public List<Usuario> getAllUsuarios() {
		return usuarioRepository.findAll();
	}

	@Override
	public List<UsuarioOverViewDto> getAllUsuariosSimples() {
		return usuarioRepository.findAll().stream()
				.map(UsuarioOverViewDto::new)
				.collect(Collectors.toList());
	}

	@Override
	public List<UsuarioOverViewDto> getAllUsuariosCoordenador(Integer idInstituicao) {
		return usuarioRepository
				.findByPerfilNomeAndInstituicaoId(PerfilEnum.ACESSO_COORDENADOR.getNome(), idInstituicao).stream()
				.map(UsuarioOverViewDto::new)
				.collect(Collectors.toList());
	}

	@Override
	@Transactional
	public void updateMinhaSenha(UsuarioTrocaSenhaDto dto) {
		UsuarioSecurityDto usuarioLogado = CustomUserDetailService.getAuthenticatedUser();
		Usuario usuario = usuarioRepository.findById(usuarioLogado.getId())
							.orElseThrow(() -> new EntityNotFoundException("Usuário logado não encontrado no banco com ID: " + usuarioLogado.getId()));

		if (dto.senhaNova() == null || dto.senhaConfirmada() == null || !dto.senhaNova().equals(dto.senhaConfirmada())) {
			throw new ValidationException("As senhas nova e de confirmação não coincidem ou estão vazias.");
		}

		if (dto.senhaAntiga() == null || !passwordEncoder.matches(dto.senhaAntiga(), usuario.getSenha())) {
			throw new ValidationException("A senha antiga está incorreta ou está vazia.");
		}

		if (dto.senhaNova().length() < 5) {
             throw new ValidationException("A nova senha precisa ter no mínimo 5 caracteres.");
        }

		String senhaCodificada = passwordEncoder.encode(dto.senhaNova());
		usuario.setSenha(senhaCodificada);
		usuarioRepository.save(usuario);
	}

	@Override
	@Transactional
	public void solicitarRecuperacaoSenha(String email) {
		if (!usuarioPerfilRepository.existsByEmailUsuario(email)) {
			System.err.println("Tentativa de recuperação de senha para email não cadastrado: " + email);
			return;
		}

		Usuario usuario = usuarioRepository.findByEmailInUsuarioPerfil(email)
							.orElseThrow(() -> new RuntimeException("Erro interno: Usuário não encontrado para o email " + email + " após verificação de existência."));

		String linkRecuperacao = geradorDeLinkService.gerarLinkDinamico(usuario.getIdUsuario(), UrlLink.RECUPERAR_SENHA);
		EmailRecuperacao emailRecuperacao = new EmailRecuperacao(email, usuario.getNome(), linkRecuperacao);

		try {
			emailService.enviarEmailRecuperacao(emailRecuperacao);
		} catch (MessagingException ex) {
			System.err.println("Falha ao enviar email de recuperação para " + email + ": " + ex.getMessage());
			throw new RuntimeException("Não foi possível enviar o email de recuperação de senha. Tente novamente mais tarde.");
		}
	}

	@Override
	@Transactional
	public void validarTokenEAtualizarSenha(String token, SenhaDto senhaDto) {
		if (!isTokenTrocaSenhaValido(token)) {
			throw new AccessDeniedException("Token inválido, expirado ou não é para troca de senha.");
		}

		if (senhaDto.senhaNova() == null || senhaDto.senhaConfirmada() == null || !senhaDto.senhaNova().equals(senhaDto.senhaConfirmada())) {
			throw new ValidationException("As senhas nova e de confirmação não coincidem ou estão vazias.");
		}

		if (senhaDto.senhaNova().length() < 5) {
             throw new ValidationException("A nova senha precisa ter no mínimo 5 caracteres.");
        }

		InformacoesTokenDto infoToken = geradorDeLinkService.extrairInformacoesDoToken(token);
		Usuario usuario = usuarioRepository.findById(infoToken.idUsuario()) // Busca por Long
				.orElseThrow(() -> new IdNotFoundException("Usuário associado ao token (" + infoToken.idUsuario() + ") não encontrado."));

		String senhaCodificada = passwordEncoder.encode(senhaDto.senhaNova());
		usuario.setSenha(senhaCodificada);
		usuarioRepository.save(usuario);

	}

	@Override
	public String gerarLinkCadastroProfessor(Long idUsuarioCoordenador, Integer idInstituicao) {
		verificarIdUsuario(idUsuarioCoordenador);

		Coordenacao coordenacao = coordenacaoRepository
				.findCoordenacaoByIdUsuarioAndInstituicao(idUsuarioCoordenador, idInstituicao)
				.orElseThrow(() -> new IdNotFoundException(
						"Nenhuma coordenação encontrada para o usuário " + idUsuarioCoordenador + " na instituição " + idInstituicao));

		return geradorDeLinkService.gerarLinkDinamico(idUsuarioCoordenador, idInstituicao,
				coordenacao.getIdCoordenacao(), UrlLink.CADASTRO_PROFESSOR);
	}

	@Override
	@Transactional
	public InformacoesTokenDto validarTokenECadastrarProfessor(String token, UsuarioComEmailDto usuarioProfessorDto) {
		if (!isTokenCadastroProfessorValido(token)) {
			throw new AccessDeniedException("Token inválido, expirado ou não é para cadastro de professor.");
		}

		InformacoesTokenDto infoToken = geradorDeLinkService.extrairInformacoesDoToken(token);

		Usuario novoProfessor = createUsuarioComPerfil(usuarioProfessorDto, PerfilEnum.ACESSO_PROFESSOR, infoToken.idInstituicao());

		Coordenacao coordenacao = coordenacaoRepository.findById(infoToken.idCoordenacao())
				.orElseThrow(() -> new RuntimeException("Coordenacao (" + infoToken.idCoordenacao() + ") referenciada no token não encontrada."));
		Instituicao instituicao = instituicaoRepository.findById(infoToken.idInstituicao())
				.orElseThrow(() -> new RuntimeException("Instituicao (" + infoToken.idInstituicao() + ") referenciada no token não encontrada."));

		CoordenacaoVinculo vinculo = new CoordenacaoVinculo();
		vinculo.setUsuario(novoProfessor);
		vinculo.setCoordenacao(coordenacao);
		vinculo.setInstituicao(instituicao);
		vinculo.setPrioridade(1);
		coordenacaoVinculoRepository.save(vinculo);

        atualizarStatusPerfilProfessor(novoProfessor.getLogin(), infoToken.idInstituicao(), false);


		return infoToken;
	}

	@Override
	public boolean isTokenCadastroProfessorValido(String token) {
		if (geradorDeLinkService.validarLink(token)) {
			try {
				InformacoesTokenDto infoToken = geradorDeLinkService.extrairInformacoesDoToken(token);
				return UrlLink.CADASTRO_PROFESSOR.getIdTipoLink() == infoToken.idTipoLink();
			} catch (RuntimeException e) {
				return false;
			}
		}
		return false;
	}

	@Override
	public boolean isTokenTrocaSenhaValido(String token) {
		if (geradorDeLinkService.validarLink(token)) {
			try {
				InformacoesTokenDto infoToken = geradorDeLinkService.extrairInformacoesDoToken(token);
				return UrlLink.RECUPERAR_SENHA.getIdTipoLink() == infoToken.idTipoLink();
			} catch (RuntimeException e) { 
				return false;
			}
		}
		return false;
	}

	@Override
	public List<UsuarioOverViewDto> getAllUsuariosProfessor(Integer idInstituicao) {
		return usuarioRepository
				.findByPerfilNomeAndInstituicaoId(PerfilEnum.ACESSO_PROFESSOR.getNome(), idInstituicao).stream()
				.map(UsuarioOverViewDto::new)
				.collect(Collectors.toList());
	}

	@Override
	public List<UsuarioOverViewDto> getAllUsuariosProfessorByInstituicaoCoordenacao(Integer idInstituicao,
			Integer idCoordenacao) {
		return usuarioRepository
				.findProfessoresByCoordenacaoAndInstituicao(idInstituicao, idCoordenacao).stream()
				.map(UsuarioOverViewDto::new)
				.collect(Collectors.toList());
	}

	@Override
	public List<UsuarioOverViewDto> getAllUsuariosProfessorInativos(Integer idInstituicao) {
		return usuarioPerfilRepository
				.findUsuariosInativosPorInstituicaoEPerfil(PerfilEnum.ACESSO_PROFESSOR.getNome(), idInstituicao)
				.stream()
				.map(UsuarioOverViewDto::new)
				.collect(Collectors.toList());
	}

	@Override
	public UsuarioProfessorCompletoDto getUsuarioProfessorCompleto(Long idUsuario, Integer idInstituicao) {
	    verificarIdUsuario(idUsuario);

		List<Object[]> rows = usuarioRepository.findUsuarioProfessorCompleto(idUsuario, idInstituicao);

		if (rows.isEmpty()) {
			throw new EntityNotFoundException(
					"Usuário " + idUsuario + " não encontrado ou não possui perfil de professor ativo na instituição " + idInstituicao);
		}

		Object[] first = rows.get(0);
		Long idUsuarioRetornado = ((Number) first[0]).longValue();
		String nome = (String) first[1];
		String apelido = (String) first[2];
		String email = (String) first[3];

		Map<Integer, Disponibilidade> disponibilidadesMap = new LinkedHashMap<>();
		Map<Integer, Disciplina> disciplinasMap = new LinkedHashMap<>();

		for (Object[] row : rows) {
			if (row[4] != null) {
				Integer idDisp = ((Number) row[4]).intValue();
				disponibilidadesMap.computeIfAbsent(idDisp, k -> {
					Disponibilidade disp = new Disponibilidade();
					disp.setIdDisponibilidade(idDisp);
					disp.setAno((Integer) row[5]);
					disp.setSemestre((Integer) row[6]);
					if (row[7] != null) {
						disp.setDiaSemana(new DiaSemana(((Number) row[7]).intValue(), (String) row[8]));
					}
					if (row[9] != null) {
						disp.setTurno(new Turno(((Number) row[9]).intValue(), (String) row[10]));
					}
					return disp;
				});
			}
			if (row[11] != null) {
				Integer idDisc = ((Number) row[11]).intValue();
				disciplinasMap.computeIfAbsent(idDisc, k -> new Disciplina(idDisc, (String) row[12]));
			}
		}
		return new UsuarioProfessorCompletoDto(idUsuarioRetornado, email, nome, apelido,
		                                       new ArrayList<>(disponibilidadesMap.values()),
				                               new ArrayList<>(disciplinasMap.values()));
	}

	@Override
	@Transactional
	public void atualizarStatusPerfilProfessor(String login, Integer idInstituicao, Boolean status) {
		Usuario usuario = usuarioRepository.findByLogin(login)
		        .orElseThrow(() -> new IdNotFoundException("Usuário com login '" + login + "' não encontrado."));
		if (!instituicaoRepository.existsById(idInstituicao)) {
			throw new IdNotFoundException("Instituição com ID '" + idInstituicao + "' não encontrada.");
		}

		int linhasAfetadas = usuarioPerfilRepository.atualizarStatusPerfil(
		                            usuario.getIdUsuario(),
		                            PerfilEnum.ACESSO_PROFESSOR.getNome(),
				                    idInstituicao,
				                    status);

		if (linhasAfetadas == 0) {
			throw new IdNotFoundException("Vínculo do usuário '" + login + "' como Professor na instituição "
			                            + idInstituicao + " não encontrado para atualização de status.");
		}
	}

	@Override
	public boolean verificarSenhaPadrao(Long idUsuario) {
		Usuario usuario = usuarioRepository.findById(idUsuario).orElseThrow(
				() -> new IdNotFoundException("Usuário de ID: " + idUsuario + " não foi encontrado no banco de dados."));
		return passwordEncoder.matches("mudar123", usuario.getSenha());
	}

	@Override
	@Transactional
	public Usuario deleteUsuarioById(Long idUsuario) {
		Usuario usuario = usuarioRepository.findById(idUsuario).orElseThrow(
				() -> new IdNotFoundException("Usuário não encontrado: " + idUsuario));
		usuarioRepository.delete(usuario);
		return usuario;
	}

	@Override
	public Map<String, List<UsuarioGeralDto>> getUsuariosAgrupadosPorInstituicao(Integer idInstituicao) {
		List<UsuarioPerfil> perfis = usuarioPerfilRepository.findComUsuarioEPerfilByInstituicaoId(idInstituicao);
		return perfis.stream().collect(
				Collectors.groupingBy(
						up -> up.getPerfil().getNome(),
						Collectors.mapping(
								up -> new UsuarioGeralDto(
										up.getUsuario().getIdUsuario(),
										up.getUsuario().getLogin(),
										up.getUsuario().getNome(),
										up.getEmailUsuario(),
										"", // telefone no est disponvel no BD
										up.getAtivo() != null ? up.getAtivo() : false
								),
								Collectors.toList()
						)
				)
		);
	}

	@Override
	@Transactional
	public void sincronizarPerfisUsuario(Long idUsuario, Integer idInstituicao, List<String> perfisDesejados) {
		Usuario usuario = usuarioRepository.findById(idUsuario)
				.orElseThrow(() -> new IdNotFoundException("Usuário não encontrado: " + idUsuario));
		Instituicao instituicao = instituicaoRepository.findById(idInstituicao)
				.orElseThrow(() -> new IdNotFoundException("Instituição não encontrada: " + idInstituicao));

		List<UsuarioPerfil> perfisAtuais = usuarioPerfilRepository
				.findByUsuarioIdUsuarioAndInstituicaoIdInstituicao(idUsuario, idInstituicao);

		// Inativar os que não estão na lista
		for (UsuarioPerfil up : perfisAtuais) {
			if (!perfisDesejados.contains(up.getPerfil().getNome())) {
				up.setAtivo(false);
				usuarioPerfilRepository.save(up);
			} else {
				// Reativar os que estão na lista e estavam inativos
				if (!up.getAtivo()) {
					up.setAtivo(true);
					usuarioPerfilRepository.save(up);
				}
			}
		}

		// Criar os novos que ainda não existem
		for (String nomePerfil : perfisDesejados) {
			boolean exists = perfisAtuais.stream()
					.anyMatch(up -> up.getPerfil().getNome().equals(nomePerfil));
			
			if (!exists) {
				Perfil perfil = perfilRepository.findByNome(nomePerfil)
						.orElseThrow(() -> new IdNotFoundException("Perfil não encontrado: " + nomePerfil));
				
				UsuarioPerfil novoUp = new UsuarioPerfil();
				novoUp.setUsuario(usuario);
				novoUp.setPerfil(perfil);
				novoUp.setInstituicao(instituicao);
				novoUp.setAtivo(true);
				
				// Tentar pegar o email de algum vínculo existente para replicar, se possível
				String emailReplicado = usuario.getLogin();
				if (!perfisAtuais.isEmpty()) {
					for(UsuarioPerfil p : perfisAtuais) {
						if (p.getEmailUsuario() != null) {
							emailReplicado = p.getEmailUsuario();
							break;
						}
					}
				}
				novoUp.setEmailUsuario(emailReplicado);
				usuarioPerfilRepository.save(novoUp);
			}
		}
	}
}
