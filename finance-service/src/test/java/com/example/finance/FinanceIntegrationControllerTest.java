package com.example.finance;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@WebMvcTest(FinanceIntegrationController.class)
class FinanceIntegrationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TuitionService tuitionService;

    @Test
    void financeIntegrationRouteReturnsPortalContract() throws Exception {
        when(tuitionService.findByStudentId("SV001")).thenReturn(
                new Tuition("SV001", new BigDecimal("15000000"), new BigDecimal("10000000")));

        mockMvc.perform(get("/api/finance/tuition/SV001"))
                .andExpect(status().isOk())
                .andExpect(header().exists("X-Correlation-ID"))
                .andExpect(jsonPath("$.studentId").value("SV001"))
                .andExpect(jsonPath("$.outstandingAmount").value(5000000))
                .andExpect(jsonPath("$.currency").value("VND"))
                .andExpect(jsonPath("$.status").value("PARTIAL"));
    }

    @Test
    void invalidStudentIdReturnsStructuredBadRequest() throws Exception {
        when(tuitionService.findByStudentId("bad.id"))
                .thenThrow(new ResponseStatusException(HttpStatus.BAD_REQUEST));

        mockMvc.perform(get("/api/finance/tuition/bad.id"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_STUDENT_ID"))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Student ID is invalid"));
    }
}
