package com.datamonki.igris.security;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors; // Importado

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
import com.datamonki.igris.usuario.repository.UsuarioPerfilRepository; // Corrigido para Repository

import io.jsonwebtoken.JwtException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Controller para operações de autenticação e gerenciamento de sessão
 * para usuários JÁ AUTENTICADOS (requer token JWT válido).
 */
@RestController
@RequestMapping("/auth")
public class AuthController {

    private final JwtUtil jwtUtil;
    private final UsuarioPerfilRepository usuarioPerfilRepository;

    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);

    @Autowired
    public AuthController(JwtUtil jwtUtil, UsuarioPerfilRepository usuarioPerfilRepository) {
        this.jwtUtil = jwtUtil;
        this.usuarioPerfilRepository = usuarioPerfilRepository;
    }

    /**
     * Realiza o logout invalidando o cookie do token.
     * @param response HttpServletResponse para manipular o cookie.
     * @return ResponseEntity indicando sucesso.
     */
    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(HttpServletResponse response) {
        Cookie cookie = new Cookie("token", null);
        cookie.setHttpOnly(true);
        // cookie.setSecure(true); // Manter true em produção (HTTPS)
        cookie.setSecure(false); // Definir como false se estiver testando em HTTP localmente
        cookie.setPath("/"); // Garante que o cookie é removido para todo o path
        cookie.setMaxAge(0); // Expira o cookie imediatamente

        response.addCookie(cookie);

        ApiResponse<Void> apiResponse = ApiResponse.success("Logout realizado com sucesso");
        return ResponseEntity.ok(apiResponse);
    }

    /**
     * Permite ao usuário trocar seu perfil ativo (entre os perfis/instituições válidos).
     * Gera um novo token JWT com o perfil/instituição selecionado.
     * @param token Token JWT atual do cookie.
     * @param request DTO com o nome do perfil e ID da instituição desejados.
     * @param response HttpServletResponse para setar o novo cookie.
     * @return ResponseEntity indicando sucesso ou erro.
     */
    @PostMapping("/trocar-perfil")
    public ResponseEntity<Object> trocarPerfil(@CookieValue(value = "token", required = false) String token,
            @RequestBody TrocaPerfilRequestDto request,
            HttpServletResponse response) {
        if (token == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ApiErrorResponse.Builder(HttpStatus.UNAUTHORIZED.value(), "Usuário não autenticado").build());
        }

        try {
            String login = jwtUtil.extractUsername(token);
            String novoPerfilNome = request.perfil();
            Integer idInstituicao = request.idInstituicao();

            // Busca o vínculo específico e ativo
            Optional<UsuarioPerfil> upOpt = usuarioPerfilRepository
                    .findByUsuarioLoginAndPerfilNomeAndInstituicaoIdInstituicaoAndAtivoTrue(login, novoPerfilNome, idInstituicao);

            if (upOpt.isEmpty()) {
                logger.warn("Tentativa de troca para perfil/instituição inválido/inativo: User={}, Perfil={}, Inst={}", login, novoPerfilNome, idInstituicao);
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(new ApiErrorResponse.Builder(HttpStatus.FORBIDDEN.value(), "Perfil ou instituição inválido/inativo para este usuário").build());
            }

            UsuarioPerfil usuarioPerfil = upOpt.get();

            String novoToken = jwtUtil.generateToken(
                    login,
                    usuarioPerfil.getUsuario().getNome(),
                    usuarioPerfil.getPerfil().getNome(),
                    usuarioPerfil.getInstituicao().getNome(),
                    usuarioPerfil.getInstituicao().getIdInstituicao(),
                    usuarioPerfil.getUsuario().getIdUsuario(),
                    usuarioPerfil.getEmailUsuario());

            // Define o novo cookie
            Cookie cookie = new Cookie("token", novoToken);
            cookie.setHttpOnly(true);
            // cookie.setSecure(true); // Produção
             cookie.setSecure(false); // Desenvolvimento local HTTP
            cookie.setPath("/");
            cookie.setMaxAge(10 * 60 * 60); // Ex: 10 horas
            
            response.addCookie(cookie);

            ApiResponse<Void> responseApi = ApiResponse.success("Perfil alterado com sucesso para " + novoPerfilNome + " na instituição " + usuarioPerfil.getInstituicao().getNome());
            return ResponseEntity.ok(responseApi);

        } catch (JwtException e) {
             logger.error("Erro ao processar token JWT durante troca de perfil: {}", e.getMessage());
             return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ApiErrorResponse.Builder(HttpStatus.UNAUTHORIZED.value(), "Token inválido ou expirado: " + e.getMessage()).build());
        } catch (Exception e) {
            logger.error("Erro inesperado ao trocar perfil para {}: {}", (token != null ? jwtUtil.extractUsername(token) : "anonimo"), e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiErrorResponse.Builder(HttpStatus.INTERNAL_SERVER_ERROR.value(), "Erro interno ao trocar perfil").build());
        }
    }

    /**
     * Retorna as informações do usuário atualmente autenticado, extraídas do token JWT.
     * @param token Token JWT do cookie.
     * @return ResponseEntity com os dados do usuário ou erro.
     */
    @GetMapping("/me")
    public ResponseEntity<Object> getCurrentUser(@CookieValue(value = "token", required = false) String token) {
        if (token == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ApiErrorResponse.Builder(HttpStatus.UNAUTHORIZED.value(), "Usuário não autenticado").build());
        }

        try {
            // Extrai as claims do token
            String login = jwtUtil.extractUsername(token);
            String nome = jwtUtil.extractClaim(token, "nome", String.class);
            String perfil = jwtUtil.extractClaim(token, "perfil", String.class);
            String instituicao = jwtUtil.extractClaim(token, "instituicao", String.class);
            Integer idInstituicao = jwtUtil.extractClaim(token, "idInstituicao", Integer.class);
            Long id = jwtUtil.extractClaim(token, "id", Long.class); // CORRIGIDO: Extrai como Long
            String email = jwtUtil.extractClaim(token, "email", String.class);

            logger.debug("Token data (/me) - login: {}, nome: {}, perfil: {}, id: {}", login, nome, perfil, id);

            // Cria o DTO de segurança com os dados do token
            UsuarioSecurityDto user = new UsuarioSecurityDto(id, login, nome, "", perfil, instituicao, idInstituicao, email);

            // Cria um objeto Authentication (opcional, mas bom para consistência se precisar no futuro)
            // Não seta no SecurityContextHolder aqui, pois o filtro já deve ter feito isso.
            // Apenas usamos os dados extraídos para retornar ao front-end.
            // Authentication authentication = new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities());
            // SecurityContextHolder.getContext().setAuthentication(authentication);

            // Cria o DTO específico para a resposta /me
            CurrentUserDto currentUserDto = new CurrentUserDto(user);
            ApiResponse<CurrentUserDto> response = ApiResponse.success("Usuário autenticado", currentUserDto);
            return ResponseEntity.ok(response);

        } catch (JwtException e) {
             logger.error("Erro ao processar token JWT em /me: {}", e.getMessage());
             return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                     .body(new ApiErrorResponse.Builder(HttpStatus.UNAUTHORIZED.value(), "Token inválido ou expirado: " + e.getMessage()).build());
        } catch (Exception e) {
            logger.error("Erro inesperado ao obter usuário atual: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiErrorResponse.Builder(HttpStatus.INTERNAL_SERVER_ERROR.value(), "Erro interno ao obter dados do usuário").build());
        }
    }

    /**
     * Lista os perfis/instituições ativos disponíveis para o usuário logado trocar.
     * Exclui o perfil ACESSO_COMUM da lista, pois geralmente não é um perfil "selecionável".
     * @param token Token JWT do cookie.
     * @return ResponseEntity com a lista de perfis/instituições disponíveis ou erro.
     */
    @GetMapping("/perfis-disponiveis")
    public ResponseEntity<Object> listarPerfisDisponiveis(@CookieValue(value = "token", required = false) String token) {
        if (token == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ApiErrorResponse.Builder(HttpStatus.UNAUTHORIZED.value(), "Usuário não autenticado").build());
        }

        try {
            String login = jwtUtil.extractUsername(token);
            // Busca perfis ativos do usuário
            List<UsuarioPerfil> perfisAtivos = usuarioPerfilRepository.findPerfisAtivosByUsuarioLogin(login);

            // Mapeia para o formato de resposta desejado
            List<Map<String, Object>> dadosResposta = perfisAtivos.stream().map(up -> {
                Map<String, Object> map = new HashMap<>();
                map.put("perfil", up.getPerfil().getNome());
                map.put("instituicao", up.getInstituicao().getNome());
                map.put("idInstituicao", up.getInstituicao().getIdInstituicao());
                map.put("email", up.getEmailUsuario());
                return map;
            }).collect(Collectors.toList());

            ApiResponse<List<Map<String, Object>>> response = ApiResponse.successForList("Perfis disponíveis encontrados", dadosResposta);
            return ResponseEntity.ok(response);

        } catch (JwtException e) {
            logger.error("Erro ao processar token JWT em /perfis-disponiveis: {}", e.getMessage());
             return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                     .body(new ApiErrorResponse.Builder(HttpStatus.UNAUTHORIZED.value(), "Token inválido ou expirado: " + e.getMessage()).build());
        } catch (Exception e) {
            logger.error("Erro ao listar perfis disponíveis para {}: {}", (token != null ? jwtUtil.extractUsername(token) : "anonimo"), e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiErrorResponse.Builder(HttpStatus.INTERNAL_SERVER_ERROR.value(), "Erro interno ao listar perfis").build());
        }
    }
}
