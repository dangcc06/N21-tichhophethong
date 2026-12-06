package com.example.academic;

import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
class AcademicSeedData {
    @Bean
    ApplicationRunner seedStudents(StudentRepository repository) {
        return args -> {
            saveIfMissing(repository, new Student(
                    "SV001", "Nguyen Van A", "an@example.edu", "Information Systems", "2026-1"));
            saveIfMissing(repository, new Student(
                    "SV002", "Tran Van B", "b@example.edu", "Information Systems", "2026-1"));
            saveIfMissing(repository, new Student(
                    "SV003", "Le Van C", "c@example.edu", "Information Systems", "2026-1"));
            migrateLegacySv001Name(repository);
        };
    }

    private void saveIfMissing(StudentRepository repository, Student student) {
        if (!repository.existsById(student.getStudentId())) {
            repository.save(student);
        }
    }

    private void migrateLegacySv001Name(StudentRepository repository) {
        repository.findById("SV001")
                .filter(student -> "Nguyen An".equals(student.getFullName())
                        && "an@example.edu".equals(student.getEmail()))
                .ifPresent(student -> repository.save(new Student(
                        "SV001",
                        "Nguyen Van A",
                        student.getEmail(),
                        student.getMajor(),
                        student.getCurrentSemester())));
    }
}
