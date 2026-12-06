package com.example.finance;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

@Testcontainers(disabledWithoutDocker = true)
@SpringBootTest(properties = "app.seed.enabled=false")
class FinancePostgresIntegrationTest {
    @Container
    private static final PostgreSQLContainer<?> POSTGRES =
            new PostgreSQLContainer<>("postgres:17-alpine");

    @DynamicPropertySource
    static void configurePostgres(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
    }

    @Autowired
    private TuitionRepository repository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void flywayCreatesValidatedSchemaAndPersistsTuition() {
        repository.save(new Tuition(
                "SV001",
                new BigDecimal("15000000"),
                new BigDecimal("10000000")));

        assertEquals(1, repository.count());
        assertEquals(
                "PARTIAL",
                jdbcTemplate.queryForObject(
                        "SELECT status FROM tuition WHERE student_id = ?",
                        String.class,
                        "SV001"));
        assertEquals(
                2,
                jdbcTemplate.queryForObject(
                        "SELECT numeric_scale FROM information_schema.columns "
                                + "WHERE table_name = 'tuition' AND column_name = 'tuition_amount'",
                        Integer.class));
    }
}
