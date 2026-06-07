package com.datamonki.igris.security;

import java.security.Key;
import java.util.Base64;
import java.util.Date;
import java.util.function.Function;

import jakarta.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;

@Component
public class JwtUtil {

    @Value("${spring.boot.security.jwt.secret}")
    private String secret;

    @Value("${spring.boot.security.jwt.expiration}")
    private long expirationTime;

    private Key secretKey;

    @PostConstruct
    public void init() {
        // Decodifica a chave Base64 ou usa diretamente
        try {
             byte[] decodedKey = Base64.getDecoder().decode(secret);
             this.secretKey = Keys.hmacShaKeyFor(decodedKey);
        } catch (IllegalArgumentException e) {
             this.secretKey = Keys.hmacShaKeyFor(secret.getBytes());
        }
    }

    /**
     * Gera um token JWT com as informações do usuário.
     * @param login O login do usuário (subject).
     * @param nome O nome do usuário.
     * @param apelido O apelido do usuário.
     * @param perfil O perfil ativo.
     * @param nomeInstituicao O nome da instituição ativa.
     * @param idInstituicao O ID da instituição ativa.
     * @param id O ID do usuário (Long).
     * @param email O email do usuário.
     * @return O token JWT gerado.
     */
    public String generateToken(String login, String nome, String apelido, String perfil, String nomeInstituicao,
            Integer idInstituicao, Long id, String email) {
        return Jwts.builder()
                .setSubject(login)
                .claim("nome", nome)
                .claim("apelido", apelido)
                .claim("perfil", perfil)
                .claim("instituicao", nomeInstituicao)
                .claim("idInstituicao", idInstituicao)
                .claim("id", id)
                .claim("email", email)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + expirationTime))
                .signWith(secretKey, SignatureAlgorithm.HS256)
                .compact();
    }

    /**
     * Extrai o username (subject) do token.
     * @param token O token JWT.
     * @return O username.
     * @throws JwtException Se o token for inválido.
     */
    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    /**
     * Extrai uma claim específica do token.
     * @param <T> O tipo da claim.
     * @param token O token JWT.
     * @param claimName O nome da claim.
     * @param clazz A classe do tipo esperado da claim.
     * @return O valor da claim.
     * @throws JwtException Se o token for inválido ou a claim não existir/for do tipo errado.
     */
    public <T> T extractClaim(String token, String claimName, Class<T> clazz) {
        final Claims claims = extractAllClaims(token);
        // Trata a claim "id" especificamente para retornar Long
        if ("id".equals(claimName) && clazz == Long.class) {
             Number idNum = claims.get(claimName, Number.class);
             return idNum == null ? null : clazz.cast(idNum.longValue());
        }
        return claims.get(claimName, clazz);
    }

     /**
     * Extrai uma claim específica usando uma função.
     * @param <T> O tipo da claim.
     * @param token O token JWT.
     * @param claimsResolver A função para extrair a claim.
     * @return O valor da claim.
     * @throws JwtException Se o token for inválido.
     */
    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    /**
     * Valida o token (verifica assinatura, expiração e se o username corresponde).
     * @param token O token JWT.
     * @param username O username esperado.
     * @return true se o token for válido para o usuário.
     */
    public boolean validateToken(String token, String username) {
         try {
            final String extractedUsername = extractUsername(token);
            return (username.equals(extractedUsername) && !isTokenExpired(token));
        } catch (JwtException e) {
            // Logar o erro se necessário: logger.warn("Validação do token falhou: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Verifica se o token expirou.
     * @param token O token JWT.
     * @return true se o token expirou.
     * @throws JwtException Se o token for inválido.
     */
    private boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    /**
     * Extrai a data de expiração do token.
     * @param token O token JWT.
     * @return A data de expiração.
     * @throws JwtException Se o token for inválido.
     */
    private Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    /**
     * Extrai todas as claims do token. Trata exceções de parsing.
     * @param token O token JWT.
     * @return O objeto Claims.
     * @throws JwtException Se o token for inválido, expirado ou malformado.
     */
    private Claims extractAllClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(secretKey)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
}
