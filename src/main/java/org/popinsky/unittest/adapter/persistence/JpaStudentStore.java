package org.popinsky.unittest.adapter.persistence;

import org.popinsky.unittest.application.port.StudentStore;
import org.popinsky.unittest.domain.StudentData;
import org.popinsky.unittest.exception.DuplicateStudentEmailException;
import org.popinsky.unittest.model.Student;
import org.popinsky.unittest.repositiory.StudentRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;
import java.util.List;
import java.util.Optional;

@Component
public class JpaStudentStore implements StudentStore {
    private final StudentRepository repository;

    public JpaStudentStore(StudentRepository repository) { this.repository = repository; }

    @Override public List<StudentData> findAll() {
        return repository.findAll().stream().sorted(java.util.Comparator.comparing(Student::getId)).map(JpaStudentStore::toDomain).toList();
    }

    @Override public Optional<StudentData> findById(Long id) {
        return repository.findById(id).map(JpaStudentStore::toDomain);
    }

    @Override public boolean existsEmail(String email) {
        return Boolean.TRUE.equals(repository.selectExistsEmail(email));
    }

    @Override public StudentData save(StudentData student) {
        var entity = new Student(student.name(), student.email(), student.gender());
        entity.setId(student.id());
        try {
            return toDomain(repository.saveAndFlush(entity));
        } catch (DataIntegrityViolationException e) {
            // The email unique constraint is the only user-controlled uniqueness rule.
            throw new DuplicateStudentEmailException();
        }
    }

    @Override public void deleteById(Long id) { repository.deleteById(id); }

    private static StudentData toDomain(Student entity) {
        return new StudentData(entity.getId(), entity.getName(), entity.getEmail(), entity.getGender());
    }
}
