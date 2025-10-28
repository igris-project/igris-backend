// Nenhuma alteração necessária, configuração para remover prefixo ROLE_ está correta.
package com.datamonki.igris.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.core.GrantedAuthorityDefaults;

@Configuration
public class SecurityAuthorityConfig {

    /**
     * Remove o prefixo padrão "ROLE_" das authorities/perfis.
     * Permite usar diretamente "ACESSO_ADMIN" em vez de "ROLE_ACESSO_ADMIN".
     */
    @Bean
    GrantedAuthorityDefaults grantedAuthorityDefaults() {
        return new GrantedAuthorityDefaults("");
    }
}
