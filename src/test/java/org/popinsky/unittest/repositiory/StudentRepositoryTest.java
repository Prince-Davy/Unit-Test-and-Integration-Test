package org.popinsky.unittest.repositiory;

import org.junit.jupiter.api.Test;
import org.popinsky.unittest.Gender;
import org.popinsky.unittest.model.Student;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class StudentRepositoryTest {
    @Autowired
    private StudentRepository repository;

    @Test
    void findsExistingEmail() {
        repository.saveAndFlush(new Student("Alex", "alex@example.test", Gender.OTHER));
        assertThat(repository.selectExistsEmail("alex@example.test")).isTrue();
    }

    @Test
    void returnsFalseForUnknownEmail() {
        assertThat(repository.selectExistsEmail("unknown@example.test")).isFalse();
    }
}
