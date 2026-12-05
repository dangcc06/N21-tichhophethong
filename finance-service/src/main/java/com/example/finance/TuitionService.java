package com.example.finance;

import java.util.regex.Pattern;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class TuitionService {
    private static final Pattern STUDENT_ID = Pattern.compile("[A-Za-z0-9_-]{1,20}");
    private final TuitionRepository repository;

    public TuitionService(TuitionRepository repository) {
        this.repository = repository;
    }

    public Tuition findByStudentId(String studentId) {
        if (studentId == null || !STUDENT_ID.matcher(studentId).matches()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "INVALID_STUDENT_ID");
        }
        return repository.findByStudentId(studentId).orElseThrow(() ->
                new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "STUDENT_NOT_FOUND"));
    }
}
