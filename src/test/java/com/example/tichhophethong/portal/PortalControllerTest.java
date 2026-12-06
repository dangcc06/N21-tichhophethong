package com.example.tichhophethong.portal;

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

@WebMvcTest(PortalController.class)
class PortalControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PortalService portalService;

    @Test
    void summaryEndpointReturnsCombinedServiceData() throws Exception {
        when(portalService.getStudentSummary("SV001")).thenReturn(new StudentSummary(
                new StudentProfile("SV001", "Nguyen An", "an@example.edu", "Information Systems"),
                new TuitionDetails("SV001", new BigDecimal("2500000"), "VND", "UNPAID")));

        mockMvc.perform(get("/api/portal/student-summary/SV001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.student.studentId").value("SV001"))
                .andExpect(jsonPath("$.tuition.outstandingAmount").value(2500000))
                .andExpect(jsonPath("$.tuition.currency").value("VND"));
    }
}
