package com.datamonki.GradeMaker.security;

import com.datamonki.GradeMaker.common.response.ApiResponse;
import com.datamonki.GradeMaker.usuario.dto.CurrentUserDto;
import com.datamonki.GradeMaker.usuario.dto.UsuarioOverViewDto;
import com.datamonki.GradeMaker.usuario.dto.UsuarioSecurityDto;
import com.datamonki.GradeMaker.usuario.model.UsuarioPerfil;
import com.datamonki.GradeMaker.usuario.repository.UsuarioPerfilRepository;
import com.datamonki.GradeMaker.usuario.repository.UsuarioRepository;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;

import lombok.Getter;
import lombok.Setter;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;




@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;

    @Autowired
    private UsuarioRepository usuarioRepository;
    
    @Autowired
    private UsuarioPerfilRepository usuarioPerfilRepository;
    
    
    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);

    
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
                userDetails.getNome(),               
                userDetails.getPerfilAtivo(),         
                userDetails.getInstituicaoAtiva(),  
                userDetails.getIdInstituicao()        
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


    @PostMapping("/logout")
    public void logout(HttpServletResponse response) {
        Cookie cookie = new Cookie("token", null);
        cookie.setHttpOnly(true);
        cookie.setSecure(false); // deixar true em produção
        cookie.setPath("/");
        cookie.setMaxAge(0);

        response.addCookie(cookie);
    }
    
    
    @PostMapping("/trocar-perfil")
    public ResponseEntity<ApiResponse> trocarPerfil(@CookieValue("token") String token,
                                                    @RequestBody TrocaPerfilRequest request,
                                                    HttpServletResponse response) {
        try {
            String email = jwtUtil.extractUsername(token);
            String novoPerfil = request.getNovoPerfil();
            Integer idInstituicao = request.getIdInstituicao();

            Optional<UsuarioPerfil> up = usuarioPerfilRepository
                    .findByUsuarioEmailAndPerfilNomeAndInstituicaoId(email, novoPerfil, idInstituicao);

            

            logger.info("Tentativa de troca de perfil:");
            logger.info("Email extraído do token: {}", email);
            logger.info("Novo perfil recebido: {}", novoPerfil);
            logger.info("Id da Instituição recebido: {}", idInstituicao);
          
            
            
            
            if (up.isEmpty()) {
                return ResponseEntity.status(403).body(new ApiResponse("Perfil ou instituição inválidos", null));
            }

            UsuarioPerfil usuarioPerfil = up.get();

            String novoToken = jwtUtil.generateToken(
                email,
                usuarioPerfil.getUsuario().getNome(),
                usuarioPerfil.getPerfil().getNome(),
                usuarioPerfil.getInstituicao().getNome(),
                usuarioPerfil.getInstituicao().getId()
            );
            

            Cookie cookie = new Cookie("token", novoToken);
            cookie.setHttpOnly(true);
            cookie.setSecure(true); // false em dev se necessário
            cookie.setPath("/");
            cookie.setMaxAge(10 * 60 * 60);

            response.addCookie(cookie);

            return ResponseEntity.ok(new ApiResponse("Perfil alterado com sucesso", null));
        } catch (Exception e) {
            return ResponseEntity.status(401).body(new ApiResponse("Erro ao trocar perfil", null));
        }
    }
    

    @GetMapping("/me")
    public ResponseEntity<ApiResponse> getCurrentUser(@CookieValue(value = "token", required = false) String token) {
        if (token == null) {
            return ResponseEntity.status(401).body(new ApiResponse("Usuário não autenticado", null));
        }

        try {
            String email = jwtUtil.extractUsername(token);
            String nome = jwtUtil.extractClaim(token, "nome", String.class);
            String perfil = jwtUtil.extractClaim(token, "perfil", String.class);
            String instituicao = jwtUtil.extractClaim(token, "instituicao", String.class);
            Integer idInstituicao = jwtUtil.extractClaim(token, "idInstituicao", Integer.class);

            UsuarioSecurityDto user = new UsuarioSecurityDto(email, nome, "", perfil, instituicao, idInstituicao);

            Authentication authentication = new UsernamePasswordAuthenticationToken(
                    user, null, user.getAuthorities());
            SecurityContextHolder.getContext().setAuthentication(authentication);

            CurrentUserDto currentUserDto = new CurrentUserDto(user);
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
    

    @GetMapping("/perfis-disponiveis")
    public ResponseEntity<ApiResponse> listarPerfis() {
    	UsuarioSecurityDto usuarioLogado = getAuthenticatedUser();
        List<UsuarioPerfil> perfis = usuarioPerfilRepository.findByUsuarioEmail(usuarioLogado.getEmail());

        List<Map<String, Object>> dados = perfis.stream().map(up -> {
            Map<String, Object> map = new HashMap<>();
            map.put("perfil", up.getPerfil().getNome());
            map.put("instituicao", up.getInstituicao().getNome());
            map.put("idInstituicao", up.getInstituicao().getId());
            return map;
        }).toList();

        return ResponseEntity.ok(new ApiResponse("Perfis encontrados", dados));
    }

    
}

@Getter
@Setter
class AuthRequest {
    private String email;
    private String senha;
}


@Getter 
@Setter
class TrocaPerfilRequest {
    private String novoPerfil;      // ex: "ACESSO_COORDENADOR"
    private Integer idInstituicao;  // ex: 37
}

