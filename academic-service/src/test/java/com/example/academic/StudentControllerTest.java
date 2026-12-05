package com.example.academic;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(StudentController.class)
class StudentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private StudentService service;

    @Test
    void academicIntegrationRouteReturnsStudent() throws Exception {
        when(service.findById("SV001"))
                .thenReturn(new Student("SV001", "Nguyen An", "an@example.edu", "Information Systems", "2026-1"));

        mockMvc.perform(get("/api/academic/students/SV001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.studentId").value("SV001"))
                .andExpect(jsonPath("$.fullName").value("Nguyen An"));
    }

    @Test
    void unknownStudentReturnsNotFound() throws Exception {
        when(service.findById("MISSING")).thenThrow(
                new StudentApiException(
                        org.springframework.http.HttpStatus.NOT_FOUND,
                        "STUDENT_NOT_FOUND",
                        "Student not found"));

        mockMvc.perform(get("/api/academic/students/MISSING"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("STUDENT_NOT_FOUND"));
    }
}
