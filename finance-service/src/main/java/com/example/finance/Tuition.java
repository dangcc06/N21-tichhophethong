package com.example.finance;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;

@Entity
@Table(name = "tuition")
public class Tuition {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "student_id", nullable = false, unique = true)
    private String studentId;

    @Column(name = "tuition_amount", nullable = false, precision = 19, scale = 2)
    private BigDecimal tuitionAmount;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal paidAmount;

    @Column(nullable = false, length = 32)
    private String status;

    public Tuition() {
    }

    public Tuition(String studentId, BigDecimal totalAmount, BigDecimal paidAmount) {
        this.studentId = studentId;
        this.tuitionAmount = totalAmount;
        this.paidAmount = paidAmount;
        validateAndUpdateStatus();
    }

    public String getStudentId() {
        return studentId;
    }

    public void setTuitionAmount(BigDecimal tuitionAmount) {
        this.tuitionAmount = tuitionAmount;
        validateAndUpdateStatus();
    }

    public void setPaidAmount(BigDecimal paidAmount) {
        this.paidAmount = paidAmount;
        validateAndUpdateStatus();
    }

    public BigDecimal getRemainingAmount() {
        return tuitionAmount.subtract(paidAmount);
    }

    public TuitionStatus getStatus() {
        return TuitionStatus.valueOf(status);
    }

    @PrePersist
    @PreUpdate
    private void validateAndUpdateStatus() {
        if (tuitionAmount == null || tuitionAmount.signum() < 0) {
            throw new IllegalArgumentException("Tuition amount must not be negative");
        }
        if (paidAmount == null || paidAmount.signum() < 0) {
            throw new IllegalArgumentException("Paid amount must not be negative");
        }
        if (paidAmount.compareTo(tuitionAmount) > 0) {
            throw new IllegalArgumentException("Paid amount must not exceed tuition amount");
        }
        int remaining = getRemainingAmount().compareTo(BigDecimal.ZERO);
        if (remaining == 0) {
            status = "PAID";
        } else if (paidAmount.compareTo(BigDecimal.ZERO) == 0) {
            status = "UNPAID";
        } else {
            status = "PARTIAL";
        }
    }
}
