package com.example.finance;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class FinanceIntegrationController {

    private final TuitionService tuitionService;
    private final String currency;

    public FinanceIntegrationController(
            TuitionService tuitionService,
            @Value("${finance.currency:VND}") String currency) {
        this.tuitionService = tuitionService;
        this.currency = currency;
    }

    @GetMapping("/api/finance/tuition/{studentId}")
    public TuitionResponse getTuition(@PathVariable String studentId) {
        return TuitionResponse.from(tuitionService.findByStudentId(studentId), currency);
    }
}
