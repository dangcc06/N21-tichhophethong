package com.example.finance;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

class TuitionServiceTest {
    private final TuitionRepository repository = org.mockito.Mockito.mock(TuitionRepository.class);
    private final TuitionService service = new TuitionService(repository);

    @Test
    void returnsTuitionForValidStudent() {
        Tuition tuition = new Tuition("SV001", new BigDecimal("15000000"), new BigDecimal("10000000"));
        when(repository.findByStudentId("SV001")).thenReturn(Optional.of(tuition));

        assertEquals(tuition, service.findByStudentId("SV001"));
    }

    @Test
    void rejectsInvalidStudentIdBeforeDatabaseLookup() {
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.findByStudentId("bad.id"));

        assertEquals(400, exception.getStatusCode().value());
        verify(repository, org.mockito.Mockito.never()).findByStudentId("bad.id");
    }

    @Test
    void missingTuitionReturnsNotFound() {
        when(repository.findByStudentId("MISSING")).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.findByStudentId("MISSING"));

        assertEquals(404, exception.getStatusCode().value());
    }
}
