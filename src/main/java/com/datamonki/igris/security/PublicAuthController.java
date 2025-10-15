package com.datamonki.igris.security;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.datamonki.igris.common.link.ValidacaoLinkDto;
import com.datamonki.igris.common.response.ApiErrorResponse;
import com.datamonki.igris.common.response.ApiResponse;
import com.datamonki.igris.security.dto.AuthRequestDto;
import com.datamonki.igris.usuario.dto.SenhaDto;
import com.datamonki.igris.usuario.dto.UsuarioSecurityDto;
import com.datamonki.igris.usuario.service.UsuarioService;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;

@RestController
@RequestMapping("/public/auth")
public class PublicAuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;

	@Autowired
	private UsuarioService usuarioService;
    
    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);

    public PublicAuthController(AuthenticationManager authenticationManager, JwtUtil jwtUtil) {
        this.authenticationManager = authenticationManager;
        this.jwtUtil = jwtUtil;
    }

    @PostMapping("/login")
    public ResponseEntity<Object> login(@RequestBody AuthRequestDto authRequestDto, HttpServletResponse response) {  
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(authRequestDto.login(), authRequestDto.senha()));

            UsuarioSecurityDto userDetails = (UsuarioSecurityDto) authentication.getPrincipal();

            String token = jwtUtil.generateToken(
                userDetails.getUsername(),            
                userDetails.getNome(),               
                userDetails.getPerfilAtivo(),         
                userDetails.getInstituicaoAtiva(),  
                userDetails.getIdInstituicao(),
                userDetails.getId(),
                userDetails.getEmail()
            );

            Cookie cookie = new Cookie("token", token);
            cookie.setHttpOnly(true);
            cookie.setSecure(false); // colocar false em dev se necessário
            cookie.setPath("/");
            cookie.setMaxAge(10 * 60 * 60); // 10 horas

            response.addCookie(cookie);

            ApiResponse<Void> responseApi = ApiResponse.success("Logado com sucesso");
            return ResponseEntity.status(HttpStatus.OK).body(responseApi);
        } catch (BadCredentialsException e) {
            ApiErrorResponse responseApi = new ApiErrorResponse.Builder(HttpStatus.UNAUTHORIZED.value(), "Credenciais inválidas").build();
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(responseApi);
        } catch (AuthenticationException e) {
            ApiErrorResponse responseApi = new ApiErrorResponse.Builder(HttpStatus.UNAUTHORIZED.value(), "Falha na autenticação").build();
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(responseApi);
        } catch (Exception e) {
            logger.error("Erro inesperado durante login", e);
            ApiErrorResponse responseApi = new ApiErrorResponse.Builder(HttpStatus.INTERNAL_SERVER_ERROR.value(), "Falha ao logar").build();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(responseApi); 
        }
    }

	@PostMapping("/esqueci-senha")
	public ResponseEntity<Object> esqueciSenha(@RequestParam String email){
		try {
			usuarioService.esqueciSenha(email); 
			ApiResponse<Void> response = ApiResponse.success("Email enviado com sucesso");
			return ResponseEntity.status(HttpStatus.OK).body(response);
		} catch (IllegalArgumentException e) {
			ApiErrorResponse response = new ApiErrorResponse.Builder(HttpStatus.BAD_REQUEST.value(), "Email inválido").build();
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
		} catch (Exception e) {
			logger.error("Erro inesperado ao enviar email", e);
			ApiErrorResponse response = new ApiErrorResponse.Builder(HttpStatus.INTERNAL_SERVER_ERROR.value(), "Falha ao enviar email").build();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response); 
		}
	}
    
	@GetMapping("/trocar-senha/{token}")
	public ResponseEntity<Object> validarTokenTrocarSenha(@PathVariable String token, @RequestBody SenhaDto senhaDto) {
		try {
			usuarioService.validarTokenTrocaSenha(token, senhaDto); 
			ApiResponse<Void> response = ApiResponse.success("Token validado com sucesso");
			return ResponseEntity.status(HttpStatus.OK).body(response);
		} catch (IllegalArgumentException e) {
			ApiErrorResponse response = new ApiErrorResponse.Builder(HttpStatus.BAD_REQUEST.value(), "Token inválido").build();
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
		} catch (Exception e) {
			logger.error("Erro inesperado ao validar token", e);
			ApiErrorResponse response = new ApiErrorResponse.Builder(HttpStatus.INTERNAL_SERVER_ERROR.value(), "Falha ao validar token").build();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
		}
	}
	
	@GetMapping("/link/validar-token/troca-senha/{token}")
	public ResponseEntity<Object> validarTokenTrocaSenha(@PathVariable String token) {

		ValidacaoLinkDto resultado = usuarioService.validarTokenDeCadastroProfessor(token);

		ApiResponse<ValidacaoLinkDto> response;
		if (resultado.resultado()) {
			response = ApiResponse.success("Token válidado", resultado);
		} else {
			response = ApiResponse.success("Token inválidado", resultado);
		}

		return ResponseEntity.status(HttpStatus.CREATED).body(response);
	}
	
	
	
	
}