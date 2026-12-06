package com.example.academic;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.MongoDBContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

@Testcontainers(disabledWithoutDocker = true)
@SpringBootTest
class AcademicMongoIntegrationTest {
    @Container
    private static final MongoDBContainer MONGO =
            new MongoDBContainer("mongo:8.0");

    @DynamicPropertySource
    static void configureMongo(DynamicPropertyRegistry registry) {
        registry.add("spring.data.mongodb.uri", MONGO::getReplicaSetUrl);
    }

    @Autowired
    private StudentRepository repository;

    @Test
    void seedsAndReadsDemoStudentFromMongo() {
        Student student = repository.findById("SV001").orElseThrow();

        assertEquals("Nguyen Van A", student.getFullName());
        assertEquals(3, repository.count());
    }
}
