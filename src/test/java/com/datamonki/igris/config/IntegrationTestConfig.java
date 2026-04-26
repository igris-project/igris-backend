package com.datamonki.igris.config;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;

/**
 * Classe base para testes de integração — padrão Singleton Container.
 * <p>
 * O container sobe UMA vez para toda a JVM (bloco static),
 * garantindo que a porta esteja disponível antes do Spring
 * tentar conectar via DynamicPropertySource.
 * <p>
 * TODOS os testes de integração devem estender esta classe.
 */
@SpringBootTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
public abstract class IntegrationTestConfig {

    static final PostgreSQLContainer<?> postgres;

    static {
        postgres = new PostgreSQLContainer<>("postgres:15")
                .withDatabaseName("igris_test")
                .withUsername("postgres")
                .withPassword("123456")
                .withInitScript("schema.sql"); // localizado em src/test/resources

        postgres.start(); // sobe uma única vez para toda a JVM
    }

    /**
     * Injeta dinamicamente as propriedades do banco no contexto do Spring.
     * O container já está up quando este método é chamado.
     */
    @DynamicPropertySource
    static void overrideProperties(DynamicPropertyRegistry registry) {
        registry.add("SUNNY_SERVICE_URL", () -> "http://localhost:8081");
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.datasource.driver-class-name", postgres::getDriverClassName);
        // JPA / Hibernate
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "none");
        registry.add("spring.jpa.database-platform", () -> "org.hibernate.dialect.PostgreSQLDialect");
        // Logs úteis para debug (pode desligar depois)
        registry.add("spring.jpa.show-sql", () -> "true");
        registry.add("spring.jpa.properties.hibernate.format_sql", () -> "true");
    }
}