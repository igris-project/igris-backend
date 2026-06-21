package com.datamonki.igris.common.setting;

import org.springframework.context.annotation.Configuration;

/**
 * Configuração de CORS centralizada em SecurityConfig.corsConfigurationSource().
 *
 * O Spring Security aplica o CorsConfigurationSource definido no SecurityFilterChain,
 * que tem prioridade sobre WebMvcConfigurer.addCorsMappings() para endpoints protegidos.
 * Ter dois WebMvcConfigurer beans com configurações CORS sobrepostas causava conflito.
 *
 * @see SecurityConfig#corsConfigurationSource()
 */
@Configuration
public class ConfiguracoesCors {
    // CORS gerenciado exclusivamente por SecurityConfig.corsConfigurationSource()
}
