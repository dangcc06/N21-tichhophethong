package com.example.academic;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("students")
public class Student {
    @Id
    private String studentId;
    private String fullName;
    private String email;
    private String major;
    private String currentSemester;

    public Student() {
    }

    public Student(String studentId, String fullName, String email, String major, String currentSemester) {
        this.studentId = studentId;
        this.fullName = fullName;
        this.email = email;
        this.major = major;
        this.currentSemester = currentSemester;
    }

    public String getStudentId() {
        return studentId;
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    public String getMajor() {
        return major;
    }

    public String getCurrentSemester() {
        return currentSemester;
    }
}
