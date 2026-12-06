package com.example.finance;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

class TuitionTest {
    @Test
    void calculatesUnpaidPartialAndPaidStatuses() {
        assertTuition("20000000", "0", "20000000", TuitionStatus.UNPAID);
        assertTuition("15000000", "10000000", "5000000", TuitionStatus.PARTIAL);
        assertTuition("18000000", "18000000", "0", TuitionStatus.PAID);
    }

    @Test
    void rejectsNegativeAmountsAndOverpayment() {
        assertThrows(IllegalArgumentException.class,
                () -> new Tuition("SV001", new BigDecimal("-1"), BigDecimal.ZERO));
        assertThrows(IllegalArgumentException.class,
                () -> new Tuition("SV001", BigDecimal.TEN, new BigDecimal("-1")));
        assertThrows(IllegalArgumentException.class,
                () -> new Tuition("SV001", BigDecimal.TEN, new BigDecimal("11")));
    }

    private void assertTuition(
            String total,
            String paid,
            String remaining,
            TuitionStatus status) {
        Tuition tuition = new Tuition(
                "SV001",
                new BigDecimal(total),
                new BigDecimal(paid));

        assertEquals(new BigDecimal(remaining), tuition.getRemainingAmount());
        assertEquals(status, tuition.getStatus());
    }
}
