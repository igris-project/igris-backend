package com.datamonki.igris.security;

import java.io.IOException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired; // Usar para injeção via construtor
import org.springframework.lang.NonNull; // Para anotação @NonNull
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.datamonki.igris.usuario.dto.UsuarioSecurityDto;
// import com.datamonki.igris.usuario.repository.UsuarioPerfilRepository; // Não é necessário aqui

import io.jsonwebtoken.JwtException; // Capturar exceções do JWT
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

	private static final Logger logger = LoggerFactory.getLogger(JwtAuthenticationFilter.class);

	private final JwtUtil jwtUtil;

	@Autowired
	public JwtAuthenticationFilter(JwtUtil jwtUtil) {
		this.jwtUtil = jwtUtil;
	}

	@Override
	protected void doFilterInternal(
			@NonNull HttpServletRequest request,
			@NonNull HttpServletResponse response,
			@NonNull FilterChain filterChain)
			throws ServletException, IOException {

		String token = null;

		// 1. Extrai o token do cookie "token"
		if (request.getCookies() != null) {
			for (Cookie cookie : request.getCookies()) {
				if ("token".equals(cookie.getName())) {
					token = cookie.getValue();
					break;
				}
			}
		}

		String username = null;

		// 2. Se o token foi encontrado, tenta extrair o username
		if (token != null) {
			try {
				username = jwtUtil.extractUsername(token);
			} catch (JwtException e) {
				logger.warn("Token JWT inválido ou expirado: {}", e.getMessage());
			}
		}

		// 3. Se temos username E não há autenticação no contexto atual
		if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
			// 4. Valida o token (assinatura, expiração e username)
			if (jwtUtil.validateToken(token, username)) {
				// 5. Se válido, extrai as claims e cria o UserDetails
				try {
					String nome = jwtUtil.extractClaim(token, "nome", String.class);
					String perfil = jwtUtil.extractClaim(token, "perfil", String.class);
					String instituicao = jwtUtil.extractClaim(token, "instituicao", String.class);
					Integer idInstituicao = jwtUtil.extractClaim(token, "idInstituicao", Integer.class);
					Long id = jwtUtil.extractClaim(token, "id", Long.class);
					String email = jwtUtil.extractClaim(token, "email", String.class);

					// Cria o objeto UserDetails (UsuarioSecurityDto)
					UsuarioSecurityDto userDetails = new UsuarioSecurityDto(id, username, nome, "", perfil, instituicao,
							idInstituicao, email);

					// Cria o objeto Authentication
					UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(
							userDetails, null, userDetails.getAuthorities());

					// Seta detalhes da requisição (IP, etc.)
					authenticationToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

					// Define a autenticação no SecurityContextHolder
					SecurityContextHolder.getContext().setAuthentication(authenticationToken);
					logger.debug("Usuário autenticado via JWT: {}, Perfil: {}", username, perfil);

				} catch (JwtException e) {
					logger.error("Erro ao extrair claims do token JWT validado para {}: {}", username, e.getMessage());
				}
			} else {
                 logger.warn("Token JWT considerado inválido após extração do username para: {}", username);
            }
		} else {
             if (token != null && username == null) {
                 // Situação estranha: token existe mas não extraiu username (já logado pelo catch JwtException)
             } else if (username != null && SecurityContextHolder.getContext().getAuthentication() != null) {
                  // Usuário já autenticado na sessão, não faz nada
                 logger.trace("Usuário {} já autenticado no contexto.", username);
             }
             // else: token é null, requisição anônima ou será tratada por outro filtro/mecanismo
        }

		// 6. Continua a cadeia de filtros
		filterChain.doFilter(request, response);
	}
}
