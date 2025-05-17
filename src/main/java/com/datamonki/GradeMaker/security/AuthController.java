package com.datamonki.GradeMaker.security;

import com.datamonki.GradeMaker.common.response.ApiResponse;
import com.datamonki.GradeMaker.security.dto.TrocaPerfilRequestDto;
import com.datamonki.GradeMaker.usuario.dto.CurrentUserDto;
import com.datamonki.GradeMaker.usuario.dto.SenhaDto;
import com.datamonki.GradeMaker.usuario.dto.UsuarioOverViewDto;
import com.datamonki.GradeMaker.usuario.dto.UsuarioSecurityDto;
import com.datamonki.GradeMaker.usuario.model.UsuarioPerfil;
import com.datamonki.GradeMaker.usuario.repository.UsuarioPerfilRepository;
import com.datamonki.GradeMaker.usuario.repository.UsuarioRepository;
import com.datamonki.GradeMaker.usuario.service.UsuarioService;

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

    private final JwtUtil jwtUtil;

    @Autowired
    private UsuarioPerfilRepository usuarioPerfilRepository;
      
    
    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);

    
    public AuthController(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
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
                                                    @RequestBody TrocaPerfilRequestDto request,
                                                    HttpServletResponse response) {
        try {
            String login = jwtUtil.extractUsername(token);
            String novoPerfil = request.novoPerfil();
            Integer idInstituicao = request.idInstituicao();

            Optional<UsuarioPerfil> up = usuarioPerfilRepository
                    .findByUsuarioLoginAndPerfilNomeAndInstituicaoIdInstituicao(login, novoPerfil, idInstituicao);

                      
            
            if (up.isEmpty()) {
                return ResponseEntity.status(403).body(new ApiResponse("Perfil ou instituição inválidos", null));
            }

            UsuarioPerfil usuarioPerfil = up.get();

            String novoToken = jwtUtil.generateToken(
            	login,
                usuarioPerfil.getUsuario().getNome(),
                usuarioPerfil.getPerfil().getNome(),
                usuarioPerfil.getInstituicao().getNome(),
                usuarioPerfil.getInstituicao().getIdInstituicao(),
                usuarioPerfil.getUsuario().getIdUsuario(),
                usuarioPerfil.getEmailUsuario()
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
            String login = jwtUtil.extractUsername(token);
            String nome = jwtUtil.extractClaim(token, "nome", String.class);
            String perfil = jwtUtil.extractClaim(token, "perfil", String.class);
            String instituicao = jwtUtil.extractClaim(token, "instituicao", String.class);
            Integer idInstituicao = jwtUtil.extractClaim(token, "idInstituicao", Integer.class);
            Integer id = jwtUtil.extractClaim(token, "id", Integer.class);
            String email = jwtUtil.extractClaim(token, "email", String.class);
            
            UsuarioSecurityDto user = new UsuarioSecurityDto(id, login, nome, "", perfil, instituicao, idInstituicao, email);
            
            Authentication authentication = new UsernamePasswordAuthenticationToken(
                    user, null, user.getAuthorities());
            SecurityContextHolder.getContext().setAuthentication(authentication);

            CurrentUserDto currentUserDto = new CurrentUserDto(user);
            return ResponseEntity.ok(new ApiResponse("Usuário autenticado", currentUserDto));
        } catch (Exception e) {
            return ResponseEntity.status(401).body(new ApiResponse("Token inválido ou expirado", null));
        }
    }

    @GetMapping("/perfis-disponiveis")
    public ResponseEntity<ApiResponse> listarPerfis() {
    	UsuarioSecurityDto usuarioLogado = CustomUserDetailService.getAuthenticatedUser();
        List<UsuarioPerfil> perfis = usuarioPerfilRepository.findByUsuarioLogin(usuarioLogado.getLogin());

        List<Map<String, Object>> dados = perfis.stream().map(up -> {
            Map<String, Object> map = new HashMap<>();
            map.put("perfil", up.getPerfil().getNome());
            map.put("instituicao", up.getInstituicao().getNome());
            map.put("idInstituicao", up.getInstituicao().getIdInstituicao());
            map.put("email", up.getEmailUsuario());
            return map;
        }).toList();

        return ResponseEntity.ok(new ApiResponse("Perfis encontrados", dados));
    }


    

    
}





