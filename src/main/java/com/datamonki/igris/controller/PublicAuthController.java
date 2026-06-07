package com.datamonki.igris.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.datamonki.igris.common.exception.IdNotFoundException;
import com.datamonki.igris.common.exception.ValidationException;
import com.datamonki.igris.common.response.ApiErrorResponse;
import com.datamonki.igris.common.response.ApiResponse;
import com.datamonki.igris.security.JwtUtil;
import com.datamonki.igris.security.dto.AuthRequestDto;
import com.datamonki.igris.usuario.dto.SenhaDto;
import com.datamonki.igris.usuario.dto.UsuarioSecurityDto;
import com.datamonki.igris.usuario.service.UsuarioService;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Controller para endpoints de autenticação públicos (não requerem token prévio),
 * como login e recuperação de senha.
 */
@RestController
@RequestMapping("/public/auth")
public class PublicAuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final UsuarioService usuarioService;

    // Logger usando a classe correta
    private static final Logger logger = LoggerFactory.getLogger(PublicAuthController.class);

    @Autowired
    public PublicAuthController(AuthenticationManager authenticationManager, JwtUtil jwtUtil, UsuarioService usuarioService) {
        this.authenticationManager = authenticationManager;
        this.jwtUtil = jwtUtil;
        this.usuarioService = usuarioService;
    }

    /**
     * Autentica um usuário e retorna um cookie HttpOnly com o token JWT.
     * @param authRequestDto DTO com login e senha.
     * @param response HttpServletResponse para adicionar o cookie.
     * @return ResponseEntity indicando sucesso ou falha na autenticação.
     */
    @PostMapping("/login")
    public ResponseEntity<Object> login(@RequestBody AuthRequestDto authRequestDto, HttpServletResponse response) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(authRequestDto.login(), authRequestDto.senha()));

            UsuarioSecurityDto userDetails = (UsuarioSecurityDto) authentication.getPrincipal();

            String token = jwtUtil.generateToken(
                    userDetails.getUsername(),         
                    userDetails.getNome(),
                    userDetails.getApelido(),
                    userDetails.getPerfilAtivo(),
                    userDetails.getInstituicaoAtiva(),
                    userDetails.getIdInstituicao(),
                    userDetails.getId(),               
                    userDetails.getEmail()
            );

            Cookie cookie = new Cookie("token", token);
            cookie.setHttpOnly(true);
            // cookie.setSecure(true); // Ativar em produção (HTTPS)
            cookie.setSecure(false); // Usar false para desenvolvimento local HTTP
            cookie.setPath("/"); // Cookie válido para todo o domínio/aplicação
            cookie.setMaxAge(10 * 60 * 60); // Ex: 10 horas

            response.addCookie(cookie);
            logger.info("Login bem-sucedido para usuário: {}", userDetails.getUsername());

            ApiResponse<Void> responseApi = ApiResponse.success("Login realizado com sucesso");
            return ResponseEntity.ok(responseApi);

        } catch (BadCredentialsException e) {
            logger.warn("Tentativa de login falhou (credenciais inválidas) para: {}", authRequestDto.login());
            ApiErrorResponse responseApi = new ApiErrorResponse.Builder(HttpStatus.UNAUTHORIZED.value(), "Login ou senha inválidos").build();
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(responseApi);
        } catch (AuthenticationException e) {
             logger.error("Erro de autenticação (não BadCredentials) para {}: {}", authRequestDto.login(), e.getMessage());
            ApiErrorResponse responseApi = new ApiErrorResponse.Builder(HttpStatus.UNAUTHORIZED.value(), "Falha na autenticação: " + e.getMessage()).build();
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(responseApi);
        } catch (Exception e) {
            logger.error("Erro inesperado durante o login para {}: {}", authRequestDto.login(), e.getMessage(), e);
            ApiErrorResponse responseApi = new ApiErrorResponse.Builder(HttpStatus.INTERNAL_SERVER_ERROR.value(), "Erro interno durante o login").build();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(responseApi);
        }
    }

    /**
     * Inicia o processo de recuperação de senha enviando um email com link.
     * @param email Email do usuário que esqueceu a senha.
     * @return ResponseEntity indicando sucesso (mesmo que o email não exista, por segurança).
     */
	@PostMapping("/esqueci-senha")
	public ResponseEntity<Object> solicitarRecuperacaoSenha(@RequestParam String email){
		try {
			usuarioService.solicitarRecuperacaoSenha(email);
			ApiResponse<Void> response = ApiResponse.success("Se o email estiver cadastrado, um link para redefinição de senha foi enviado.");
			return ResponseEntity.status(HttpStatus.OK).body(response);
		} catch (RuntimeException e) {
			logger.error("Erro ao processar solicitação de recuperação de senha para {}: {}", email, e.getMessage());
            ApiErrorResponse responseApi = new ApiErrorResponse.Builder(HttpStatus.INTERNAL_SERVER_ERROR.value(), "Não foi possível processar a solicitação. Tente novamente mais tarde.").build();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(responseApi);
		}
	}

    /**
     * Redefine a senha do usuário utilizando um token válido de recuperação.
     * @param token O token JWT recebido no link de recuperação.
     * @param senhaDto DTO contendo a nova senha e a confirmação.
     * @return ResponseEntity indicando sucesso ou falha na redefinição.
     */
	@PostMapping("/redefinir-senha/{token}")
	public ResponseEntity<Object> redefinirSenhaComToken(@PathVariable String token, @RequestBody SenhaDto senhaDto) {
		try {
			usuarioService.validarTokenEAtualizarSenha(token, senhaDto);
			ApiResponse<Void> response = ApiResponse.success("Senha redefinida com sucesso.");
			return ResponseEntity.ok(response);
		} catch (AccessDeniedException e) {
             logger.warn("Tentativa de redefinir senha com token inválido/expirado.");
             ApiErrorResponse responseApi = new ApiErrorResponse.Builder(HttpStatus.BAD_REQUEST.value(), e.getMessage()).build();
             return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(responseApi);
        } catch (ValidationException e) {
             ApiErrorResponse responseApi = new ApiErrorResponse.Builder(HttpStatus.BAD_REQUEST.value(), "Erro na validação da nova senha")
                                             .build();
             return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(responseApi);
        } catch (IdNotFoundException e) { 
             logger.error("Usuário associado ao token de redefinição não encontrado: {}", e.getMessage());
             ApiErrorResponse responseApi = new ApiErrorResponse.Builder(HttpStatus.NOT_FOUND.value(), e.getMessage()).build();
             return ResponseEntity.status(HttpStatus.NOT_FOUND).body(responseApi);
        } catch (Exception e) {
			logger.error("Erro inesperado ao redefinir senha com token: {}", e.getMessage(), e);
            ApiErrorResponse responseApi = new ApiErrorResponse.Builder(HttpStatus.INTERNAL_SERVER_ERROR.value(), "Falha ao redefinir a senha.").build();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(responseApi);
		}
	}

    /**
     * Valida se um token de troca de senha é válido (tipo, assinatura, expiração, existência).
     * @param token O token JWT do link.
     * @return ResponseEntity indicando se o token é válido.
     */
	@PostMapping("/link/validar-token/troca-senha/{token}")
	public ResponseEntity<ApiResponse<Boolean>> validarTokenDeTrocaSenha(@PathVariable String token) {
		boolean resultado = usuarioService.isTokenTrocaSenhaValido(token);
		String mensagem = resultado ? "Token válido para troca de senha." : "Token inválido ou expirado.";
		ApiResponse<Boolean> response = new ApiResponse.Builder<Boolean>(HttpStatus.OK.value(), mensagem).data(resultado).build();
		return ResponseEntity.ok(response);
	}
}
