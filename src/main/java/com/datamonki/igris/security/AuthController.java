package com.datamonki.igris.security;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.datamonki.igris.common.response.ApiErrorResponse;
import com.datamonki.igris.common.response.ApiResponse;
import com.datamonki.igris.security.dto.TrocaPerfilRequestDto;
import com.datamonki.igris.usuario.dto.CurrentUserDto;
import com.datamonki.igris.usuario.dto.UsuarioSecurityDto;
import com.datamonki.igris.usuario.model.UsuarioPerfil;
import com.datamonki.igris.usuario.repository.UsuarioPerfilRepository;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;

@RestController
@RequestMapping({"/auth"})
public class AuthController {

    private final JwtUtil jwtUtil;

    @Autowired
    private UsuarioPerfilRepository usuarioPerfilRepository;

    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);

    public AuthController(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @PostMapping("/logout")
    public ResponseEntity<Object> logout(HttpServletResponse response) {
        Cookie cookie = new Cookie("token", null);
        cookie.setHttpOnly(true);
        cookie.setSecure(true);
        cookie.setPath("/");
        cookie.setMaxAge(0);

        response.addCookie(cookie);
        
        ApiResponse<Void> apiResponse = ApiResponse.success("Logout realizado com sucesso");
        return ResponseEntity.ok(apiResponse);
    }

    @PostMapping("/trocar-perfil")
    public ResponseEntity<Object> trocarPerfil(@CookieValue(value = "token", required = false) String token,
            @RequestBody TrocaPerfilRequestDto request,
            HttpServletResponse response) {
        try {
            if (token == null) {
                ApiErrorResponse responseApi = new ApiErrorResponse.Builder(HttpStatus.UNAUTHORIZED.value(),
                        "Usuário não autenticado").build();
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(responseApi);
            }
            
            String login = jwtUtil.extractUsername(token);
            String novoPerfil = request.perfil();
            Integer idInstituicao = request.idInstituicao();

            Optional<UsuarioPerfil> up = usuarioPerfilRepository
                    .findByUsuarioLoginAndPerfilNomeAndInstituicaoIdInstituicaoAndAtivoTrue(login, novoPerfil, idInstituicao);

            if (up.isEmpty()) {
                ApiErrorResponse responseApi = new ApiErrorResponse.Builder(HttpStatus.FORBIDDEN.value(),
                        "Perfil ou instituição inválidos/inativos").build();
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(responseApi);
            }

            UsuarioPerfil usuarioPerfil = up.get();

            String novoToken = jwtUtil.generateToken(
                    login,
                    usuarioPerfil.getUsuario().getNome(),
                    usuarioPerfil.getPerfil().getNome(),
                    usuarioPerfil.getInstituicao().getNome(),
                    usuarioPerfil.getInstituicao().getIdInstituicao(),
                    usuarioPerfil.getUsuario().getIdUsuario(),
                    usuarioPerfil.getEmailUsuario());

            Cookie cookie = new Cookie("token", novoToken);
            cookie.setHttpOnly(true);
            cookie.setSecure(true);
            cookie.setPath("/");
            cookie.setMaxAge(10 * 60 * 60);

            response.addCookie(cookie);

            ApiResponse<Void> responseApi = ApiResponse.success("Perfil alterado com sucesso");
            return ResponseEntity.status(HttpStatus.OK).body(responseApi);
        } catch (Exception e) {
            logger.error("Error switching profile: {}", e.getMessage());
            ApiErrorResponse responseApi = new ApiErrorResponse.Builder(HttpStatus.UNAUTHORIZED.value(), "Erro ao trocar perfil: " + e.getMessage()).build();
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(responseApi);
        }
    }

    @GetMapping("/me")
    public ResponseEntity<Object> getCurrentUser(
            @CookieValue(value = "token", required = false) String token) { 
        if (token == null) {
            ApiErrorResponse response = new ApiErrorResponse.Builder(HttpStatus.UNAUTHORIZED.value(), "Usuário não autenticado").build();
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }

        try {
            String login = jwtUtil.extractUsername(token);
            String nome = jwtUtil.extractClaim(token, "nome", String.class);
            String perfil = jwtUtil.extractClaim(token, "perfil", String.class);
            String instituicao = jwtUtil.extractClaim(token, "instituicao", String.class);
            Integer idInstituicao = jwtUtil.extractClaim(token, "idInstituicao", Integer.class);
            Integer id = jwtUtil.extractClaim(token, "id", Integer.class);
            String email = jwtUtil.extractClaim(token, "email", String.class);

            logger.debug("Token data - login: {}, nome: {}, perfil: {}, id: {}", login, nome, perfil, id);
            
            UsuarioSecurityDto user = new UsuarioSecurityDto(id, login, nome, "", perfil, instituicao, idInstituicao,
                    email);

            Authentication authentication = new UsernamePasswordAuthenticationToken(
                    user, null, user.getAuthorities());
            SecurityContextHolder.getContext().setAuthentication(authentication);

            CurrentUserDto currentUserDto = new CurrentUserDto(user);
            ApiResponse<CurrentUserDto> response = ApiResponse.success("Usuário autenticado", currentUserDto);
            return ResponseEntity.status(HttpStatus.OK).body(response);
        } catch (Exception e) {
            logger.error("Error getting current user: {}", e.getMessage());
            ApiErrorResponse response = new ApiErrorResponse.Builder(HttpStatus.UNAUTHORIZED.value(), "Token inválido ou expirado: " + e.getMessage()).build();
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }
    }

    @GetMapping("/perfis-disponiveis")
    public ResponseEntity<Object> listarPerfis(
            @CookieValue(value = "token", required = false) String token) {
        if (token == null) {
            ApiErrorResponse response = new ApiErrorResponse.Builder(HttpStatus.UNAUTHORIZED.value(), "Usuário não autenticado").build();
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }
        
        try {
            String login = jwtUtil.extractUsername(token);
            List<UsuarioPerfil> perfis = usuarioPerfilRepository.findPerfisAtivosByUsuarioLogin(login);
    
            List<Map<String, Object>> dados = perfis.stream().map(up -> {
                Map<String, Object> map = new HashMap<>();
                map.put("perfil", up.getPerfil().getNome());
                map.put("instituicao", up.getInstituicao().getNome());
                map.put("idInstituicao", up.getInstituicao().getIdInstituicao());
                map.put("email", up.getEmailUsuario());
                return map;
            }).toList();
    
            ApiResponse<List<Map<String, Object>>> response = ApiResponse.successForList("Perfis encontrados", dados);
            return ResponseEntity.status(HttpStatus.OK).body(response);
        } catch (Exception e) {
            logger.error("Error listing available profiles: {}", e.getMessage());
            ApiErrorResponse response = new ApiErrorResponse.Builder(HttpStatus.UNAUTHORIZED.value(), "Token inválido ou expirado: " + e.getMessage()).build();
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }
    }
}
