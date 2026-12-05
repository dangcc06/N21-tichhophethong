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
            upsertSeed(repository, "SV001", "15000000", "10000000");
            upsertSeed(repository, "SV002", "18000000", "18000000");
            upsertSeed(repository, "SV003", "20000000", "0");
        };
    }

    private void upsertSeed(
            TuitionRepository repository,
            String studentId,
            String totalAmount,
            String paidAmount) {
        repository.findByStudentId(studentId).ifPresentOrElse(
                tuition -> {
                    tuition.setTuitionAmount(new BigDecimal(totalAmount));
                    tuition.setPaidAmount(new BigDecimal(paidAmount));
                    repository.save(tuition);
                },
                () -> repository.save(new Tuition(
                        studentId,
                        new BigDecimal(totalAmount),
                        new BigDecimal(paidAmount))));
    }
}
