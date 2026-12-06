package com.example.finance;

import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.springframework.boot.ApplicationArguments;

class FinanceSeedDataTest {
    private final TuitionRepository repository = org.mockito.Mockito.mock(TuitionRepository.class);
    private final FinanceSeedData seedData = new FinanceSeedData();

    @Test
    void insertsOnlyMissingDemoRecords() throws Exception {
        when(repository.existsByStudentId("SV001")).thenReturn(true);
        when(repository.existsByStudentId("SV002")).thenReturn(false);
        when(repository.existsByStudentId("SV003")).thenReturn(false);

        seedData.seedTuition(repository, true).run(org.mockito.Mockito.mock(ApplicationArguments.class));

        verify(repository, never()).save(org.mockito.ArgumentMatchers.argThat(
                tuition -> "SV001".equals(tuition.getStudentId())));
        verify(repository).save(org.mockito.ArgumentMatchers.argThat(
                tuition -> "SV002".equals(tuition.getStudentId())));
        verify(repository).save(org.mockito.ArgumentMatchers.argThat(
                tuition -> "SV003".equals(tuition.getStudentId())));
    }

    @Test
    void doesNotSeedWhenDisabled() throws Exception {
        seedData.seedTuition(repository, false).run(org.mockito.Mockito.mock(ApplicationArguments.class));

        verify(repository, never()).existsByStudentId(org.mockito.ArgumentMatchers.anyString());
    }
}
