package com.datamonki.igris.common.link.service.impl;

import java.time.Instant;
import java.util.Date;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.datamonki.igris.usuario.model.Usuario;
import com.datamonki.igris.usuario.repository.UsuarioRepository;
import com.datamonki.igris.common.link.dto.InformacoesTokenDto;
import com.datamonki.igris.common.link.model.Link;
import com.datamonki.igris.common.link.model.TipoLink;
import com.datamonki.igris.common.link.model.UrlLink;
import com.datamonki.igris.common.link.repository.LinkRepository;
import com.datamonki.igris.common.link.repository.TipoLinkRepository;
import com.datamonki.igris.common.link.service.GeradorDeLinkService;

import io.jsonwebtoken.security.Keys;
import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;

@Service
public class GeradorDeLinkServiceImpl implements GeradorDeLinkService {

	private final LinkRepository linkRepository;
	private final TipoLinkRepository tipoLinkRepository;
	private final UsuarioRepository usuarioRepository;
	private final String jwtSecret;
	private final String enderecoServidor;
	private final String portaServidor;
	private final String contextPath;

	private final long jwtExpiration = 24 * 60 * 60 * 1000; // 24h

	/**
	 * Injeção de dependência via construtor (prática recomendada).
	 */
	@Autowired
	public GeradorDeLinkServiceImpl(LinkRepository linkRepository, TipoLinkRepository tipoLinkRepository,
			UsuarioRepository usuarioRepository,
			@Value("${spring.boot.security.jwt.secret}") String jwtSecret,
			@Value("${server.address}") String enderecoServidor,
			@Value("${server.port}") String portaServidor,
			@Value("${server.servlet.context-path}") String contextPath) {
		this.linkRepository = linkRepository;
		this.tipoLinkRepository = tipoLinkRepository;
		this.usuarioRepository = usuarioRepository;
		this.jwtSecret = jwtSecret;
		this.enderecoServidor = enderecoServidor;
		this.portaServidor = portaServidor;
		this.contextPath = contextPath;
	}

	/**
	 * Gera a chave secreta para assinar o JWT.
	 */
	private SecretKey getSecretKey() {
		return Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
	}

	@Override
	public String gerarLinkDinamico(Long idUsuario, Integer idInstituicao, Integer idCoordenacao, UrlLink tipoLink) {

		Usuario usuario = usuarioRepository.findById(idUsuario)
				.orElseThrow(() -> new RuntimeException("Usuário não encontrado: " + idUsuario));
		TipoLink tipoLinkEntidade = retornarTipoLinkPeloId(tipoLink.getIdTipoLink());

		UUID uuid = UUID.randomUUID();

		String token = Jwts.builder()
				.claim("uuid", uuid.toString())
				.claim("idUsuario", idUsuario)
				.claim("idInstituicao", idInstituicao)
				.claim("idCoordenacao", idCoordenacao)
				.claim("idTipoLink", tipoLink.getIdTipoLink())
				.claim("dataGeracao", Instant.now().toString())
				.setExpiration(new Date(System.currentTimeMillis() + jwtExpiration))
				.signWith(getSecretKey(), SignatureAlgorithm.HS256)
				.compact();

		String url = tipoLink.getEndPoint() + token;

		Link link = new Link();
		link.setUsuario(usuario);
		link.setTipoLink(tipoLinkEntidade);
		link.setDescricao("Link gerado para usuário: " + usuario.getLogin());
		link.setUrl(url);
		link.setToken(token);
		link.setDataCriacao(new java.sql.Timestamp(System.currentTimeMillis()));

		linkRepository.save(link);

		return url;
	}

	@Override
	public String gerarLinkDinamico(Long idUsuario, UrlLink tipoLink) {

		// Busca as entidades necessárias uma única vez
		Usuario usuario = usuarioRepository.findById(idUsuario)
				.orElseThrow(() -> new RuntimeException("Usuário não encontrado: " + idUsuario));
		TipoLink tipoLinkEntidade = retornarTipoLinkPeloId(tipoLink.getIdTipoLink());
		
		UUID uuid = UUID.randomUUID();

		String token = Jwts.builder()
				.claim("uuid", uuid.toString())
				.claim("idUsuario", idUsuario)
				.claim("idTipoLink", tipoLink.getIdTipoLink())
				.claim("dataGeracao", Instant.now().toString())
				.setExpiration(new Date(System.currentTimeMillis() + jwtExpiration))
				.signWith(getSecretKey(), SignatureAlgorithm.HS256)
				.compact();

		// Usa o endpoint do Enum e HTTPS por padrão
		String url = "https://" + enderecoServidor + ":" + portaServidor + contextPath + tipoLink.getEndPoint() + token;

		Link link = new Link();
		link.setUsuario(usuario);
		link.setTipoLink(tipoLinkEntidade);
		link.setDescricao("Link gerado para usuário: " + usuario.getLogin());
		link.setUrl(url);
		link.setToken(token);
		link.setDataCriacao(new java.sql.Timestamp(System.currentTimeMillis()));

		linkRepository.save(link);

		return url;
	}

	@Override
	public boolean validarLink(String token) {
		try {
			// 1. Tenta extrair as informações. Isso valida a assinatura E a expiração do JWT.
			extrairInformacoesDoToken(token);

			// 2. Verifica se o link ainda existe no banco de dados
			return linkRepository.findByToken(token).isPresent();
			
		} catch (JwtException e) {
			return false;
		}
	}

	@Override
	public InformacoesTokenDto extrairInformacoesDoToken(String token) {
		try {
			Jws<Claims> claimsJws = Jwts.parserBuilder()
					.setSigningKey(getSecretKey())
					.build()
					.parseClaimsJws(token);

			Claims claims = claimsJws.getBody();

			// Recupera campos do token
			String uuid = claims.get("uuid", String.class);
			Long idUsuario = claims.get("idUsuario", Long.class); 
			Integer idInstituicao = claims.get("idInstituicao", Integer.class);
			String dataGeracao = claims.get("dataGeracao", String.class);
			Integer idCoordenacao = claims.get("idCoordenacao", Integer.class);
			Integer idTipoLink = claims.get("idTipoLink", Integer.class);

			if (idCoordenacao != null) {
				return new InformacoesTokenDto(uuid, idUsuario, idInstituicao, idCoordenacao, dataGeracao, idTipoLink);
			} else {
				return new InformacoesTokenDto(uuid, idUsuario, dataGeracao, idTipoLink);
			}

		} catch (JwtException e) {
			throw new RuntimeException("Token inválido ou expirado", e);
		}
	}

	@Override
	public TipoLink retornarTipoLinkPeloId(Integer idTipoLink) {
		return tipoLinkRepository.findById(idTipoLink)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "TipoLink não encontrado"));
	}
}