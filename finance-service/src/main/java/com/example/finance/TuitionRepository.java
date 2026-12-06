package com.example.finance;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TuitionRepository extends JpaRepository<Tuition, Long> {
    boolean existsByStudentId(String studentId);
    Optional<Tuition> findByStudentId(String studentId);
}
