package com.example.academic;

import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.boot.ApplicationArguments;

class AcademicSeedDataTest {
    private final StudentRepository repository = org.mockito.Mockito.mock(StudentRepository.class);
    private final AcademicSeedData seedData = new AcademicSeedData();

    @Test
    void insertsOnlyMissingRecordsAndMigratesKnownLegacyDemoName() throws Exception {
        when(repository.existsById("SV001")).thenReturn(true);
        when(repository.existsById("SV002")).thenReturn(false);
        when(repository.existsById("SV003")).thenReturn(false);
        when(repository.findById("SV001")).thenReturn(Optional.of(
                new Student("SV001", "Nguyen An", "an@example.edu", "Information Systems", "2026-1")));

        seedData.seedStudents(repository).run(org.mockito.Mockito.mock(ApplicationArguments.class));

        verify(repository, never()).save(org.mockito.ArgumentMatchers.argThat(
                student -> "SV001".equals(student.getStudentId())
                        && !"Nguyen Van A".equals(student.getFullName())));
        verify(repository).save(org.mockito.ArgumentMatchers.argThat(
                student -> "SV001".equals(student.getStudentId())
                        && "Nguyen Van A".equals(student.getFullName())));
        verify(repository).save(org.mockito.ArgumentMatchers.argThat(
                student -> "SV002".equals(student.getStudentId())));
        verify(repository).save(org.mockito.ArgumentMatchers.argThat(
                student -> "SV003".equals(student.getStudentId())));
    }

    @Test
    void leavesCustomizedExistingStudentAlone() throws Exception {
        Student customized = new Student(
                "SV001", "Customized Name", "custom@example.edu", "Major", "2026-1");
        when(repository.existsById(org.mockito.ArgumentMatchers.anyString())).thenReturn(true);
        when(repository.findById("SV001")).thenReturn(Optional.of(customized));

        seedData.seedStudents(repository).run(org.mockito.Mockito.mock(ApplicationArguments.class));

        verify(repository, never()).save(org.mockito.ArgumentMatchers.any(Student.class));
    }
}
