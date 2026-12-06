package com.example.finance;

import java.math.BigDecimal;

public record TuitionResponse(
        String studentId,
        BigDecimal outstandingAmount,
        String currency,
        TuitionStatus status) {

    static TuitionResponse from(Tuition tuition, String currency) {
        return new TuitionResponse(
                tuition.getStudentId(),
                tuition.getRemainingAmount(),
                currency,
                tuition.getStatus());
    }
}
