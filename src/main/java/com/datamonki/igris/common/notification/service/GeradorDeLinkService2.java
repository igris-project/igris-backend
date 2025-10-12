package com.datamonki.igris.common.notification.service;

import java.time.Instant;
import java.util.Date;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.datamonki.igris.usuario.model.Usuario;
import com.datamonki.igris.usuario.repository.UsuarioRepository;
import com.datamonki.igris.common.link.Link;
import com.datamonki.igris.common.link.LinkRepository;
import com.datamonki.igris.common.link.TipoLink;
import com.datamonki.igris.common.link.TipoLinkRepository;
import com.datamonki.igris.usuario.dto.UsuarioSecurityDto;
import io.jsonwebtoken.security.Keys; // Para Keys.hmacShaKeyFor(...)
import javax.crypto.SecretKey; // Para SecretKey
import java.nio.charset.StandardCharsets; // Para StandardCharsets.UTF_8

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;

@Service
public class GeradorDeLinkService2 {

	@Autowired
	private LinkRepository linkRepository;

	@Autowired
	private TipoLinkRepository tipoLinkRepository;

	@Autowired
	private UsuarioRepository usuarioRepository;

	@Value("${spring.boot.security.jwt.secret}")
	private String jwtSecret;

	@Value("${server.address}")
	private String enderecoServidor;

	@Value("${server.port}")
	private String portaServidor;

	@Value("${server.servlet.context-path}")
	private String contextPath;

	private final long jwtExpiration = 24 * 60 * 60 * 1000; // 24h

	private SecretKey getSecretKey() {
		return Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
	}

	public GeradorDeLinkService2(LinkRepository linkRepository, TipoLinkRepository tipoLinkRepository,
			UsuarioRepository usuarioRepository) {
		this.linkRepository = linkRepository;
		this.tipoLinkRepository = tipoLinkRepository;
		this.usuarioRepository = usuarioRepository;
	}

	public String gerarLinkDinamico( Integer idUsuario, Integer idInstituicao, Integer idCoordenacao,
			String endPoint, Integer idTipoLink) {

		UUID uuid = UUID.randomUUID();

		String token = Jwts.builder().claim("uuid", uuid.toString()).claim("idUsuario", idUsuario)
				.claim("idInstituicao", idInstituicao).claim("idCoordenacao", idCoordenacao)
				.claim("dataGeracao", Instant.now().toString())
				.setExpiration(new Date(System.currentTimeMillis() + jwtExpiration))
				.signWith(getSecretKey(), SignatureAlgorithm.HS256).compact();

		String url = "http://" + enderecoServidor + ":" + portaServidor + contextPath + endPoint + token;


		Link link = new Link();
		link.setUsuario(usuarioRepository.findById(idUsuario).get());
		TipoLink tipoLink = tipoLinkRepository.findById(idTipoLink)
				.orElseThrow(() -> new RuntimeException("TipoLink não encontrado: " + idTipoLink));
		link.setTipoLink(tipoLink);
		link.setDescricao("Link gerado para usuário: " + usuarioRepository.findById(idUsuario).get().getLogin());
		link.setUrl(url);
		link.setDataCriacao(new java.sql.Timestamp(System.currentTimeMillis()));

		linkRepository.save(link);

		return url;
	}

	
	public String gerarLinkDinamico( Integer idUsuario, Integer idInstituicao, 
			String endPoint, Integer idTipoLink) {

		UUID uuid = UUID.randomUUID();

		String token = Jwts.builder().claim("uuid", uuid.toString()).claim("idUsuario", idUsuario)
				.claim("idInstituicao", idInstituicao)
				.claim("dataGeracao", Instant.now().toString())
				.setExpiration(new Date(System.currentTimeMillis() + jwtExpiration))
				.signWith(getSecretKey(), SignatureAlgorithm.HS256).compact();

		String url = "http://"  + enderecoServidor + ":" + portaServidor + contextPath + endPoint + token;

		Link link = new Link();
		link.setUsuario(usuarioRepository.findById(idUsuario).get());
		TipoLink tipoLink = tipoLinkRepository.findById(idTipoLink)
				.orElseThrow(() -> new RuntimeException("TipoLink não encontrado: " + idTipoLink));
		link.setTipoLink(tipoLink);
		link.setDescricao("Link gerado para usuário: " + usuarioRepository.findById(idUsuario).get().getLogin());
		link.setUrl(url);
		link.setDataCriacao(new java.sql.Timestamp(System.currentTimeMillis()));

		linkRepository.save(link);

		return url;
	}
	
	
	
	
	
	
	public boolean validarLink(String url) {
		Link link = linkRepository.findByUrl(url).orElse(null);
		if (link == null)
			return false;

		Instant dataCriacao = link.getDataCriacao().toInstant();
		Instant agora = Instant.now();

		// Verifica validade em milissegundos usando o tempo definido no service
		return agora.isBefore(dataCriacao.plusMillis(jwtExpiration));
	}
}
