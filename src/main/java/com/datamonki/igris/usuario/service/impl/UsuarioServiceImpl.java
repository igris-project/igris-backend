package com.datamonki.igris.usuario.service.impl;

import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.datamonki.igris.common.exception.ValidationException;
import com.datamonki.igris.common.link.InformacoesTokenDto;
import com.datamonki.igris.common.link.Link;
import com.datamonki.igris.common.link.LinkRepository;
import com.datamonki.igris.common.link.TipoLink;
import com.datamonki.igris.common.link.TipoLinkRepository;
import com.datamonki.igris.common.notification.model.EmailRecuperacao;
import com.datamonki.igris.common.notification.service.EnviarEmailService;
import com.datamonki.igris.common.notification.service.GeradorDeLinkService;
import com.datamonki.igris.common.notification.service.GeradorDeLinkService2;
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
	private CacheManager cacheManager; // CacheManager para acessar o cache

	@Autowired
	private UsuarioPerfilRepository usuarioPerfilRepository;
	@Autowired
	private PerfilRepository perfilRepository;

	@Autowired
	private InstituicaoRepository instituicaoRepository;

	@Autowired
	private LinkRepository linkRepository;

	@Autowired
	private TipoLinkRepository tipoLinkRepository;

	@Autowired
	private CoordenacaoRepository coordenacaoRepository;

	@Autowired
	private CoordenacaoVinculoRepository coordenacaoVinculoRepository;

	@Autowired
	private GeradorDeLinkService2 geradorDeLinkService2;

	private void verificarUsuario(Object usuarioDto) {
		List<String> messages = new ArrayList<>();

		if (usuarioDto instanceof UsuarioDto) {
			UsuarioDto dto = (UsuarioDto) usuarioDto;

			if (dto.login().isBlank()) {
				messages.add("O campo email está vazio");
			} else if (dto.senha().isBlank()) {
				messages.add("O campo senha está vazio");
			} else if (usuarioRepository.findByLogin(dto.login()).isPresent()) {
				messages.add("Email já cadastrado");
			} else if (dto.senha().length() < 5) {
				messages.add("A senha precisa ter mais de 5 caracteres");
			}

		} else if (usuarioDto instanceof UsuarioComEmailDto) {
			UsuarioComEmailDto dto = (UsuarioComEmailDto) usuarioDto;

			if (dto.login().isBlank()) {
				messages.add("O campo email está vazio");
			} else if (dto.senha().isBlank()) {
				messages.add("O campo senha está vazio");
			} else if (usuarioRepository.findByLogin(dto.login()).isPresent()) {
				messages.add("Email já cadastrado");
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

		UUID uuid = UUID.randomUUID();
		String endPoint = "/public/auth/trocar-senha/";

		String emailCodificado = Base64.getUrlEncoder().encodeToString(email.getBytes());

		String token = uuid.toString() + "-" + emailCodificado;

		String linkRecuperacao = geradorDeLinkService.gerarLinkTrocaSenha(endPoint, token);

		EmailRecuperacao emailRecuperacao = new EmailRecuperacao(email, usuario.getNome(), linkRecuperacao);
		try {
			emailService.enviarEmailRecuperacao(emailRecuperacao);
			TipoLink tipoLink = tipoLinkRepository.findById(2).get();
			Link link = new Link();
			link.setUsuario(usuario);
			link.setTipoLink(tipoLink);
			link.setDescricao("Email destinado para: " + email);
			link.setUrl(linkRecuperacao);
			linkRepository.save(link);
		} catch (MessagingException ex) {
			throw new Error(ex.getMessage());
		}

		return null;
	}

	@Override
	public Void validarTokenTrocaSenha(String token, SenhaDto senhaDto) {

		// Acessa o cache para verificar se o UUID está armazenado
		Cache cache = cacheManager.getCache("uuidCache");

		// Verifica se o UUID está presente no cache
		if (cache != null && cache.get(token) != null) {
			if (!senhaDto.senhaNova().equals(senhaDto.senhaConfirmada())) {
				throw new Error("As senhas diferem");
			}

			String[] partes = token.split("-");
			// String uuid = String.join("-", Arrays.copyOfRange(partes, 0, 5));
			// A parte do email codificado é o resto
			String emailCodificado = partes[5];
			// Decodifica o email
			String email = new String(Base64.getUrlDecoder().decode(emailCodificado));

			Usuario usuario = usuarioRepository.findByEmailInUsuarioPerfil(email).get();

			String senhaCodificada = passwordEncoder.encode(senhaDto.senhaConfirmada());

			usuarioRepository.updateSenha(usuario.getLogin(), senhaCodificada);

			return null;
		} else {
			throw new Error("UUID inválido ou expirado.");
		}

	}

	@Override
	public String gerarLinkCadastroProfessores() {
		UsuarioSecurityDto usuarioLogado = CustomUserDetailService.getAuthenticatedUser();

		String endPoint = "/public/usuarios/link/cadastro-professor/";

		Integer idTipoLink = 1;

		Optional<Coordenacao> coordenacaoOpt = coordenacaoRepository
				.findCoordenacaoByCoordenadorAndInstituicao(usuarioLogado.getId(), usuarioLogado.getIdInstituicao());

		Coordenacao coordenacao = coordenacaoOpt.orElseThrow(
				() -> new RuntimeException("Nenhuma coordenação encontrada para o usuário na instituição"));

		String linkCadastro = geradorDeLinkService2.gerarLinkDinamico(usuarioLogado.getId(),
				usuarioLogado.getIdInstituicao(), coordenacao.getIdCoordenacao(), endPoint, idTipoLink);

		return linkCadastro;
	}

	public InformacoesTokenDto validarTokenCadastrarUserProfessor(String token, UsuarioComEmailDto usuarioProfessor) {

		if (!geradorDeLinkService2.validarLink(token)) {
			throw new Error("token invalido");
		}

		InformacoesTokenDto informacoesTokenDto = geradorDeLinkService2.extrairInformacoesDoToken(token);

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

}
