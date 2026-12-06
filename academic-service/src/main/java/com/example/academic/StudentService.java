package com.example.academic;

import java.util.regex.Pattern;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class StudentService {
    private static final Pattern STUDENT_ID = Pattern.compile("[A-Za-z0-9_-]{1,20}");
    private final StudentRepository repository;

    public StudentService(StudentRepository repository) {
        this.repository = repository;
    }

    public Student findById(String studentId) {
        if (studentId == null || !STUDENT_ID.matcher(studentId).matches()) {
            throw new StudentApiException(
                    HttpStatus.BAD_REQUEST,
                    "INVALID_STUDENT_ID",
                    "Student ID must contain 1-20 letters, digits, underscores, or hyphens");
        }
        return repository.findById(studentId).orElseThrow(() ->
                new StudentApiException(
                        HttpStatus.NOT_FOUND,
                        "STUDENT_NOT_FOUND",
                        "Student not found"));
    }
}
