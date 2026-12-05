package com.example.finance;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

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
        updateStatus();
    }

    public String getStudentId() {
        return studentId;
    }

    public void setTuitionAmount(BigDecimal tuitionAmount) {
        this.tuitionAmount = tuitionAmount;
        updateStatus();
    }

    public void setPaidAmount(BigDecimal paidAmount) {
        this.paidAmount = paidAmount;
        updateStatus();
    }

    public BigDecimal getRemainingAmount() {
        return tuitionAmount.subtract(paidAmount);
    }

    public TuitionStatus getStatus() {
        if ("PARTIALLY_PAID".equals(status)) {
            return TuitionStatus.PARTIAL;
        }
        return "PAID".equals(status) ? TuitionStatus.PAID : TuitionStatus.UNPAID;
    }

    private void updateStatus() {
        int remaining = getRemainingAmount().compareTo(BigDecimal.ZERO);
        if (remaining == 0) {
            status = "PAID";
        } else if (paidAmount.compareTo(BigDecimal.ZERO) == 0) {
            status = "UNPAID";
        } else {
            status = "PARTIALLY_PAID";
        }
    }
}
