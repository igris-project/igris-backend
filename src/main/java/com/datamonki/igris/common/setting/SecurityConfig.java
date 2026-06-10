package com.datamonki.igris.common.setting;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.access.PermissionEvaluator;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import com.datamonki.igris.security.CustomPermissionEvaluator;
import com.datamonki.igris.security.JwtAuthenticationFilter;


@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    private String FRONTEND_URL = System.getenv("FRONTEND_URL");

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // 1. Configuração CORS usando a fonte definida no bean corsConfigurationSource()
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))

            // 2. Desabilitar CSRF (comum para APIs stateless)
            .csrf(csrf -> csrf.disable())

            // 3. Configurar gerenciamento de sessão como STATELESS (JWT não depende de sessão HTTP)
             .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

            // 4. Configurar autorização de requisições HTTP
            .authorizeHttpRequests(authz -> authz
                // Endpoints Públicos
                .requestMatchers("/public/**").permitAll()

                // Endpoints que requerem autenticação mas podem ser acessados por qualquer usuário logado
                 .requestMatchers(HttpMethod.POST, "/auth/logout").authenticated() // Logout requer estar logado
                 .requestMatchers(HttpMethod.POST, "/auth/trocar-perfil").authenticated()
                 .requestMatchers(HttpMethod.GET, "/auth/me").authenticated()
                 .requestMatchers(HttpMethod.GET, "/auth/perfis-disponiveis").authenticated()
                 .requestMatchers(HttpMethod.POST,"/usuario/trocar-senha").authenticated() // Usuário trocando a própria senha

                // Endpoints específicos por Autoridade (Perfil) - Camada adicional de segurança
                 .requestMatchers("/adm-instituicao/**").hasAuthority("ACESSO_INSTITUICAO")
                 .requestMatchers("/adm-desenvolvedor/**").hasAuthority("ACESSO_MASTER")
                 .requestMatchers("/coordenador/**").hasAuthority("ACESSO_COORDENADOR")
                 .requestMatchers("/professor/**").hasAuthority("ACESSO_PROFESSOR")
                 .requestMatchers("/usuario/**").authenticated() // Ações genéricas do usuário

                // Qualquer outra requisição DEVE ser autenticada
                .anyRequest().authenticated()
            )

            // 5. Adicionar o filtro JWT ANTES do filtro padrão de autenticação por usuário/senha
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration) throws Exception {
        return authenticationConfiguration.getAuthenticationManager();
    }

    /**
     * Define a configuração de CORS para a aplicação.
     * Permite origens de desenvolvimento e a URL do frontend configurada via env.
     * @return A fonte de configuração CORS.
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();

        // Origens fixas de desenvolvimento local
        // Nota: "localhost" e "127.0.0.1" são origens DIFERENTES para o browser/CORS
        configuration.addAllowedOrigin("http://localhost:3000");
        configuration.addAllowedOrigin("http://127.0.0.1:3000");
        configuration.addAllowedOrigin("http://localhost:5173");
        configuration.addAllowedOrigin("http://127.0.0.1:5173");

        // Origem configurável via variável de ambiente (produção / outros ambientes)
        if (FRONTEND_URL != null && !FRONTEND_URL.isEmpty()
                && !FRONTEND_URL.equals("http://localhost:3000")
                && !FRONTEND_URL.equals("http://127.0.0.1:3000")) {
            configuration.addAllowedOrigin(FRONTEND_URL);
        }

        configuration.addAllowedMethod("*");
        configuration.addAllowedHeader("*");
        configuration.setAllowCredentials(true);
        configuration.addExposedHeader("Set-Cookie");

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    @Bean
    public PermissionEvaluator permissionEvaluator() {
        return new CustomPermissionEvaluator();
    }
}
