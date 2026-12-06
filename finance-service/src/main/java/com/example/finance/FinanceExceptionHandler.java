package com.example.finance;

import java.time.Instant;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

@RestControllerAdvice
public class FinanceExceptionHandler {
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ApiError> handle(
            ResponseStatusException exception,
            HttpServletRequest request) {
        HttpStatusCode status = exception.getStatusCode();
        String code = status.value() == 400
                ? "INVALID_STUDENT_ID"
                : status.value() == 404 ? "STUDENT_NOT_FOUND" : "FINANCE_ERROR";
        String message = switch (code) {
            case "INVALID_STUDENT_ID" -> "Student ID is invalid";
            case "STUDENT_NOT_FOUND" -> "Tuition record not found";
            default -> "Finance service could not process the request";
        };
        return ResponseEntity.status(status).body(new ApiError(
                Instant.now(),
                status.value(),
                code,
                message,
                request.getRequestURI()));
    }

    public record ApiError(Instant timestamp, int status, String code, String message, String path) {
    }
}
