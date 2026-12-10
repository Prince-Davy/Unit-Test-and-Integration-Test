package org.popinsky.unittest.repositiory;

import org.junit.jupiter.api.Test;
import org.popinsky.unittest.Gender;
import org.popinsky.unittest.model.Student;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.annotation.DirtiesContext;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.assertj.core.api.Assertions.assertThat;

@Testcontainers(disabledWithoutDocker = true)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
@org.springframework.test.context.ActiveProfiles("local-demo")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
class StudentPostgresTest {
    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17-alpine");

    @Autowired
    StudentRepository repository;

    @Test
    void persistsAndQueriesStudentOnPostgres() {
        Student student = repository.saveAndFlush(
                new Student("Alex", "postgres-test@example.test", Gender.OTHER));
        assertThat(student.getId()).isNotNull();
        assertThat(repository.findById(student.getId())).isPresent();
        assertThat(repository.selectExistsEmail("postgres-test@example.test")).isTrue();
    }
}
