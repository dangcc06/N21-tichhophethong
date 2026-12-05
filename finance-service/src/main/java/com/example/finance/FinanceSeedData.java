package com.example.finance;

import java.math.BigDecimal;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
class FinanceSeedData {

    @Bean
    ApplicationRunner seedTuition(
            TuitionRepository repository,
            @Value("${app.seed.enabled:false}") boolean seedEnabled) {
        return args -> {
            if (!seedEnabled) {
                return;
            }
            if (!repository.existsByStudentId("SV001")) {
                repository.save(new Tuition("SV001", new BigDecimal("2500000"), BigDecimal.ZERO));
            }
        };
    }
}
