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
            insertIfMissing(repository, "SV001", "15000000", "10000000");
            insertIfMissing(repository, "SV002", "18000000", "18000000");
            insertIfMissing(repository, "SV003", "20000000", "0");
        };
    }

    private void insertIfMissing(
            TuitionRepository repository,
            String studentId,
            String totalAmount,
            String paidAmount) {
        if (!repository.existsByStudentId(studentId)) {
            repository.save(new Tuition(
                        studentId,
                        new BigDecimal(totalAmount),
                        new BigDecimal(paidAmount)));
        }
    }
}
