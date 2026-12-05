package com.example.finance;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(FinanceIntegrationController.class)
class FinanceIntegrationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TuitionService tuitionService;

    @Test
    void financeIntegrationRouteReturnsPortalContract() throws Exception {
        when(tuitionService.findByStudentId("SV001")).thenReturn(
                new Tuition("SV001", new BigDecimal("2500000"), BigDecimal.ZERO));

        mockMvc.perform(get("/api/finance/tuition/SV001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.studentId").value("SV001"))
                .andExpect(jsonPath("$.outstandingAmount").value(2500000))
                .andExpect(jsonPath("$.currency").value("VND"))
                .andExpect(jsonPath("$.status").value("UNPAID"));
    }
}
