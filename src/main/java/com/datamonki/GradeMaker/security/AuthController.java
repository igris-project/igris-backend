package com.datamonki.GradeMaker.security;

import com.datamonki.GradeMaker.dto.CurrentUserDto;
import com.datamonki.GradeMaker.dto.UsuarioOverViewDto;
import com.datamonki.GradeMaker.dto.UsuarioSecurityDto;
import com.datamonki.GradeMaker.response.ApiResponse;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;

import lombok.Getter;
import lombok.Setter;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;

    public AuthController(AuthenticationManager authenticationManager, JwtUtil jwtUtil) {
        this.authenticationManager = authenticationManager;
        this.jwtUtil = jwtUtil;
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse> login(@RequestBody AuthRequest authRequest, HttpServletResponse response) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(authRequest.getEmail(), authRequest.getSenha()));

            UsuarioSecurityDto userDetails = (UsuarioSecurityDto) authentication.getPrincipal();

            String token = jwtUtil.generateToken(
                    userDetails.getUsername(),
                    userDetails.getPerfilAtivo(),
                    userDetails.getInstituicaoAtiva()
            );

            Cookie cookie = new Cookie("token", token);
            cookie.setHttpOnly(true);
            cookie.setSecure(true); // colocar false se for testar localmente sem HTTPS
            cookie.setPath("/");
            cookie.setMaxAge(10 * 60 * 60); // 10 horas

            response.addCookie(cookie);

            return ResponseEntity.ok(new ApiResponse("Logado com sucesso", null));
        } catch (Exception e) {
            return ResponseEntity.status(401).body(new ApiResponse("Falha ao logar", null));
        }
    }

    @PostMapping("/logout")
    public void logout(HttpServletResponse response) {
        Cookie cookie = new Cookie("token", null);
        cookie.setHttpOnly(true);
        cookie.setSecure(false); // deixar true em produção
        cookie.setPath("/");
        cookie.setMaxAge(0);

        response.addCookie(cookie);
    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponse> getCurrentUser(@CookieValue(value = "token", required = false) String token) {
        if (token == null) {
            return ResponseEntity.status(401).body(new ApiResponse("Usuário não autenticado", null));
        }

        try {
            String email = jwtUtil.extractUsername(token);
            String perfil = jwtUtil.extractClaim(token, "perfil", String.class);
            String instituicao = jwtUtil.extractClaim(token, "instituicao", String.class);

            UsuarioSecurityDto user = new UsuarioSecurityDto(email, "", "", perfil, instituicao);

            Authentication authentication = new UsernamePasswordAuthenticationToken(
                    user, null, user.getAuthorities());
            SecurityContextHolder.getContext().setAuthentication(authentication);

            CurrentUserDto currentUserDto= new CurrentUserDto(user);
            return ResponseEntity.ok(new ApiResponse("Usuário autenticado", currentUserDto));
        } catch (Exception e) {
            return ResponseEntity.status(401).body(new ApiResponse("Token inválido ou expirado", null));
        }
    }

    public static UsuarioSecurityDto getAuthenticatedUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof UsuarioSecurityDto) {
            return (UsuarioSecurityDto) authentication.getPrincipal();
        }
        throw new RuntimeException("Usuário não autenticado");
    }
}

@Getter
@Setter
class AuthRequest {
    private String email;
    private String senha;
}
