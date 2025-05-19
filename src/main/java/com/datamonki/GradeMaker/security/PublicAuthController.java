package com.datamonki.GradeMaker.security;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.datamonki.GradeMaker.common.response.ApiResponse;
import com.datamonki.GradeMaker.security.dto.AuthRequestDto;
import com.datamonki.GradeMaker.usuario.dto.SenhaDto;
import com.datamonki.GradeMaker.usuario.dto.UsuarioSecurityDto;
import com.datamonki.GradeMaker.usuario.repository.UsuarioPerfilRepository;
import com.datamonki.GradeMaker.usuario.repository.UsuarioRepository;
import com.datamonki.GradeMaker.usuario.service.UsuarioService;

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
    public ResponseEntity<ApiResponse> login(@RequestBody AuthRequestDto authRequestDto, HttpServletResponse response) {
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
            cookie.setSecure(true); // colocar false em dev se necessário
            cookie.setPath("/");
            cookie.setMaxAge(10 * 60 * 60); // 10 horas

            response.addCookie(cookie);

            return ResponseEntity.ok(new ApiResponse("Logado com sucesso", null));
        } catch (Exception e) {
            return ResponseEntity.status(401).body(new ApiResponse("Falha ao logar", null));
        }
    }

	
	
//	@PostMapping("/esqueci-senha")
//	public ResponseEntity<ApiResponse> esqueciSenha(@RequestParam String email){
//		return usuarioService.esqueciSenha(email);
//	}
    
	@GetMapping("/trocar-senha/{token}")
	public ResponseEntity<ApiResponse> validarTokenTrocarSenha(@PathVariable String token, @RequestBody SenhaDto senhaDto) {
	    return usuarioService.validarToken(token, senhaDto);
	}
    
	
}
